package app.handlingslistan.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.handlingslistan.R
import app.handlingslistan.domain.Categorizer
import app.handlingslistan.domain.Category
import app.handlingslistan.domain.QuantityParser
import app.handlingslistan.domain.Suggestion
import app.handlingslistan.domain.Suggestions
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddItemScreen(listId: Long, onDone: () -> Unit) {
    val vm = appViewModel(key = "add-$listId") { AddItemViewModel(it.repository, listId) }
    val history by vm.history.collectAsStateWithLifecycle()
    val inList by vm.inList.collectAsStateWithLifecycle()
    var text by rememberSaveable { mutableStateOf("") }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    val parsed = remember(text) { QuantityParser.parse(text) }
    val suggestions = remember(text, history, inList) {
        Suggestions.suggest(text, history, inList)
    }

    fun confirmAdded(name: String, quantity: String?, unit: String?) {
        text = ""
        val label = listOfNotNull(QuantityParser.format(quantity, unit), name).joinToString(" ")
        scope.launch {
            snackbar.currentSnackbarData?.dismiss()
            snackbar.showSnackbar(context.getString(R.string.added_item, label), duration = SnackbarDuration.Short)
        }
    }

    // Enter adds the text exactly as typed (only the amount is split off).
    fun submit() {
        if (parsed.name.isBlank()) return
        vm.addRaw(text)
        confirmAdded(parsed.name, parsed.quantity, parsed.unit)
    }

    // A suggestion replaces the typed name but keeps a typed amount ("400g yog" -> "400 g yoghurt").
    fun pick(suggestion: Suggestion) {
        vm.add(suggestion.name, parsed.quantity, parsed.unit)
        confirmAdded(suggestion.name, parsed.quantity, parsed.unit)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = appBarColors(),
                title = { Text(stringResource(R.string.add_item)) },
                navigationIcon = {
                    IconButton(onClick = onDone) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                },
                actions = {
                    TextButton(
                        onClick = onDone,
                        colors = ButtonDefaults.textButtonColors(contentColor = LocalContentColor.current),
                    ) { Text(stringResource(R.string.done)) }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbar, Modifier.imePadding()) },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding(),
        ) {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                textStyle = MaterialTheme.typography.titleLarge,
                singleLine = true,
                trailingIcon = {
                    if (text.isNotEmpty()) {
                        IconButton(onClick = { text = "" }) {
                            Icon(Icons.Default.Close, contentDescription = stringResource(R.string.clear))
                        }
                    }
                },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { submit() }),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .focusRequester(focus),
            )

            LazyColumn(Modifier.fillMaxSize()) {
                if (parsed.name.isNotBlank()) {
                    item(key = "preview") {
                        SuggestionRow(
                            name = parsed.name,
                            quantity = QuantityParser.format(parsed.quantity, parsed.unit),
                            category = history.firstOrNull { it.name.equals(parsed.name.trim(), ignoreCase = true) }?.category
                                ?: Categorizer.categorize(parsed.name),
                            trailing = stringResource(R.string.add),
                            highlighted = true,
                            onClick = { submit() },
                        )
                    }
                }
                if (suggestions.isNotEmpty()) {
                    item(key = "header") {
                        Text(
                            stringResource(if (text.isBlank()) R.string.frequent else R.string.suggestions),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(start = 20.dp, top = 16.dp, bottom = 4.dp),
                        )
                    }
                    items(suggestions, key = { "s-" + it.name }) { s ->
                        SuggestionRow(
                            name = s.name,
                            quantity = QuantityParser.format(parsed.quantity, parsed.unit),
                            category = s.category,
                            trailing = if (s.inList) stringResource(R.string.in_list) else null,
                            highlighted = false,
                            onClick = { pick(s) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SuggestionRow(
    name: String,
    quantity: String?,
    category: Category,
    trailing: String?,
    highlighted: Boolean,
    onClick: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CategoryIcon(category, size = 36)
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(
                name,
                style = MaterialTheme.typography.titleMedium,
                color = if (highlighted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (quantity != null) {
                Text(quantity, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (trailing != null) {
            Text(trailing, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (highlighted) {
            Spacer(Modifier.width(4.dp))
            Icon(Icons.Default.Add, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        }
    }
}
