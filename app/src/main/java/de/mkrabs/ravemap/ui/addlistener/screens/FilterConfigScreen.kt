package de.mkrabs.ravemap.ui.addlistener.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.InputChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import de.mkrabs.ravemap.domain.model.FilterMode
import de.mkrabs.ravemap.ui.addlistener.AddListenerUiState
import kotlinx.coroutines.flow.SharedFlow

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FilterConfigScreen(
    uiState: AddListenerUiState,
    onFilterModeChanged: (FilterMode) -> Unit,
    onAddKeyword: (String) -> Unit,
    onRemoveKeyword: (String) -> Unit,
    onSave: () -> Unit,
    saveComplete: SharedFlow<Boolean>,
    onBack: () -> Unit,
    onFinished: () -> Unit,
) {
    var keywordInput by remember { mutableStateOf("") }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        saveComplete.collect { success ->
            if (success) {
                onFinished()
            } else {
                snackbarHostState.showSnackbar("Failed to save listener. Please try again.")
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Configure Filter") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Selected app info
            uiState.selectedApp?.let { app ->
                Text(
                    text = "App: ${app.appName}",
                    style = MaterialTheme.typography.titleMedium,
                )
            }

            // Filter mode
            Text(
                text = "Filter Mode",
                style = MaterialTheme.typography.titleSmall,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(
                    selected = uiState.filterMode == FilterMode.WHITELIST,
                    onClick = { onFilterModeChanged(FilterMode.WHITELIST) },
                )
                Text(
                    text = "Whitelist",
                    modifier = Modifier.padding(end = 24.dp),
                )
                RadioButton(
                    selected = uiState.filterMode == FilterMode.BLACKLIST,
                    onClick = { onFilterModeChanged(FilterMode.BLACKLIST) },
                )
                Text(text = "Blacklist")
            }

            Text(
                text = if (uiState.filterMode == FilterMode.WHITELIST)
                    "Only forward notifications containing these keywords"
                else
                    "Forward all notifications except those containing these keywords",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            // Keywords input
            Text(
                text = "Keywords",
                style = MaterialTheme.typography.titleSmall,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = keywordInput,
                    onValueChange = { keywordInput = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Add keyword...") },
                    singleLine = true,
                )
                IconButton(
                    onClick = {
                        onAddKeyword(keywordInput)
                        keywordInput = ""
                    },
                    enabled = keywordInput.isNotBlank(),
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Add keyword")
                }
            }

            // Keywords chips
            if (uiState.keywords.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    uiState.keywords.forEach { keyword ->
                        InputChip(
                            selected = false,
                            onClick = { onRemoveKeyword(keyword) },
                            label = { Text(keyword) },
                            trailingIcon = {
                                Icon(
                                    Icons.Filled.Close,
                                    contentDescription = "Remove $keyword",
                                    modifier = Modifier.padding(0.dp),
                                )
                            },
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Save button
            Button(
                onClick = onSave,
                modifier = Modifier.fillMaxWidth(),
                enabled = uiState.selectedApp != null && !uiState.isSaving,
            ) {
                if (uiState.isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.padding(end = 8.dp),
                        strokeWidth = 2.dp,
                    )
                }
                Text("Save Listener")
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
