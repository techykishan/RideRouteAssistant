package com.personalrideassistant.feature.history

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.unit.dp
import com.personalrideassistant.domain.model.Platform
import com.personalrideassistant.domain.model.RideStatus
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun HistoryScreen(viewModel: HistoryViewModel? = null) {
    val uiState by (viewModel?.uiState ?: mutableStateOf(HistoryUiState.Loading)).collectAsState()
    val selectedRide by (viewModel?.selectedRide ?: mutableStateOf(null)).collectAsState()

    if (selectedRide != null) {
        RideDetailScreen(ride = selectedRide!!, onBack = { viewModel?.clearSelection() }, onDelete = { viewModel?.deleteRide(selectedRide!!.id) }, onStatusChange = { viewModel?.updateRideStatus(selectedRide!!.id, it) })
    } else {
        when (uiState) {
            HistoryUiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }

            is HistoryUiState.Success -> {
                HistoryListScreen(
                    rides = (uiState as HistoryUiState.Success).rides,
                    onRideSelected = { viewModel?.selectRide(it) },
                )
            }

            is HistoryUiState.Error -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "Error: ${(uiState as HistoryUiState.Error).message}",
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        }
    }
}

@Composable
private fun HistoryListScreen(
    rides: List<RideSummary>,
    onRideSelected: (Long) -> Unit,
) {
    var platformFilter by remember { mutableStateOf<Platform?>(null) }
    var statusFilter by remember { mutableStateOf<RideStatus?>(null) }
    var platformExpanded by remember { mutableStateOf(false) }
    var statusExpanded by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        // Header
        Text("Ride History", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(16.dp))

        // Filters
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
        ) {
            FilterDropdown(
                label = "Platform",
                selectedValue = platformFilter?.displayName ?: "All",
                isExpanded = platformExpanded,
                onExpandedChange = { platformExpanded = it },
                items = listOf(null) + Platform.values().toList(),
                itemLabel = { it?.displayName ?: "All" },
                onItemSelected = { platformFilter = it; platformExpanded = false },
                modifier = Modifier.weight(1f).padding(end = 8.dp),
            )

            FilterDropdown(
                label = "Status",
                selectedValue = statusFilter?.name ?: "All",
                isExpanded = statusExpanded,
                onExpandedChange = { statusExpanded = it },
                items = listOf(null) + RideStatus.values().toList(),
                itemLabel = { it?.name ?: "All" },
                onItemSelected = { statusFilter = it; statusExpanded = false },
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Ride list
        if (rides.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text("No rides recorded yet", style = MaterialTheme.typography.bodyLarge)
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(rides) { ride ->
                    RideListItem(ride = ride, onSelected = { onRideSelected(ride.id) })
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun <T> FilterDropdown(
    label: String,
    selectedValue: String,
    isExpanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    items: List<T>,
    itemLabel: (T) -> String,
    onItemSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    ExposedDropdownMenuBox(
        expanded = isExpanded,
        onExpandedChange = onExpandedChange,
        modifier = modifier,
    ) {
        OutlinedTextField(
            value = selectedValue,
            onValueChange = {},
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isExpanded) },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth(),
            readOnly = true,
        )
        ExposedDropdownMenu(
            expanded = isExpanded,
            onDismissRequest = { onExpandedChange(false) }
        ) {
            items.forEach { item ->
                DropdownMenuItem(
                    text = { Text(itemLabel(item)) },
                    onClick = {
                        onItemSelected(item)
                        onExpandedChange(false)
                    }
                )
            }
        }
    }
}

@Composable
private fun RideListItem(
    ride: RideSummary,
    onSelected: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp, horizontal = 16.dp),
        colors = CardDefaults.cardColors(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(ride.platform.displayName, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = formatDateTime(ride.createdAtUtc),
                    style = MaterialTheme.typography.bodySmall,
                )
                Row {
                    if (ride.farePaise != null) {
                        Text("₹${ride.farePaise / 100.0}", style = MaterialTheme.typography.bodySmall)
                    }
                    if (ride.distanceMeters != null) {
                        Text(" • ${ride.distanceMeters / 1000.0} km", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            Button(onClick = onSelected, modifier = Modifier.padding(start = 8.dp)) {
                Text("View")
            }
        }
    }
}

@Composable
private fun RideDetailScreen(
    ride: RideDetail,
    onBack: () -> Unit,
    onDelete: () -> Unit,
    onStatusChange: (RideStatus) -> Unit,
) {
    var statusExpanded by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    if (showDeleteConfirm) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.Center,
        ) {
            Card(modifier = Modifier.fillMaxWidth(0.9f)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Delete this ride?", style = MaterialTheme.typography.headlineSmall)
                    Text("This action cannot be undone.", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 8.dp))
                    Row(modifier = Modifier.padding(top = 16.dp)) {
                        Button(onClick = { showDeleteConfirm = false }, modifier = Modifier.weight(1f).padding(end = 8.dp), colors = ButtonDefaults.outlinedButtonColors()) {
                            Text("Cancel")
                        }
                        Button(onClick = { onDelete(); showDeleteConfirm = false }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)) {
                            Text("Delete")
                        }
                    }
                }
            }
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                }
                Text("Ride Details", style = MaterialTheme.typography.headlineSmall)
            }

            Card(modifier = Modifier.fillMaxWidth().padding(top = 16.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    DetailRow("Platform", ride.platform.displayName)
                    DetailRow("Status", ride.status.name)
                    DetailRow("Date", formatDateTime(ride.createdAtUtc))
                    if (ride.completedAtUtc != null) {
                        DetailRow("Completed", formatDateTime(ride.completedAtUtc))
                    }
                    if (ride.farePaise != null) {
                        DetailRow("Fare", "₹${ride.farePaise / 100.0}")
                    }
                    if (ride.tipPaise > 0) {
                        DetailRow("Tip", "₹${ride.tipPaise / 100.0}")
                    }
                    if (ride.expensePaise > 0) {
                        DetailRow("Expense", "₹${ride.expensePaise / 100.0}")
                    }
                    if (ride.farePaise != null && ride.tipPaise > 0) {
                        DetailRow("Total Earnings", "₹${(ride.farePaise + ride.tipPaise) / 100.0}")
                    }
                    if (ride.distanceMeters != null) {
                        DetailRow("Distance", "${ride.distanceMeters / 1000.0} km")
                    }
                    if (ride.notes != null) {
                        DetailRow("Notes", ride.notes)
                    }
                }
            }

            // Status change dropdown
            Text("Update Status", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 16.dp))
            ExposedDropdownMenuBox(
                expanded = statusExpanded,
                onExpandedChange = { statusExpanded = it }
            ) {
                OutlinedTextField(
                    value = ride.status.name,
                    onValueChange = {},
                    label = { Text("Status") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = statusExpanded) },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth(),
                    readOnly = true,
                )
                ExposedDropdownMenu(
                    expanded = statusExpanded,
                    onDismissRequest = { statusExpanded = false }
                ) {
                    RideStatus.values().forEach { status ->
                        DropdownMenuItem(
                            text = { Text(status.name) },
                            onClick = {
                                onStatusChange(status)
                                statusExpanded = false
                            }
                        )
                    }
                }
            }

            // Delete button
            Button(
                onClick = { showDeleteConfirm = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
            ) {
                Icon(Icons.Filled.Delete, contentDescription = "Delete", modifier = Modifier.padding(end = 8.dp))
                Text("Delete Ride")
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 8.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(1f))
        Text(value, style = MaterialTheme.typography.bodySmall)
    }
}

private fun formatDateTime(utcMillis: Long): String {
    val instant = Instant.ofEpochMilli(utcMillis)
    val dateTime = LocalDateTime.ofInstant(instant, ZoneId.systemDefault())
    val formatter = DateTimeFormatter.ofPattern("MMM d, yyyy h:mm a")
    return dateTime.format(formatter)
}
