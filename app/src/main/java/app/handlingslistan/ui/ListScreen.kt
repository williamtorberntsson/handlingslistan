package app.handlingslistan.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.handlingslistan.R
import app.handlingslistan.ShoppingApp
import app.handlingslistan.data.ItemEntity
import app.handlingslistan.data.SortMode
import app.handlingslistan.domain.Category
import app.handlingslistan.domain.QuantityParser
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListScreen(listId: Long, onBack: () -> Unit, onAddItem: () -> Unit, onListGone: () -> Unit) {
    val app = LocalContext.current.applicationContext as ShoppingApp
    val vm = appViewModel(key = "list-$listId") { ListViewModel(it.repository, listId) }
    val state by vm.state.collectAsStateWithLifecycle()

    LaunchedEffect(listId) { app.prefs.lastListId = listId }

    var menuOpen by remember { mutableStateOf(false) }
    var confirmDeleteChecked by remember { mutableStateOf(false) }
    var renaming by remember { mutableStateOf(false) }
    var editingId by rememberSaveable { mutableStateOf<Long?>(null) }

    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val sort: (SortMode) -> Unit = { mode ->
        menuOpen = false
        vm.sort(mode)
        scope.launch { listState.animateScrollToItem(0) }
    }

    val s = state ?: return
    val list = s.list
    if (list == null) {
        LaunchedEffect(Unit) { onListGone() }
        return
    }
    val activeSort = list.activeSort?.let { runCatching { SortMode.valueOf(it) }.getOrNull() }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = appBarColors(),
                title = { Text(list.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                },
                actions = {
                    Box {
                        IconButton(onClick = { menuOpen = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = stringResource(R.string.more_options))
                        }
                        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                            SortMenuItem(R.string.sort_by_type, activeSort == SortMode.TYPE) {
                                sort(SortMode.TYPE)
                            }
                            SortMenuItem(R.string.sort_alpha, activeSort == SortMode.ALPHABETICAL) {
                                sort(SortMode.ALPHABETICAL)
                            }
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.restore_order)) },
                                enabled = activeSort != null,
                                onClick = { sort(SortMode.ADDED) },
                            )
                            HorizontalDivider()
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.delete_checked)) },
                                enabled = s.checked.isNotEmpty(),
                                leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null) },
                                onClick = { menuOpen = false; confirmDeleteChecked = true },
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.rename_list)) },
                                onClick = { menuOpen = false; renaming = true },
                            )
                        }
                    }
                },
            )
        },
        bottomBar = {
            Surface(tonalElevation = 3.dp) {
                Button(
                    onClick = onAddItem,
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(16.dp)
                        .height(56.dp),
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.add_item), style = MaterialTheme.typography.titleMedium)
                }
            }
        },
    ) { padding ->
        if (s.unchecked.isEmpty() && s.checked.isEmpty()) {
            EmptyItems(Modifier.padding(padding))
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(bottom = 8.dp),
            ) {
                // A fixed first item: the list keeps its scroll position anchored to the first
                // visible item, so without this, checking or sorting the top item would make
                // the list jump to follow it.
                item(key = "top") { Spacer(Modifier.height(8.dp)) }
                items(s.unchecked, key = { it.id }) { item ->
                    ItemRow(
                        item = item,
                        onToggle = { vm.toggle(item) },
                        onClick = { editingId = item.id },
                        modifier = Modifier.animateItem(),
                    )
                }
                if (s.checked.isNotEmpty()) {
                    item(key = "checked-header") {
                        CheckedHeader(
                            count = s.checked.size,
                            collapsed = list.checkedCollapsed,
                            onToggleCollapsed = { vm.setCheckedCollapsed(!list.checkedCollapsed) },
                            onDeleteChecked = { confirmDeleteChecked = true },
                            modifier = Modifier.animateItem(),
                        )
                    }
                    if (!list.checkedCollapsed) {
                        items(s.checked, key = { it.id }) { item ->
                            ItemRow(
                                item = item,
                                onToggle = { vm.toggle(item) },
                                onClick = { editingId = item.id },
                                modifier = Modifier.animateItem(),
                            )
                        }
                    }
                }
            }
        }
    }

    if (confirmDeleteChecked) {
        ConfirmDialog(
            title = stringResource(R.string.delete_checked_title),
            body = pluralStringResource(R.plurals.delete_checked_body, s.checked.size, s.checked.size),
            confirmLabel = stringResource(R.string.delete),
            onDismiss = { confirmDeleteChecked = false },
            onConfirm = { vm.deleteChecked(); confirmDeleteChecked = false },
        )
    }
    if (renaming) {
        RenameDialog(
            currentName = list.name,
            onDismiss = { renaming = false },
            onRename = { vm.rename(it); renaming = false },
        )
    }
    val editing = editingId?.let { id -> (s.unchecked + s.checked).firstOrNull { it.id == id } }
    if (editing != null) {
        EditItemSheet(
            item = editing,
            onDismiss = { editingId = null },
            onSave = { updated, learn -> vm.update(updated, learn) },
            onDelete = { vm.delete(editing) },
        )
    }
}

