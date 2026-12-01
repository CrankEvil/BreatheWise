package com.breathewise.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.outlined.ArrowDropDown
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import android.content.Intent
import android.content.ActivityNotFoundException
import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.breathewise.app.R
import com.breathewise.app.repository.EnvironmentSummaryFormatter
import com.breathewise.app.ui.screens.FieldGuideScreen
import com.breathewise.app.ui.screens.SettingsScreen
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import com.breathewise.app.ui.icons.DirectionsWalk
import com.breathewise.app.ui.icons.Air
import com.breathewise.app.ui.icons.Dashboard
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocationOn
import com.breathewise.app.ui.icons.WbSunny
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.breathewise.app.ui.screens.AboutScreen
import com.breathewise.app.ui.screens.AdvisorScreen
import com.breathewise.app.ui.screens.AirQualityScreen
import com.breathewise.app.ui.screens.HomeScreen
import com.breathewise.app.ui.screens.LocationsScreen
import com.breathewise.app.ui.screens.WeatherScreen
import com.breathewise.app.viewmodel.MainViewModel

sealed class BreatheRoute(val route: String, val label: String) {
    data object Home : BreatheRoute("home", "Today")
    data object AirQuality : BreatheRoute("air_quality", "Air Quality")
    data object Weather : BreatheRoute("weather", "Weather")
    data object Advisor : BreatheRoute("advisor", "Advisor")
    data object Locations : BreatheRoute("locations", "Locations")
    data object Guide : BreatheRoute("guide", "Field Guide")
    data object Settings : BreatheRoute("settings", "Settings")
    data object About : BreatheRoute("about", "About & Data")
}

private data class BottomNavItem(
    val route: BreatheRoute,
    val icon: ImageVector
)

