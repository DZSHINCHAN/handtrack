package com.handvision.app.nav

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.handvision.app.TrackingViewModel
import com.handvision.app.ui.screens.AboutScreen
import com.handvision.app.ui.screens.AnalysisScreen
import com.handvision.app.ui.screens.GestureScreen
import com.handvision.app.ui.screens.HomeScreen
import com.handvision.app.ui.screens.LiveScreen
import com.handvision.app.ui.screens.SettingsScreen

/** The six screens of the app. The first five appear in the bottom bar. */
enum class Dest(val route: String, val label: String, val icon: ImageVector?) {
    HOME("home", "Home", Icons.Filled.Home),
    LIVE("live", "Live", Icons.Filled.Videocam),
    GESTURES("gestures", "Gestures", Icons.Filled.TouchApp),
    ANALYSIS("analysis", "Analysis", Icons.Filled.Analytics),
    SETTINGS("settings", "Settings", Icons.Filled.Settings),
    ABOUT("about", "About", null)
}

private fun NavHostController.go(dest: Dest) {
    navigate(dest.route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
fun HandVisionApp(vm: TrackingViewModel) {
    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val current = backStack?.destination?.route

    Scaffold(
        containerColor = androidx.compose.material3.MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar(containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface) {
                Dest.values().filter { it.icon != null }.forEach { d ->
                    NavigationBarItem(
                        selected = current == d.route,
                        onClick = { nav.go(d) },
                        icon = { Icon(d.icon!!, contentDescription = d.label) },
                        label = { Text(d.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = androidx.compose.ui.graphics.Color.Black,
                            indicatorColor = androidx.compose.material3.MaterialTheme.colorScheme.primary
                        )
                    )
                }
            }
        }
    ) { inner ->
        Box(Modifier.padding(inner).statusBarsPadding()) {
            NavHost(nav, startDestination = Dest.HOME.route) {
                composable(Dest.HOME.route) {
                    HomeScreen(
                        onStart = { nav.go(Dest.LIVE) },
                        onOpenGestures = { nav.go(Dest.GESTURES) },
                        onOpenAnalysis = { nav.go(Dest.ANALYSIS) },
                        onOpenAbout = { nav.navigate(Dest.ABOUT.route) }
                    )
                }
                composable(Dest.LIVE.route) { LiveScreen(vm, onOpenSettings = { nav.go(Dest.SETTINGS) }) }
                composable(Dest.GESTURES.route) { GestureScreen(vm) }
                composable(Dest.ANALYSIS.route) { AnalysisScreen(vm) }
                composable(Dest.SETTINGS.route) { SettingsScreen(vm, onOpenAbout = { nav.navigate(Dest.ABOUT.route) }) }
                composable(Dest.ABOUT.route) { AboutScreen(onBack = { nav.popBackStack() }) }
            }
        }
    }
}
