package com.personalrideassistant.feature.evaluate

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
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.personalrideassistant.domain.model.Platform
import com.personalrideassistant.domain.model.RideOutcome

@Composable
fun EvaluateScreen(viewModel: EvaluateViewModel? = null) {
    val uiState by (viewModel?.uiState ?: mutableStateOf(EvaluationUiState.Idle)).collectAsState()

    when (uiState) {
        EvaluationUiState.Idle -> {
            EvaluateFormScreen(viewModel)
        }

        is EvaluationUiState.Result -> {
            EvaluationResultScreen(
                evaluation = (uiState as EvaluationUiState.Result).evaluation,
                onSave = { viewModel?.saveEvaluation() },
                onCancel = { viewModel?.resetForm() },
            )
        }

        EvaluationUiState.Evaluating -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }

        EvaluationUiState.Saving -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator()
                    Text("Saving...", modifier = Modifier.padding(top = 16.dp))
                }
            }
        }

        is EvaluationUiState.Saved -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = "Saved",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 16.dp),
                    )
                    Text("Ride saved successfully", style = MaterialTheme.typography.bodyLarge)
                    Button(
                        onClick = { viewModel?.resetForm() },
                        modifier = Modifier.padding(top = 16.dp),
                    ) {
                        Text("Evaluate Another Ride")
                    }
                }
            }
        }

        is EvaluationUiState.Error -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Error",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(bottom = 16.dp),
                    )
                    Text(
                        text = "Error: ${(uiState as EvaluationUiState.Error).message}",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    Button(
                        onClick = { viewModel?.resetForm() },
                        modifier = Modifier.padding(top = 16.dp),
                    ) {
                        Text("Try Again")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EvaluateFormScreen(viewModel: EvaluateViewModel?) {
    val selectedPlatform by (viewModel?.selectedPlatform ?: mutableStateOf(Platform.UBER)).collectAsState()
    val fareText by (viewModel?.fareText ?: mutableStateOf("")).collectAsState()
    val distanceText by (viewModel?.distanceText ?: mutableStateOf("")).collectAsState()
    val pickupDistanceText by (viewModel?.pickupDistanceText ?: mutableStateOf("")).collectAsState()
    val durationText by (viewModel?.durationText ?: mutableStateOf("")).collectAsState()
    val notesText by (viewModel?.notesText ?: mutableStateOf("")).collectAsState()

    var platformExpanded by androidx.compose.runtime.remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        Text("Evaluate a Ride", style = MaterialTheme.typography.headlineSmall)
        Text(
            "Enter the offer details to get a recommendation",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 4.dp),
        )

        // Platform selector
        Text("Platform", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 16.dp))
        ExposedDropdownMenuBox(
            expanded = platformExpanded,
            onExpandedChange = { platformExpanded = it }
        ) {
            OutlinedTextField(
                value = selectedPlatform.displayName,
                onValueChange = {},
                label = { Text("Select Platform") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = platformExpanded) },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth(),
                readOnly = true,
            )
            ExposedDropdownMenu(
                expanded = platformExpanded,
                onDismissRequest = { platformExpanded = false }
            ) {
                Platform.values().forEach { platform ->
                    DropdownMenuItem(
                        text = { Text(platform.displayName) },
                        onClick = {
                            viewModel?.setPlatform(platform)
                            platformExpanded = false
                        }
                    )
                }
            }
        }

        // Fare input
        Text("Ride Details", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 16.dp))
        OutlinedTextField(
            value = fareText,
            onValueChange = { viewModel?.setFare(it) },
            label = { Text("Fare (₹)") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
        )

        // Distance input
        OutlinedTextField(
            value = distanceText,
            onValueChange = { viewModel?.setDistance(it) },
            label = { Text("Trip Distance (km)") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
        )

        // Pickup distance input
        OutlinedTextField(
            value = pickupDistanceText,
            onValueChange = { viewModel?.setPickupDistance(it) },
            label = { Text("Pickup Distance (km)") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
        )

        // Duration input
        OutlinedTextField(
            value = durationText,
            onValueChange = { viewModel?.setDuration(it) },
            label = { Text("Est. Duration (minutes)") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
        )

        // Notes
        Text("Additional Info", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 16.dp))
        OutlinedTextField(
            value = notesText,
            onValueChange = { viewModel?.setNotes(it) },
            label = { Text("Notes (optional)") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
        )

        // Evaluate button
        Button(
            onClick = { viewModel?.evaluate() },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp),
        ) {
            Text("Get Recommendation")
        }
    }
}

@Composable
private fun EvaluationResultScreen(
    evaluation: com.personalrideassistant.domain.model.RideEvaluation,
    onSave: () -> Unit,
    onCancel: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        Text("Evaluation Result", style = MaterialTheme.typography.headlineSmall)

        // Outcome card
        val (outcomeColor, outcomeText) = when (evaluation.outcome) {
            RideOutcome.RECOMMENDED -> Pair(MaterialTheme.colorScheme.primary, "✓ Recommended")
            RideOutcome.NOT_RECOMMENDED -> Pair(MaterialTheme.colorScheme.error, "✗ Not Recommended")
            RideOutcome.NEEDS_MORE_INFO -> Pair(MaterialTheme.colorScheme.tertiary, "? Need More Info")
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            colors = CardDefaults.cardColors(
                containerColor = outcomeColor.copy(alpha = 0.1f)
            ),
        ) {
            Text(
                text = outcomeText,
                style = MaterialTheme.typography.headlineSmall,
                color = outcomeColor,
                modifier = Modifier.padding(16.dp),
            )
        }

        // Reasons
        Text("Details", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 16.dp))
        evaluation.reasons.forEach { reason ->
            ReasonCard(reason)
        }

        // Note
        if (evaluation.requiresDriverConfirmation) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer
                ),
            ) {
                Text(
                    text = "Recommendation only — the driver makes the final decision.",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(12.dp),
                )
            }
        }

        // Action buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp),
        ) {
            Button(
                onClick = onCancel,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp),
                colors = ButtonDefaults.outlinedButtonColors(),
            ) {
                Text("Discard")
            }
            Button(
                onClick = onSave,
                modifier = Modifier.weight(1f),
            ) {
                Text("Save Ride")
            }
        }
    }
}

@Composable
private fun ReasonCard(reason: com.personalrideassistant.domain.model.EvaluationReason) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (reason.passed) {
                MaterialTheme.colorScheme.secondaryContainer
            } else {
                MaterialTheme.colorScheme.errorContainer
            }
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = if (reason.passed) Icons.Filled.Check else Icons.Filled.Close,
                contentDescription = null,
                tint = if (reason.passed) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.error
                },
                modifier = Modifier.padding(end = 12.dp),
            )
            Column {
                Text(
                    text = reason.code,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (reason.passed) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.error
                    },
                )
                Text(
                    text = reason.message,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }
    }
}