private val bottomNavItems = listOf(
    BottomNavItem(BreatheRoute.Home, Icons.Outlined.Dashboard),
    BottomNavItem(BreatheRoute.AirQuality, Icons.Outlined.Air),
    BottomNavItem(BreatheRoute.Weather, Icons.Outlined.WbSunny),
    BottomNavItem(BreatheRoute.Advisor, Icons.AutoMirrored.Outlined.DirectionsWalk)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BreatheWiseApp(
    viewModel: MainViewModel
) {
    val navController = rememberNavController()
    val context = LocalContext.current
    var menuExpanded by rememberSaveable { mutableStateOf(false) }
    val snackbarHost = remember { SnackbarHostState() }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val currentRoute = currentDestination?.route

    LaunchedEffect(uiState.storageError) {
        uiState.storageError?.let {
            snackbarHost.showSnackbar(it)
            viewModel.dismissStorageError()
        }
    }

    fun openSecondary(target: BreatheRoute) {
        navController.navigate(target.route) { launchSingleTop = true }
        menuExpanded = false
    }

    val isTopLevelRoute = bottomNavItems.any { it.route.route == currentRoute }

    fun navigateTopLevel(target: BreatheRoute) {
        navController.navigate(target.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHost) },
        topBar = {
            TopAppBar(
                title = {
                    val titleText = when (currentRoute) {
                        BreatheRoute.Locations.route -> "Locations"
                        BreatheRoute.About.route -> "About & Data Sources"
                        BreatheRoute.Guide.route -> stringResource(R.string.field_guide)
                        BreatheRoute.Settings.route -> stringResource(R.string.settings)
                        else -> "BreatheWise"
                    }
                    if (isTopLevelRoute) {
                        Column(Modifier.clickable { openSecondary(BreatheRoute.Locations) }) {
                            Text("BREATHEWISE", style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(uiState.selectedLocation.name, style = MaterialTheme.typography.titleLarge,
                                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false))
                                Icon(Icons.Outlined.ArrowDropDown, "Choose a location")
                            }
                        }
                    } else Text(titleText, style = MaterialTheme.typography.titleLarge)
                },
                navigationIcon = {
                    if (!isTopLevelRoute) {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                contentDescription = "Back"
                            )
                        }
                    }
                },
                actions = {
                    if (currentRoute != BreatheRoute.Locations.route) {
                        IconButton(onClick = { navController.navigate(BreatheRoute.Locations.route) }) {
                            Icon(
                                imageVector = Icons.Outlined.LocationOn,
                                contentDescription = "Locations"
                            )
                        }
                    }
                    Box {
                        IconButton(onClick = { menuExpanded = true }) {
                            Icon(Icons.Outlined.MoreVert, stringResource(R.string.more_options))
                        }
                        DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                            DropdownMenuItem(text = { Text(stringResource(R.string.field_guide)) }, onClick = { openSecondary(BreatheRoute.Guide) })
                            DropdownMenuItem(text = { Text(stringResource(R.string.settings)) }, onClick = { openSecondary(BreatheRoute.Settings) })
                            DropdownMenuItem(text = { Text("About & Data Sources") }, onClick = { openSecondary(BreatheRoute.About) })
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.share_summary)) },
                                enabled = uiState.snapshot != null,
                                onClick = {
                                    menuExpanded = false
                                    uiState.snapshot?.let { snapshot ->
                                        val intent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_SUBJECT, "BreatheWise · ${snapshot.location.name}")
                                            putExtra(Intent.EXTRA_TEXT, EnvironmentSummaryFormatter.format(snapshot, uiState.isShowingCachedData))
                                        }
                                        try {
                                            context.startActivity(Intent.createChooser(intent, context.getString(R.string.share_chooser)))
                                        } catch (_: ActivityNotFoundException) {
                                            Toast.makeText(context, "No compatible sharing app is installed.", Toast.LENGTH_LONG).show()
                                        }
                                    }
                                }
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        bottomBar = {
            if (isTopLevelRoute) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp
                ) {
                    bottomNavItems.forEach { item ->
                        val selected = currentDestination?.hierarchy?.any {
                            it.route == item.route.route
                        } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navigateTopLevel(item.route) },
                            icon = {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.route.label
                                )
                            },
                            label = { Text(item.route.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = BreatheRoute.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(BreatheRoute.Home.route) {
                HomeScreen(
                    uiState = uiState,
                    onRefresh = viewModel::refresh,
                    onOpenLocations = { navController.navigate(BreatheRoute.Locations.route) },
                    onOpenAirQuality = { navigateTopLevel(BreatheRoute.AirQuality) },
                    onOpenWeather = { navigateTopLevel(BreatheRoute.Weather) },
                    onOpenAdvisor = { navigateTopLevel(BreatheRoute.Advisor) }
                )
            }
            composable(BreatheRoute.AirQuality.route) {
                AirQualityScreen(
                    uiState = uiState,
                    onRefresh = viewModel::refresh,
                    onOpenLocations = { navController.navigate(BreatheRoute.Locations.route) }
                )
            }
            composable(BreatheRoute.Weather.route) {
                WeatherScreen(
                    uiState = uiState,
                    onRefresh = viewModel::refresh,
                    onOpenLocations = { navController.navigate(BreatheRoute.Locations.route) }
                )
            }
            composable(BreatheRoute.Advisor.route) {
                AdvisorScreen(
                    uiState = uiState,
                    onRefresh = viewModel::refresh,
                    onOpenLocations = { navController.navigate(BreatheRoute.Locations.route) }
                )
            }
            composable(BreatheRoute.Locations.route) {
                LocationsScreen(
                    uiState = uiState,
                    onSelectLocation = { location ->
                        viewModel.selectLocation(location) {
                            if (navController.currentDestination?.route == BreatheRoute.Locations.route) navController.popBackStack()
                        }
                    },
                    onAddCustomLocation = { name, lat, lon ->
                        viewModel.addCustomLocation(name, lat, lon) {
                            if (navController.currentDestination?.route == BreatheRoute.Locations.route) navController.popBackStack()
                        }
                    },
                    onDeleteCustomLocation = viewModel::deleteCustomLocation
                )
            }
            composable(BreatheRoute.Guide.route) { FieldGuideScreen() }
            composable(BreatheRoute.Settings.route) {
                SettingsScreen(uiState.settings, viewModel::saveSettings)
            }
            composable(BreatheRoute.About.route) {
                AboutScreen()
            }
        }
    }
}
