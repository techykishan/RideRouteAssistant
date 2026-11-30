package com.personalrideassistant.feature.settings

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun SettingsScreen(viewModel: SettingsViewModel? = null) {
    val exportState by (viewModel?.exportState ?: mutableStateOf(ExportState.Idle)).collectAsState()
    val importState by (viewModel?.importState ?: mutableStateOf(ImportState.Idle)).collectAsState()

    var showExportDialog by remember { mutableStateOf(false) }
    var showImportDialog by remember { mutableStateOf(false) }
    var importContent by remember { mutableStateOf("") }
    var importFormat by remember { mutableStateOf("CSV") }

    if (showExportDialog) {
        ExportDialog(
            exportState = exportState,
            onDismiss = {
                showExportDialog = false
                viewModel?.resetExportState()
            },
        )
    }

    if (showImportDialog) {
        ImportDialog(
            importState = importState,
            format = importFormat,
            onFormatChange = { importFormat = it },
            onImport = { content, format ->
                importContent = content
                when (format) {
                    "CSV" -> viewModel?.importFromCsv(content)
                    "JSON" -> viewModel?.importFromJson(content)
                }
            },
            onConfirm = {
                when (importFormat) {
                    "CSV" -> viewModel?.confirmImportCsv(importContent)
                    "JSON" -> viewModel?.confirmImportJson(importContent)
                }
            },
            onDismiss = {
                showImportDialog = false
                viewModel?.resetImportState()
            },
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        Text("Settings", style = MaterialTheme.typography.headlineSmall)

        // Export section
        Text("Data Export", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 16.dp))
        Text(
            "Export your ride history and preferences to backup or use elsewhere",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 4.dp),
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
        ) {
            Button(
                onClick = { viewModel?.exportToCsv(); showExportDialog = true },
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp),
            ) {
                Text("Export CSV")
            }
            Button(
                onClick = { viewModel?.exportToJson(); showExportDialog = true },
                modifier = Modifier.weight(1f),
            ) {
                Text("Export JSON")
            }
        }

        Divider(modifier = Modifier.padding(vertical = 16.dp))

        // Import section
        Text("Data Import", style = MaterialTheme.typography.titleMedium)
        Text(
            "Import previously exported backup files. Existing data is preserved.",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 4.dp),
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
        ) {
            Button(
                onClick = { showImportDialog = true; importFormat = "CSV" },
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp),
            ) {
                Text("Import CSV")
            }
            Button(
                onClick = { showImportDialog = true; importFormat = "JSON" },
                modifier = Modifier.weight(1f),
            ) {
                Text("Import JSON")
            }
        }

        Divider(modifier = Modifier.padding(vertical = 16.dp))

        // Info section
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer
            ),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("About", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text("Personal Ride Assistant v0.1.0", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 8.dp))
                Text("All data is stored locally on your device.", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 4.dp))
                Text("Export files can be edited as CSV or opened in any text editor.", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 4.dp))
            }
        }
    }
}

@Composable
private fun ExportDialog(
    exportState: ExportState,
    onDismiss: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Card(modifier = Modifier.fillMaxWidth(0.9f)) {
            Column(modifier = Modifier.padding(16.dp)) {
                when (exportState) {
                    ExportState.Idle -> {
                        Text("Export", style = MaterialTheme.typography.titleMedium)
                    }

                    ExportState.Exporting -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(modifier = Modifier.padding(end = 16.dp))
                            Text("Exporting...", style = MaterialTheme.typography.bodyLarge)
                        }
                    }

                    is ExportState.Success -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Filled.Check,
                                contentDescription = "Success",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(end = 16.dp),
                            )
                            Column {
                                Text("Export successful", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                                Text("File: ${exportState.fileName}", style = MaterialTheme.typography.bodySmall)
                                Text("Format: ${exportState.format}", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth().padding(top = 16.dp)) {
                            Text("Done")
                        }
                    }

                    is ExportState.Error -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Filled.Close,
                                contentDescription = "Error",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(end = 16.dp),
                            )
                            Column {
                                Text("Export failed", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                                Text(exportState.message, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth().padding(top = 16.dp)) {
                            Text("Dismiss")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ImportDialog(
    importState: ImportState,
    format: String,
    onFormatChange: (String) -> Unit,
    onImport: (String, String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    var fileContent by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Card(modifier = Modifier.fillMaxWidth(0.9f)) {
            Column(modifier = Modifier.padding(16.dp)) {
                when (importState) {
                    ImportState.Idle -> {
                        Text("Import Data", style = MaterialTheme.typography.titleMedium)
                        Text("Paste your ${format} file content below:", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 8.dp))

                        OutlinedTextField(
                            value = fileContent,
                            onValueChange = { fileContent = it },
                            label = { Text("Paste content here") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp),
                            minLines = 5,
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 16.dp),
                        ) {
                            Button(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 8.dp),
                                colors = ButtonDefaults.outlinedButtonColors(),
                            ) {
                                Text("Cancel")
                            }
                            Button(
                                onClick = { onImport(fileContent, format) },
                                modifier = Modifier.weight(1f),
                                enabled = fileContent.isNotBlank(),
                            ) {
                                Text("Import")
                            }
                        }
                    }

                    ImportState.Importing -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(modifier = Modifier.padding(end = 16.dp))
                            Text("Validating...", style = MaterialTheme.typography.bodyLarge)
                        }
                    }

                    is ImportState.Preview -> {
                        Text("Import Preview", style = MaterialTheme.typography.titleMedium)
                        Text("This backup contains:", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 8.dp))
                        Text("• ${importState.rideCount} rides", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 4.dp))
                        if (importState.hasPreferences) {
                            Text("• Your preferences", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 4.dp))
                        }
                        Text("All existing data will be preserved.", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 8.dp, bottom = 16.dp))

                        Row {
                            Button(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 8.dp),
                                colors = ButtonDefaults.outlinedButtonColors(),
                            ) {
                                Text("Cancel")
                            }
                            Button(
                                onClick = onConfirm,
                                modifier = Modifier.weight(1f),
                            ) {
                                Text("Import")
                            }
                        }
                    }

                    is ImportState.Success -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Filled.Check,
                                contentDescription = "Success",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(end = 16.dp),
                            )
                            Column {
                                Text("Import successful", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                                Text("${importState.ridesImported} rides imported", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth().padding(top = 16.dp)) {
                            Text("Done")
                        }
                    }

                    is ImportState.Error -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Filled.Close,
                                contentDescription = "Error",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(end = 16.dp),
                            )
                            Column {
                                Text("Import failed", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                                Text(importState.message, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth().padding(top = 16.dp)) {
                            Text("Dismiss")
                        }
                    }
                }
            }
        }
    }
}
