package com.breathewise.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.breathewise.app.data.model.MainUiState
import com.breathewise.app.repository.TimeFormatting
import kotlinx.coroutines.delay

/** Decorative, native Compose artwork. It never encodes an environmental measurement. */
@Composable
fun OrbitArtwork(modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.primary) {
    Canvas(modifier = modifier) {
        val c = center
        val r = size.minDimension * .32f
        drawCircle(color.copy(alpha = .08f), r * 1.5f, c)
        drawCircle(color.copy(alpha = .12f), r * 1.12f, c, style = Stroke(1.dp.toPx()))
        drawCircle(color.copy(alpha = .25f), r * .72f, c, style = Stroke(1.dp.toPx()))
        drawCircle(color.copy(alpha = .18f), r * .4f, c)
        drawCircle(color, r * .12f, Offset(c.x + r * .8f, c.y - r * .8f))
        drawCircle(color.copy(alpha = .5f), r * .06f, Offset(c.x - r, c.y + r * .5f))
        drawArc(color.copy(alpha = .6f), 185f, 72f, false,
            topLeft = Offset(c.x-r,c.y-r), size = Size(r*2,r*2), style = Stroke(2.dp.toPx()))
    }
}

@Composable
fun ScreenIntro(eyebrow: String, title: String, description: String, modifier: Modifier = Modifier) {
    Column(modifier.padding(top = 8.dp, bottom = 6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(eyebrow.uppercase(), style = MaterialTheme.typography.labelMedium,
            letterSpacing = 1.6.sp, color = MaterialTheme.colorScheme.primary)
        Text(title, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground)
        Text(description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Fresh reuse is neutral. Only an actual fallback/stale snapshot is shown as a warning. */
@Composable
fun DataStatusCard(state: MainUiState, onRefresh: () -> Unit) {
    val snapshot = state.snapshot ?: return
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(snapshot.fetchedAtEpochMillis) {
        while (true) { now = System.currentTimeMillis(); delay(60_000L) }
    }
    val stale = now - snapshot.fetchedAtEpochMillis > 15 * 60_000L || now < snapshot.fetchedAtEpochMillis
    val fallback = state.isShowingCachedData && state.errorMessage != null
    val warning = fallback || stale
    val title = when {
        state.isRefreshing -> "Updating conditions…"
        fallback -> "Saved reading · update unavailable"
        stale -> "Saved reading · refresh recommended"
        snapshot.sourceWarnings.isNotEmpty() -> "Some sources are unavailable"
        state.isShowingCachedData -> "Recently updated · saved on device"
        else -> "Updated from Open-Meteo"
    }
    Surface(shape = MaterialTheme.shapes.medium,
        color = if (warning) MaterialTheme.colorScheme.errorContainer.copy(alpha = .45f) else MaterialTheme.colorScheme.surface) {
        Column(Modifier.fillMaxWidth().padding(start = 16.dp, top = 10.dp, end = 8.dp, bottom = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(Modifier.size(7.dp).background(
                    if (warning) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary, CircleShape))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(title, style = MaterialTheme.typography.labelLarge)
                    Text("Fetched ${TimeFormatting.formatEpochMillis(snapshot.fetchedAtEpochMillis)}",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = onRefresh, enabled = !state.isRefreshing) {
                    if (state.isRefreshing) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                    else Icon(Icons.Outlined.Refresh, "Refresh conditions")
                }
            }
            if (fallback) Text(state.errorMessage.orEmpty(), style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(start = 17.dp, top = 6.dp, end = 8.dp))
        }
    }
}

@Composable
fun SourceNotes(state: MainUiState) {
    val warnings = state.snapshot?.sourceWarnings.orEmpty()
    if (warnings.isNotEmpty()) BreatheCard {
        Text("Partial data", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.error)
        Spacer(Modifier.height(6.dp))
        warnings.forEach { Text(it, style = MaterialTheme.typography.bodySmall) }
    }
}
