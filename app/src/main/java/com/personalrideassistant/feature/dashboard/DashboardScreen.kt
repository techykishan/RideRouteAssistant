package com.personalrideassistant.feature.dashboard

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun DashboardScreen(viewModel: DashboardViewModel? = null) {
    val uiState by (viewModel?.uiState ?: mutableStateOf(DashboardUiState.Loading)).collectAsState()

    when (uiState) {
        DashboardUiState.Loading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }

        is DashboardUiState.Success -> {
            DashboardContent(
                state = uiState as DashboardUiState.Success,
                onRefresh = { viewModel?.refreshSummaries() }
            )
        }

        is DashboardUiState.Error -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "Error: ${(uiState as DashboardUiState.Error).message}",
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}

@Composable
private fun DashboardContent(
    state: DashboardUiState.Success,
    onRefresh: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Dashboard", style = MaterialTheme.typography.headlineSmall)
            Box(modifier = Modifier.weight(1f))
            IconButton(onClick = onRefresh) {
                Icon(Icons.Filled.Refresh, contentDescription = "Refresh")
            }
        }

        // Today's Summary
        SummaryCard(summary = state.today)

        // Week's Summary
        SummaryCard(summary = state.week)

        // Month's Summary
        SummaryCard(summary = state.month)

        // Empty state
        if (state.today.tripCount == 0 && state.week.tripCount == 0) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                ),
            ) {
                Text(
                    text = "No rides recorded yet. Evaluate a ride to get started.",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(16.dp),
                )
            }
        }
    }
}

@Composable
private fun SummaryCard(summary: EarningsSummary) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = summary.period,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )

            // Summary grid
            Row(modifier = Modifier.fillMaxWidth().padding(top = 12.dp)) {
                SummaryItem(
                    label = "Earnings",
                    value = "₹${summary.totalEarningsPaise / 100.0}",
                    modifier = Modifier.weight(1f),
                )
                SummaryItem(
                    label = "Tips",
                    value = "₹${summary.totalTipsPaise / 100.0}",
                    modifier = Modifier.weight(1f),
                )
            }

            Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                SummaryItem(
                    label = "Expenses",
                    value = "₹${summary.totalExpensesPaise / 100.0}",
                    modifier = Modifier.weight(1f),
                )
                SummaryItem(
                    label = "Net",
                    value = "₹${((summary.totalEarningsPaise + summary.totalTipsPaise) - summary.totalExpensesPaise) / 100.0}",
                    modifier = Modifier.weight(1f),
                )
            }

            Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                SummaryItem(
                    label = "Trips",
                    value = "${summary.tripCount}",
                    modifier = Modifier.weight(1f),
                )
                SummaryItem(
                    label = "Avg ₹/km",
                    value = if (summary.averageFarePerKmPaise != null) {
                        "₹${summary.averageFarePerKmPaise / 100.0}"
                    } else {
                        "—"
                    },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun SummaryItem(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}
