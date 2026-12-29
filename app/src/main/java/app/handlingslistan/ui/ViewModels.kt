package app.handlingslistan.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import app.handlingslistan.ShoppingApp
import app.handlingslistan.data.ItemEntity
import app.handlingslistan.data.ListSummary
import app.handlingslistan.data.ShoppingListEntity
import app.handlingslistan.data.ShoppingRepository
import app.handlingslistan.data.SortMode
import app.handlingslistan.domain.HistoryItem
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
inline fun <reified VM : ViewModel> appViewModel(
    key: String? = null,
    crossinline create: (ShoppingApp) -> VM,
): VM {
    val app = LocalContext.current.applicationContext as ShoppingApp
    return viewModel(key = key, factory = viewModelFactory { initializer { create(app) } })
}

private fun <T> kotlinx.coroutines.flow.Flow<T>.stateInVm(vm: ViewModel, initial: T): StateFlow<T> =
    stateIn(vm.viewModelScope, SharingStarted.WhileSubscribed(5_000), initial)

class MainViewModel(private val repo: ShoppingRepository) : ViewModel() {
    val lists: StateFlow<List<ListSummary>?> = repo.observeListSummaries().stateInVm(this, null)

    fun rename(id: Long, name: String) = viewModelScope.launch { repo.renameList(id, name) }
    fun delete(id: Long) = viewModelScope.launch { repo.deleteList(id) }
}

class CreateListViewModel(private val repo: ShoppingRepository) : ViewModel() {
    private var creating = false

    fun create(name: String, onCreated: (Long) -> Unit) {
        if (creating || name.isBlank()) return
        creating = true
        viewModelScope.launch { onCreated(repo.createList(name)) }
    }
}

data class ListUiState(
    val list: ShoppingListEntity?,
    val unchecked: List<ItemEntity>,
    val checked: List<ItemEntity>,
)

class ListViewModel(private val repo: ShoppingRepository, private val listId: Long) : ViewModel() {
    val state: StateFlow<ListUiState?> = combine(
        repo.observeList(listId),
        repo.observeItems(listId),
    ) { list, items ->
        ListUiState(
            list = list,
            unchecked = items.filter { !it.checked }.sortedWith(compareBy({ it.sortOrder }, { it.id })),
            checked = items.filter { it.checked }
                .sortedWith(compareByDescending<ItemEntity> { it.checkedAt ?: 0L }.thenByDescending { it.id }),
        )
    }.stateInVm(this, null)

    fun toggle(item: ItemEntity) = viewModelScope.launch { repo.setChecked(item, !item.checked) }
    fun update(item: ItemEntity, learnCategory: Boolean) =
        viewModelScope.launch { repo.updateItem(item, learnCategory) }
    fun delete(item: ItemEntity) = viewModelScope.launch { repo.deleteItem(item.id) }
    fun deleteChecked() = viewModelScope.launch { repo.deleteChecked(listId) }
    fun sort(mode: SortMode) = viewModelScope.launch { repo.applySort(listId, mode) }
    fun setCheckedCollapsed(collapsed: Boolean) =
        viewModelScope.launch { repo.setCheckedCollapsed(listId, collapsed) }
    fun rename(name: String) = viewModelScope.launch { repo.renameList(listId, name) }
}

class AddItemViewModel(private val repo: ShoppingRepository, private val listId: Long) : ViewModel() {
    val history: StateFlow<List<HistoryItem>> = repo.observeHistory().stateInVm(this, emptyList())

    /** Lowercase names of unchecked items already on the list. */
    val inList: StateFlow<Set<String>> = repo.observeItems(listId)
        .map { items -> items.filter { !it.checked }.map { it.name.lowercase(Locale.ROOT) }.toSet() }
        .stateInVm(this, emptySet())

    fun addRaw(raw: String) = viewModelScope.launch { repo.addRawItem(listId, raw) }
    fun add(name: String, quantity: String?, unit: String?) =
        viewModelScope.launch { repo.addItem(listId, name, quantity, unit) }
}
