package com.breathewise.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.breathewise.app.data.model.*
import com.breathewise.app.ui.components.*
import com.breathewise.app.ui.icons.*

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdvisorScreen(uiState: MainUiState, onRefresh: () -> Unit, onOpenLocations: () -> Unit, modifier: Modifier = Modifier) {
    val report = uiState.advisorReport
    when {
        uiState.snapshot == null && uiState.errorMessage != null -> ErrorStateView(uiState.errorMessage, uiState.isOfflineError, onRefresh, onOpenLocations, modifier)
        uiState.snapshot == null || report == null -> LoadingStateView(uiState.selectedLocation.name, modifier)
        else -> ResponsiveContentContainer(modifier) { _ ->
            LazyColumn(contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
                item { ScreenIntro("Move with awareness", "Make outside feel better.", "A practical outlook for ${uiState.selectedLocation.name}, with the reasons behind every suggestion.") }
                item { DataStatusCard(uiState, onRefresh) }
                item {
                    Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.primaryContainer) {
                        Column(Modifier.fillMaxWidth().padding(24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Text("YOUR OUTDOOR OUTLOOK", style = MaterialTheme.typography.labelMedium,
                                letterSpacing = 1.5.sp, color = MaterialTheme.colorScheme.onPrimaryContainer)
                            StatusPill(report.overallSuitability.label, suitabilityColor(report.overallSuitability))
                            Text(report.headline, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onPrimaryContainer)
                            Text("Based on air quality, temperature, wind and rain. This is general guidance, not a medical assessment.",
                                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                    }
                }
                item {
                    BreatheCard {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Icon(Icons.Outlined.Schedule, null, tint = MaterialTheme.colorScheme.primary)
                            Text("A better hour", style = MaterialTheme.typography.titleLarge)
                        }
                        Spacer(Modifier.height(12.dp))
                        if (report.bestWindow != null) {
                            Text(report.bestWindow.displayRange, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.height(8.dp))
                            Text(report.bestWindow.reason, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            Text("No qualifying hour yet", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(6.dp))
                            Text("The upcoming forecast has no complete hour that meets the app’s lower-impact rules. Missing, stale or adverse conditions are never counted as suitable.",
                                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                item { SectionHeader("Find your pace", subtitle = "Different activities, different exposure. Tap to see why.") }
                items(report.recommendations, key = { it.activity.name }) { recommendation ->
                    var expanded by rememberSaveable(recommendation.activity) { mutableStateOf(false) }
                    val icon = when (recommendation.activity) {
                        ActivityType.WALKING -> Icons.AutoMirrored.Outlined.DirectionsWalk
                        ActivityType.JOGGING -> Icons.AutoMirrored.Outlined.DirectionsRun
                        ActivityType.CYCLING -> Icons.AutoMirrored.Outlined.DirectionsBike
                        ActivityType.GENERAL_OUTDOORS -> Icons.Outlined.Park
                    }
                    BreatheCard {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Surface(shape = MaterialTheme.shapes.small, color = MaterialTheme.colorScheme.primaryContainer) {
                                Icon(icon, null, Modifier.padding(12.dp).size(24.dp), tint = MaterialTheme.colorScheme.primary)
                            }
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                Text(recommendation.activity.title, style = MaterialTheme.typography.titleLarge)
                                StatusPill(recommendation.suitability.label, suitabilityColor(recommendation.suitability))
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        Text(recommendation.summary, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        TextButton(onClick = { expanded = !expanded }, contentPadding = PaddingValues(top = 10.dp, bottom = 0.dp)) {
                            Text(if (expanded) "Hide reasoning −" else "Why this recommendation +")
                        }
                        AnimatedVisibility(expanded) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
                                recommendation.reasons.forEach { reason ->
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text("•", color = MaterialTheme.colorScheme.primary)
                                        Text(reason, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }
                item { SourceNotes(uiState) }
                item { Text(report.disclaimer, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)) }
            }
        }
    }
}
