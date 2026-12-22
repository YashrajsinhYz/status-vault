package com.status.saver.app.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CollectionsBookmark
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.status.saver.R
import com.status.saver.feature.collections.CollectionsScreen
import com.status.saver.feature.onboarding.OnboardingScreen
import com.status.saver.feature.recent.RecentScreen
import com.status.saver.feature.saved.SavedScreen
import com.status.saver.feature.settings.SettingsScreen
import com.status.saver.feature.viewer.MediaViewerScreen
import com.status.saver.feature.viewer.ViewerMediaItem

sealed class AppDestination(val route: String, val labelRes: Int? = null, val icon: ImageVector? = null) {
    data object Onboarding : AppDestination("onboarding")
    data object Recent : AppDestination("recent", R.string.nav_recent, Icons.Rounded.History)
    data object Saved : AppDestination("saved", R.string.nav_saved, Icons.Rounded.Bookmark)
    data object Collections : AppDestination("collections", R.string.nav_collections, Icons.Rounded.CollectionsBookmark)
    data object Settings : AppDestination("settings", R.string.nav_settings, Icons.Rounded.Settings)
    data object Viewer : AppDestination("viewer")
}

private val bottomNavDestinations = listOf(
    AppDestination.Recent,
    AppDestination.Saved,
    AppDestination.Collections,
    AppDestination.Settings
)

@Composable
fun StatusVaultNavHost(
    startAtOnboarding: Boolean
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    // In-memory viewer payload avoids serializing large lists into navigation routes
    var viewerItems by remember { mutableStateOf<List<ViewerMediaItem>>(emptyList()) }
    var viewerInitialIndex by remember { mutableIntStateOf(0) }
    var viewerAllowSave by remember { mutableStateOf(true) }

    val showBottomBar = currentRoute in bottomNavDestinations.map { it.route }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp
                ) {
                    bottomNavDestinations.forEach { destination ->
                        val selected = currentRoute == destination.route
                        val label = destination.labelRes?.let { stringResource(it) }.orEmpty()
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(destination.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = destination.icon!!,
                                    contentDescription = label
                                )
                            },
                            label = { Text(label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = if (startAtOnboarding) AppDestination.Onboarding.route else AppDestination.Recent.route,
            modifier = if (currentRoute == AppDestination.Viewer.route) Modifier else Modifier.padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            composable(AppDestination.Onboarding.route) {
                OnboardingScreen(
                    onAccessGranted = {
                        navController.navigate(AppDestination.Recent.route) {
                            popUpTo(AppDestination.Onboarding.route) { inclusive = true }
                        }
                    }
                )
            }
            composable(AppDestination.Recent.route) {
                RecentScreen(
                    onOpenViewer = { index, items ->
                        viewerItems = items.map {
                            ViewerMediaItem(
                                uri = it.sourceUri,
                                fileName = it.fileName,
                                mimeType = it.mimeType,
                                mediaType = it.mediaType,
                                sizeBytes = it.sizeBytes,
                                lastModified = it.lastModified,
                                durationMs = it.durationMs,
                                isSaved = it.isSaved
                            )
                        }
                        viewerInitialIndex = index
                        viewerAllowSave = true
                        navController.navigate(AppDestination.Viewer.route)
                    },
                    onOpenOnboarding = {
                        navController.navigate(AppDestination.Onboarding.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }
            composable(AppDestination.Saved.route) {
                SavedScreen(
                    onOpenViewer = { index, items ->
                        viewerItems = items.map {
                            ViewerMediaItem(
                                uri = it.savedUri,
                                fileName = it.fileName,
                                mimeType = it.mimeType,
                                mediaType = it.mediaType,
                                sizeBytes = it.sizeBytes,
                                lastModified = it.savedAt,
                                isSaved = true
                            )
                        }
                        viewerInitialIndex = index
                        viewerAllowSave = false
                        navController.navigate(AppDestination.Viewer.route)
                    }
                )
            }
            composable(AppDestination.Collections.route) {
                CollectionsScreen()
            }
            composable(AppDestination.Settings.route) {
                SettingsScreen()
            }
            composable(AppDestination.Viewer.route) {
                MediaViewerScreen(
                    items = viewerItems,
                    initialIndex = viewerInitialIndex,
                    allowSaveAction = viewerAllowSave,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
