package com.antrianlive.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.antrianlive.app.ui.screens.AssistantScreen
import com.antrianlive.app.ui.screens.ContributeRoute
import com.antrianlive.app.ui.screens.MapScreen
import com.antrianlive.app.ui.screens.PlaceDetailScreen
import com.antrianlive.app.ui.screens.PlaceListScreen
import com.antrianlive.app.ui.screens.ProfileScreen
import com.antrianlive.app.ui.viewmodel.AppViewModelProvider
import com.antrianlive.app.ui.viewmodel.AssistantViewModel
import com.antrianlive.app.ui.viewmodel.ContributeViewModel
import com.antrianlive.app.ui.viewmodel.PlacesViewModel

enum class Tab(val route: String, val label: String, val icon: ImageVector) {
    MAP("map", "Peta", Icons.Filled.Map),
    PLACES("places", "Tempat", Icons.AutoMirrored.Filled.List),
    CONTRIBUTE("contribute", "Kontribusi", Icons.Filled.Sensors),
    ASSISTANT("assistant", "Asisten", Icons.Filled.AutoAwesome),
    PROFILE("profile", "Profil", Icons.Filled.Person),
}

private const val DETAIL_ROUTE = "detail/{id}"

@Composable
fun AntrianLiveRoot() {
    val nav = rememberNavController()
    val placesVm: PlacesViewModel = viewModel(factory = AppViewModelProvider.Factory)
    val contributeVm: ContributeViewModel = viewModel(factory = AppViewModelProvider.Factory)
    val assistantVm: AssistantViewModel = viewModel(factory = AppViewModelProvider.Factory)

    val places by placesVm.places.collectAsStateWithLifecycle()
    val allPlaces by placesVm.allPlaces.collectAsStateWithLifecycle()
    val currentHour by placesVm.currentHour.collectAsStateWithLifecycle()
    val query by placesVm.query.collectAsStateWithLifecycle()
    val category by placesVm.selectedCategory.collectAsStateWithLifecycle()

    val backStack by nav.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route

    Scaffold(
        bottomBar = {
            NavigationBar {
                Tab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = currentRoute == tab.route,
                        onClick = {
                            nav.navigate(tab.route) {
                                popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label) },
                    )
                }
            }
        },
    ) { inner ->
        NavHost(nav, startDestination = Tab.MAP.route, modifier = Modifier.padding(inner)) {
            composable(Tab.MAP.route) {
                MapScreen(
                    places = places,
                    currentHour = currentHour,
                    selectedCategory = category,
                    onCategorySelected = placesVm::setCategory,
                    onPlaceClick = { nav.navigate("detail/$it") },
                )
            }
            composable(Tab.PLACES.route) {
                PlaceListScreen(
                    places = places,
                    currentHour = currentHour,
                    query = query,
                    onQueryChange = placesVm::setQuery,
                    selectedCategory = category,
                    onCategorySelected = placesVm::setCategory,
                    onPlaceClick = { nav.navigate("detail/$it") },
                )
            }
            composable(DETAIL_ROUTE, arguments = listOf(navArgument("id") { type = NavType.StringType })) { entry ->
                val id = entry.arguments?.getString("id")
                val place = allPlaces.firstOrNull { it.id == id }
                PlaceDetailScreen(
                    place = place,
                    currentHour = currentHour,
                    bestTime = place?.let { placesVm.bestTime(it, currentHour) },
                    forecastInfo = placesVm.forecastInfo,
                    onBack = { nav.popBackStack() },
                    onContribute = {
                        // Tempat langsung terpilih di layar Kontribusi (alur demo Peta -> Detail -> Kontribusi).
                        contributeVm.selectManual(place)
                        nav.navigate(Tab.CONTRIBUTE.route) {
                            popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                        }
                    },
                )
            }
            composable(Tab.CONTRIBUTE.route) { ContributeRoute(contributeVm, allPlaces) }
            composable(Tab.ASSISTANT.route) { AssistantScreen(assistantVm) }
            composable(Tab.PROFILE.route) {
                val cs by contributeVm.state.collectAsStateWithLifecycle()
                ProfileScreen(
                    contributions = cs.submittedCount,
                    trainingRows = cs.totalRecorded,
                    classifier = cs.modelInfo,
                    forecaster = placesVm.forecastInfo,
                    geminiEnabled = assistantVm.geminiEnabled,
                )
            }
        }
    }
}
