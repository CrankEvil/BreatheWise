package com.breathewise.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.breathewise.app.R
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.breathewise.app.data.KoreaLocationCatalog
import com.breathewise.app.data.KoreaPlace
import com.breathewise.app.data.model.*
import com.breathewise.app.ui.components.*
import com.breathewise.app.ui.icons.DeleteOutline
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Application-context asset loading is cached; screen recreation never reparses on the UI thread. */
private object CatalogMemory {
    private val mutex = Mutex()
    private var cached: List<KoreaPlace>? = null
    suspend fun load(context: android.content.Context): List<KoreaPlace> = withContext(Dispatchers.IO) {
        mutex.withLock {
            cached ?: context.assets.open("korea_places.tsv").reader(Charsets.UTF_8)
                .let(KoreaLocationCatalog::parse).also { cached = it }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationsScreen(
    uiState: MainUiState,
    onSelectLocation: (SavedLocation) -> Unit,
    onAddCustomLocation: (name: String, lat: String, lon: String) -> String?,
    onDeleteCustomLocation: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current.applicationContext
    val focus = LocalFocusManager.current
    var catalog by remember { mutableStateOf<List<KoreaPlace>?>(null) }
    var catalogError by remember { mutableStateOf(false) }
    var retry by remember { mutableIntStateOf(0) }
    var regionCode by rememberSaveable { mutableStateOf<String?>(null) }
    var provinceOpen by remember { mutableStateOf(false) }
    var cityOpen by rememberSaveable { mutableStateOf(false) }
    var manualOpen by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    var pendingDelete by rememberSaveable { mutableStateOf<String?>(null) }
    var name by rememberSaveable { mutableStateOf("") }
    var lat by rememberSaveable { mutableStateOf("") }
    var lon by rememberSaveable { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    val region = KoreaLocationCatalog.regions.firstOrNull { it.code == regionCode }
    LaunchedEffect(retry) {
        catalogError = false
        try { catalog = CatalogMemory.load(context) }
        catch (e: CancellationException) { throw e }
        catch (_: Exception) { catalogError = true }
    }
    val deleting = uiState.customLocations.firstOrNull { it.id == pendingDelete }
    if (deleting != null) AlertDialog(
        onDismissRequest = { pendingDelete = null }, title = { Text(stringResource(R.string.delete_location_title)) },
        text = { Text(stringResource(R.string.delete_location_body, deleting.name)) },
        confirmButton = { TextButton(onClick = { onDeleteCustomLocation(deleting.id); pendingDelete = null }) { Text(stringResource(R.string.delete)) } },
        dismissButton = { TextButton(onClick = { pendingDelete = null }) { Text(stringResource(R.string.cancel)) } }
    )
    if (cityOpen) {
        val places = catalog
        var matches by remember { mutableStateOf<List<KoreaPlace>>(emptyList()) }
        var searching by remember { mutableStateOf(true) }
        var limit by remember(query, regionCode) { mutableIntStateOf(60) }
        val listState = androidx.compose.foundation.lazy.rememberLazyListState()
        LaunchedEffect(places, query, regionCode) {
            searching = true
            matches = emptyList()
            delay(180)
            matches = withContext(Dispatchers.Default) {
                KoreaLocationCatalog.search(places.orEmpty(), query, regionCode)
            }
            listState.scrollToItem(0)
            searching = false
        }
        ModalBottomSheet(
            onDismissRequest = { cityOpen = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.background
        ) {
            Column(Modifier.fillMaxWidth().fillMaxHeight(.90f).imePadding().padding(horizontal = 20.dp)) {
                Text("Find your place", style = MaterialTheme.typography.headlineMedium)
                Text(region?.label ?: "All 17 regions of South Korea", style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(query, { query = it.take(100) }, Modifier.fillMaxWidth(),
                    placeholder = { Text("Search English or 한국어") },
                    leadingIcon = { Icon(Icons.Outlined.Search, null) },
                    trailingIcon = { if (query.isNotEmpty()) IconButton(onClick = { query = "" }) { Icon(Icons.Outlined.Close, "Clear search") } },
                    singleLine = true, shape = MaterialTheme.shapes.medium,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search))
                Text(if (searching) "Searching offline catalog…" else "${matches.size} matches · name, region and coordinates distinguish places",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 12.dp))
                if (searching) LinearProgressIndicator(Modifier.fillMaxWidth())
                LazyColumn(Modifier.weight(1f), state = listState, contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (!searching && matches.isEmpty()) item {
                        BreatheCard {
                            Text("No matching place", style = MaterialTheme.typography.titleMedium)
                            Text("Try another spelling, choose All regions, or enter exact coordinates.", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    items(matches.take(limit), key = { it.id }) { place ->
                        LocationRow(place.savedLocation(), uiState.selectedLocation.id == "geonames_${place.id}",
                            title = place.title, extra = place.kind, enabled = !uiState.isSavingLocation,
                            onSelect = { focus.clearFocus(); cityOpen = false; onSelectLocation(place.savedLocation()) })
                    }
                    if (matches.size > limit) item {
                        TextButton(onClick = { limit += 60 }, modifier = Modifier.fillMaxWidth()) { Text("Show more places (${matches.size - limit} remaining)") }
                    }
                }
            }
        }
    }
    ResponsiveContentContainer(modifier) { _ ->
        LazyColumn(contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)) {
            item { ScreenIntro("Your surroundings", "A place for every day.", "Explore Korea, or save the exact spot that matters to you.") }
            item {
                Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = MaterialTheme.shapes.large) {
                    Column(Modifier.fillMaxWidth().padding(24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("CURRENT LOCATION", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        Text(uiState.selectedLocation.name, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        Text(uiState.selectedLocation.region, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        Text(uiState.selectedLocation.coordinateLabel, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                }
            }
            item {
                BreatheCard {
                    Text("Choose a Korean location", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(6.dp))
                    Text("${catalog?.size?.let { java.text.NumberFormat.getIntegerInstance(java.util.Locale.US).format(it) } ?: "69,437"} searchable places · 17 regions",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(18.dp))
                    Box {
                        OutlinedButton(onClick = { provinceOpen = true }, modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.small,
                            contentPadding = PaddingValues(16.dp)) {
                            Column(Modifier.weight(1f), horizontalAlignment = Alignment.Start) {
                                Text("PROVINCE / METROPOLITAN CITY", style = MaterialTheme.typography.labelMedium)
                                Text(region?.label ?: "All regions · 전국", style = MaterialTheme.typography.bodyLarge)
                            }
                            Icon(Icons.Outlined.ArrowDropDown, "Open province dropdown")
                        }
                        DropdownMenu(expanded = provinceOpen, onDismissRequest = { provinceOpen = false }, modifier = Modifier.heightIn(max = 360.dp)) {
                            DropdownMenuItem(text = { Text("All regions · 전국") }, onClick = { regionCode = null; provinceOpen = false })
                            KoreaLocationCatalog.regions.forEach { r ->
                                DropdownMenuItem(text = { Text(r.label) }, onClick = { regionCode = r.code; provinceOpen = false })
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    FilledTonalButton(onClick = { cityOpen = true }, enabled = catalog != null && !uiState.isSavingLocation,
                        modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.small, contentPadding = PaddingValues(16.dp)) {
                        Icon(Icons.Outlined.Search, null)
                        Text("Search city, town or neighborhood", modifier = Modifier.weight(1f).padding(horizontal = 8.dp))
                        Icon(Icons.Outlined.ArrowDropDown, null)
                    }
                    if (catalog == null && !catalogError) { Spacer(Modifier.height(12.dp)); LinearProgressIndicator(Modifier.fillMaxWidth()); Text("Preparing offline search…", style = MaterialTheme.typography.bodySmall) }
                    if (catalogError) TextButton(onClick = { retry++ }) { Text("Catalog could not load · Retry") }
                    Spacer(Modifier.height(12.dp))
                    Text("English + Korean names. Place lookup works offline; environmental updates require internet. GeoNames coordinates represent a place, not your exact position.",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            if (uiState.customLocations.isNotEmpty()) {
                item { SectionHeader("Saved places", subtitle = "Your exact coordinates, kept on this device") }
                items(uiState.customLocations, key = { it.id }) { location ->
                    LocationRow(location, uiState.selectedLocation.id == location.id, enabled = !uiState.isSavingLocation,
                        onSelect = { onSelectLocation(location) }, onDelete = { pendingDelete = location.id })
                }
            }
            item {
                BreatheCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("An exact spot?", style = MaterialTheme.typography.titleLarge)
                            Text("Campus, home or your favorite trail", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        TextButton(onClick = { manualOpen = !manualOpen }) { Text(if (manualOpen) "Close" else "Add place") }
                    }
                    if (manualOpen) {
                        Spacer(Modifier.height(16.dp))
                        Text("Decimal WGS84 coordinates. Latitude −90…90; longitude −180…180.", style = MaterialTheme.typography.bodySmall)
                        Spacer(Modifier.height(12.dp))
                        OutlinedTextField(name, { name = it.take(60); error = null }, Modifier.fillMaxWidth(), label = { Text("Place name") }, singleLine = true)
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(lat, { lat = it; error = null }, Modifier.fillMaxWidth(), label = { Text("Latitude") }, placeholder = { Text("35.5736") }, singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Next))
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(lon, { lon = it; error = null }, Modifier.fillMaxWidth(), label = { Text("Longitude") }, placeholder = { Text("129.1897") }, singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Done))
                        error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                        Spacer(Modifier.height(12.dp))
                        Button(onClick = { error = onAddCustomLocation(name, lat, lon); if (error == null) focus.clearFocus() },
                            enabled = !uiState.isSavingLocation, modifier = Modifier.fillMaxWidth()) {
                            Text(if (uiState.isSavingLocation) "Saving…" else "Save and use this place")
                        }
                    }
                }
            }
            item { SectionHeader("Beyond Korea", subtitle = "International reference locations") }
            items(PresetLocations.defaults.filter { it.region != "South Korea" }, key = { it.id }) { place ->
                LocationRow(place, uiState.selectedLocation.id == place.id, enabled = !uiState.isSavingLocation, onSelect = { onSelectLocation(place) })
            }
            item {
                Text("Place names & coordinates © GeoNames · CC BY 4.0 · geonames.org\nCommunity-sourced catalog; spellings, duplicate names and coverage may vary. Not an official municipal register.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun LocationRow(
    location: SavedLocation, selected: Boolean, enabled: Boolean, onSelect: () -> Unit,
    title: String = location.name, extra: String? = null, onDelete: (() -> Unit)? = null
) {
    Surface(shape = MaterialTheme.shapes.medium,
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary.copy(alpha = .3f) else MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth().clickable(enabled = enabled, onClick = onSelect)) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.background) {
                Icon(if (selected) Icons.Outlined.CheckCircle else Icons.Outlined.LocationOn, null,
                    tint = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(10.dp).size(20.dp))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(location.region, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(listOfNotNull(extra, location.coordinateLabel).joinToString(" · "), style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (onDelete != null) IconButton(onClick = onDelete, enabled = enabled) { Icon(Icons.Outlined.DeleteOutline, "Delete ${location.name}") }
        }
    }
}