@Composable
private fun SortMenuItem(label: Int, active: Boolean, onClick: () -> Unit) {
    DropdownMenuItem(
        text = {
            Column {
                Text(stringResource(label))
                if (active) {
                    Text(
                        stringResource(R.string.sort_again_restores),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        },
        trailingIcon = if (active) {
            { Icon(Icons.Default.Check, contentDescription = null) }
        } else {
            null
        },
        onClick = onClick,
    )
}

@Composable
private fun ItemRow(item: ItemEntity, onToggle: () -> Unit, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val contentAlpha = if (item.checked) 0.45f else 1f
    val description = stringResource(if (item.checked) R.string.uncheck_item else R.string.check_item, item.name)
    val quantity = QuantityParser.format(item.quantity, item.unit)
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .clickable(onClick = onClick)
            .padding(start = 8.dp, end = 16.dp, top = 2.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TickButton(checked = item.checked, onToggle = onToggle, description = description)
        Spacer(Modifier.width(8.dp))
        Text(
            item.name,
            style = MaterialTheme.typography.titleMedium,
            textDecoration = if (item.checked) TextDecoration.LineThrough else null,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).alpha(contentAlpha),
        )
        if (quantity != null) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.tertiaryContainer,
                modifier = Modifier.padding(horizontal = 8.dp).alpha(contentAlpha),
            ) {
                Text(
                    quantity,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        } else {
            Spacer(Modifier.width(8.dp))
        }
        CategoryIcon(Category.fromKey(item.category), Modifier.alpha(contentAlpha))
    }
}

@Composable
private fun CheckedHeader(
    count: Int,
    collapsed: Boolean,
    onToggleCollapsed: () -> Unit,
    onDeleteChecked: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val rotation by animateFloatAsState(if (collapsed) -90f else 0f, label = "chevron")
    Column(modifier.fillMaxWidth()) {
        HorizontalDivider(Modifier.padding(top = 8.dp))
        Row(
            Modifier
                .fillMaxWidth()
                .clickable(
                    onClickLabel = stringResource(if (collapsed) R.string.expand else R.string.collapse),
                    onClick = onToggleCollapsed,
                )
                .padding(start = 20.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                Icons.Default.KeyboardArrowDown,
                contentDescription = null,
                modifier = Modifier.rotate(rotation),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.width(12.dp))
            Text(
                stringResource(R.string.checked_header, count),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = onDeleteChecked) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = stringResource(R.string.delete_checked),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun EmptyItems(modifier: Modifier) {
    Column(
        modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("📝", fontSize = 64.sp)
        Spacer(Modifier.height(16.dp))
        Text(stringResource(R.string.empty_items), style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text(
            stringResource(R.string.empty_items_body),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}
