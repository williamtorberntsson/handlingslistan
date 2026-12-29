package app.handlingslistan.data

import androidx.room.withTransaction
import app.handlingslistan.domain.Categorizer
import app.handlingslistan.domain.Category
import app.handlingslistan.domain.HistoryItem
import app.handlingslistan.domain.QuantityParser
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.Collator
import java.util.Locale

class ShoppingRepository(private val db: AppDatabase, private val prefs: AppPrefs) {
    private val dao = db.dao()

    fun observeListSummaries(): Flow<List<ListSummary>> = dao.observeListSummaries()
    fun observeList(id: Long): Flow<ShoppingListEntity?> = dao.observeList(id)
    fun observeItems(listId: Long): Flow<List<ItemEntity>> = dao.observeItems(listId)

    fun observeHistory(): Flow<List<HistoryItem>> = dao.observeHistory().map { list ->
        list.map { HistoryItem(it.name, it.category?.let(Category::fromKey), it.uses, it.lastUsed) }
    }

    suspend fun createList(name: String): Long =
        dao.insertList(ShoppingListEntity(name = name.trim(), createdAt = now()))

    suspend fun renameList(id: Long, name: String) = dao.renameList(id, name.trim())

    suspend fun deleteList(id: Long) {
        db.withTransaction {
            dao.deleteItemsOfList(id)
            dao.deleteList(id)
        }
        if (prefs.lastListId == id) prefs.lastListId = null
    }

    suspend fun setCheckedCollapsed(listId: Long, collapsed: Boolean) =
        dao.setCheckedCollapsed(listId, collapsed)

    /** Adds the text exactly as typed, after splitting off an amount ("400g yoghurt"). */
    suspend fun addRawItem(listId: Long, raw: String) {
        val parsed = QuantityParser.parse(raw)
        if (parsed.name.isBlank()) return
        addItem(listId, parsed.name, parsed.quantity, parsed.unit)
    }

    suspend fun addItem(listId: Long, name: String, quantity: String?, unit: String?) {
        db.withTransaction {
            val key = historyKey(name)
            val history = dao.getHistory(key)
            val category = history?.category?.let(Category::fromKey) ?: Categorizer.categorize(name)
            val now = now()
            dao.insertItem(
                ItemEntity(
                    listId = listId,
                    name = name.trim(),
                    quantity = quantity,
                    unit = unit,
                    category = category.name,
                    sortOrder = (dao.maxSortOrder(listId) ?: -1L) + 1,
                    addedAt = now,
                ),
            )
            dao.upsertHistory(
                HistoryEntity(
                    nameKey = key,
                    name = name.trim(),
                    category = history?.category,
                    uses = (history?.uses ?: 0) + 1,
                    lastUsed = now,
                ),
            )
        }
    }

    /** @param learnCategory remember the item's category for this name next time. */
    suspend fun updateItem(item: ItemEntity, learnCategory: Boolean) {
        db.withTransaction {
            dao.updateItem(item)
            if (learnCategory) {
                val key = historyKey(item.name)
                val history = dao.getHistory(key)
                dao.upsertHistory(
                    HistoryEntity(
                        nameKey = key,
                        name = item.name,
                        category = item.category,
                        uses = history?.uses ?: 1,
                        lastUsed = history?.lastUsed ?: now(),
                    ),
                )
            }
        }
    }

    suspend fun setChecked(item: ItemEntity, checked: Boolean) =
        dao.setChecked(item.id, checked, if (checked) now() else null)

    suspend fun deleteItem(id: Long) = dao.deleteItem(id)

    suspend fun deleteChecked(listId: Long) = dao.deleteChecked(listId)

    /**
     * Sorts the list once. Applying the sort that is already active restores
     * the original added order instead. Items added later are appended at the end.
     */
    suspend fun applySort(listId: Long, mode: SortMode) {
        db.withTransaction {
            val list = dao.getList(listId) ?: return@withTransaction
            val items = dao.getItems(listId)
            val target = if (mode == SortMode.ADDED || list.activeSort == mode.name) SortMode.ADDED else mode
            val ordered = when (target) {
                SortMode.ADDED -> items.sortedWith(compareBy({ it.addedAt }, { it.id }))
                SortMode.TYPE -> items.sortedWith(
                    compareBy({ Category.fromKey(it.category).ordinal }, { it.sortOrder }),
                )
                SortMode.ALPHABETICAL -> {
                    val collator = Collator.getInstance()
                    items.sortedWith { a, b -> collator.compare(a.name, b.name) }
                }
            }
            dao.updateItems(ordered.mapIndexed { index, item -> item.copy(sortOrder = index.toLong()) })
            dao.setActiveSort(listId, if (target == SortMode.ADDED) null else target.name)
        }
    }

    private fun now() = System.currentTimeMillis()

    private fun historyKey(name: String) = name.trim().lowercase(Locale.ROOT)
}
