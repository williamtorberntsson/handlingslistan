package app.handlingslistan.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeFloatingActionButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.handlingslistan.R
import app.handlingslistan.data.ListSummary
import app.handlingslistan.data.ShoppingListEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(onOpenList: (Long) -> Unit, onCreateList: () -> Unit) {
    val vm = appViewModel { MainViewModel(it.repository) }
    val lists by vm.lists.collectAsStateWithLifecycle()
    var renameTarget by remember { mutableStateOf<ShoppingListEntity?>(null) }
    var deleteTarget by remember { mutableStateOf<ShoppingListEntity?>(null) }

    Scaffold(
        topBar = { TopAppBar(title = { Text(stringResource(R.string.lists_title)) }, colors = appBarColors()) },
        floatingActionButton = {
            LargeFloatingActionButton(
                onClick = onCreateList,
                containerColor = MaterialTheme.colorScheme.tertiary,
                contentColor = MaterialTheme.colorScheme.onTertiary,
            ) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.new_list), modifier = Modifier.size(36.dp))
            }
        },
    ) { padding ->
        val current = lists
        when {
            current == null -> Unit
            current.isEmpty() -> EmptyLists(Modifier.padding(padding), onCreateList)
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 120.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(current, key = { it.list.id }) { summary ->
                    ListCard(
                        summary = summary,
                        onClick = { onOpenList(summary.list.id) },
                        onRename = { renameTarget = summary.list },
                        onDelete = { deleteTarget = summary.list },
                    )
                }
            }
        }
    }

    renameTarget?.let { list ->
        RenameDialog(
            currentName = list.name,
            onDismiss = { renameTarget = null },
            onRename = { vm.rename(list.id, it); renameTarget = null },
        )
    }
    deleteTarget?.let { list ->
        ConfirmDialog(
            title = stringResource(R.string.delete_list_title, list.name),
            body = stringResource(R.string.delete_list_body),
            confirmLabel = stringResource(R.string.delete),
            onDismiss = { deleteTarget = null },
            onConfirm = { vm.delete(list.id); deleteTarget = null },
        )
    }
}

@Composable
private fun ListCard(summary: ListSummary, onClick: () -> Unit, onRename: () -> Unit, onDelete: () -> Unit) {
    var menuOpen by remember { mutableStateOf(false) }
    val progressDescription = stringResource(R.string.progress_cd, summary.checkedCount, summary.total)
    val accent = listAccent(summary.list.id)
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = listColor(summary.list.id)),
    ) {
        Row(
            Modifier.padding(start = 20.dp, top = 16.dp, bottom = 16.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    summary.list.name,
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { if (summary.total == 0) 0f else summary.checkedCount.toFloat() / summary.total },
                    modifier = Modifier.fillMaxWidth(),
                    color = accent,
                    trackColor = accent.copy(alpha = 0.25f),
                )
            }
            Spacer(Modifier.width(16.dp))
            Text(
                "${summary.checkedCount}/${summary.total}",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = accent,
                modifier = Modifier.semantics { contentDescription = progressDescription },
            )
            Box {
                IconButton(onClick = { menuOpen = true }) {
                    Icon(Icons.Default.MoreVert, contentDescription = stringResource(R.string.more_options))
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    DropdownMenuItem(text = { Text(stringResource(R.string.rename)) }, onClick = { menuOpen = false; onRename() })
                    DropdownMenuItem(text = { Text(stringResource(R.string.delete)) }, onClick = { menuOpen = false; onDelete() })
                }
            }
        }
    }
}

@Composable
private fun EmptyLists(modifier: Modifier, onCreateList: () -> Unit) {
    Column(
        modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("🛒", fontSize = 72.sp)
        Spacer(Modifier.height(16.dp))
        Text(stringResource(R.string.empty_lists_title), style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text(
            stringResource(R.string.empty_lists_body),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(24.dp))
        Button(onClick = onCreateList, modifier = Modifier.height(56.dp)) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.create_first_list), style = MaterialTheme.typography.titleMedium)
        }
    }
}
