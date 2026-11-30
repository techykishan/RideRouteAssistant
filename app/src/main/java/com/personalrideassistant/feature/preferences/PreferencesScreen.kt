package com.personalrideassistant.feature.preferences

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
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
import com.personalrideassistant.domain.model.DriverPreferences
import com.personalrideassistant.domain.model.Platform
import com.personalrideassistant.domain.model.RecommendationMode

@Composable
fun PreferencesScreen(viewModel: PreferencesViewModel? = null) {
    val state by (viewModel?.state ?: mutableStateOf(PreferencesState.Loading)).collectAsState()

    when (state) {
        PreferencesState.Loading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
        }

        is PreferencesState.Success -> {
            PreferencesContent(
                preferences = (state as PreferencesState.Success).preferences,
                onPreferencesChanged = { prefs ->
                    viewModel?.updatePreferences(prefs)
                }
            )
        }

        is PreferencesState.Error -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Error: ${(state as PreferencesState.Error).message}",
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PreferencesContent(
    preferences: DriverPreferences,
    onPreferencesChanged: (DriverPreferences) -> Unit,
) {
    var minFare by remember { mutableStateOf(preferences.minFarePaise?.div(100)?.toString() ?: "") }
    var maxFare by remember { mutableStateOf(preferences.maxFarePaise?.div(100)?.toString() ?: "") }
    var minDistance by remember { mutableStateOf(preferences.minTripDistanceMeters?.div(1000)?.toString() ?: "") }
    var maxDistance by remember { mutableStateOf(preferences.maxTripDistanceMeters?.div(1000)?.toString() ?: "") }
    var minFarePerKm by remember { mutableStateOf(preferences.minFarePerKmPaise?.div(100)?.toString() ?: "") }
    var maxPickupDistance by remember { mutableStateOf(preferences.maxPickupDistanceMeters?.div(1000)?.toString() ?: "") }

    var enabledPlatforms by remember { mutableStateOf(preferences.enabledPlatforms) }
    var recommendationMode by remember { mutableStateOf(preferences.recommendationMode) }
    var requireKnownFare by remember { mutableStateOf(preferences.requireKnownFare) }
    var requireKnownDistance by remember { mutableStateOf(preferences.requireKnownDistance) }

    var uberExpanded by remember { mutableStateOf(false) }
    var olaExpanded by remember { mutableStateOf(false) }
    var rapidoExpanded by remember { mutableStateOf(false) }
    var modeExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        Text("Ride Preferences", style = MaterialTheme.typography.headlineSmall)

        Text("Fares (₹)", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 16.dp))
        OutlinedTextField(
            value = minFare,
            onValueChange = { minFare = it },
            label = { Text("Minimum Fare") },
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = maxFare,
            onValueChange = { maxFare = it },
            label = { Text("Maximum Fare") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
        )

        Text("Trip Distance (km)", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 16.dp))
        OutlinedTextField(
            value = minDistance,
            onValueChange = { minDistance = it },
            label = { Text("Minimum Distance") },
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = maxDistance,
            onValueChange = { maxDistance = it },
            label = { Text("Maximum Distance (optional)") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
        )

        Text("Fare Per Km", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 16.dp))
        OutlinedTextField(
            value = minFarePerKm,
            onValueChange = { minFarePerKm = it },
            label = { Text("Minimum ₹/km") },
            modifier = Modifier.fillMaxWidth(),
        )

        Text("Pickup", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 16.dp))
        OutlinedTextField(
            value = maxPickupDistance,
            onValueChange = { maxPickupDistance = it },
            label = { Text("Maximum Pickup Distance (km)") },
            modifier = Modifier.fillMaxWidth(),
        )

        Text("Platforms", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 16.dp))

        Row(modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)) {
            Checkbox(
                checked = Platform.UBER in enabledPlatforms,
                onCheckedChange = {
                    enabledPlatforms = if (it) enabledPlatforms + Platform.UBER else enabledPlatforms - Platform.UBER
                }
            )
            Text("Uber", modifier = Modifier.align(Alignment.CenterVertically))
        }

        Row(modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)) {
            Checkbox(
                checked = Platform.OLA in enabledPlatforms,
                onCheckedChange = {
                    enabledPlatforms = if (it) enabledPlatforms + Platform.OLA else enabledPlatforms - Platform.OLA
                }
            )
            Text("Ola", modifier = Modifier.align(Alignment.CenterVertically))
        }

        Row(modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)) {
            Checkbox(
                checked = Platform.RAPIDO in enabledPlatforms,
                onCheckedChange = {
                    enabledPlatforms = if (it) enabledPlatforms + Platform.RAPIDO else enabledPlatforms - Platform.RAPIDO
                }
            )
            Text("Rapido", modifier = Modifier.align(Alignment.CenterVertically))
        }

        Text("Settings", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 16.dp))

        ExposedDropdownMenuBox(
            expanded = modeExpanded,
            onExpandedChange = { modeExpanded = it }
        ) {
            OutlinedTextField(
                value = recommendationMode.name,
                onValueChange = {},
                label = { Text("Recommendation Mode") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = modeExpanded) },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth(),
                readOnly = true,
            )
            ExposedDropdownMenu(
                expanded = modeExpanded,
                onDismissRequest = { modeExpanded = false }
            ) {
                RecommendationMode.values().forEach { mode ->
                    DropdownMenuItem(
                        text = { Text(mode.name) },
                        onClick = {
                            recommendationMode = mode
                            modeExpanded = false
                        }
                    )
                }
            }
        }

        Row(modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)) {
            Checkbox(
                checked = requireKnownFare,
                onCheckedChange = { requireKnownFare = it }
            )
            Text("Require Known Fare", modifier = Modifier.align(Alignment.CenterVertically))
        }

        Row(modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)) {
            Checkbox(
                checked = requireKnownDistance,
                onCheckedChange = { requireKnownDistance = it }
            )
            Text("Require Known Distance", modifier = Modifier.align(Alignment.CenterVertically))
        }

        Button(
            onClick = {
                val updated = DriverPreferences(
                    minFarePaise = minFare.toLongOrNull()?.times(100),
                    maxFarePaise = maxFare.toLongOrNull()?.times(100),
                    minTripDistanceMeters = minDistance.toLongOrNull()?.times(1000),
                    maxTripDistanceMeters = maxDistance.toLongOrNull()?.times(1000),
                    minFarePerKmPaise = minFarePerKm.toLongOrNull()?.times(100),
                    maxPickupDistanceMeters = maxPickupDistance.toLongOrNull()?.times(1000),
                    enabledPlatforms = enabledPlatforms,
                    recommendationMode = recommendationMode,
                    requireKnownFare = requireKnownFare,
                    requireKnownDistance = requireKnownDistance,
                )
                onPreferencesChanged(updated)
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp)
        ) {
            Text("Save Preferences")
        }
    }
}
