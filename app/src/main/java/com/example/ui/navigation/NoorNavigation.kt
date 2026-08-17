package com.example.ui.navigation

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.*
import com.example.ui.theme.NoorGold
import com.example.ui.viewmodel.NoorViewModel

enum class NoorDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("home", "Home", Icons.Filled.Home, Icons.Outlined.Home),
    NAMES("names", "99 Names", Icons.Filled.MenuBook, Icons.Outlined.MenuBook),
    DUAS("duas", "Duas", Icons.Filled.Spa, Icons.Outlined.Spa),
    TASBIH("tasbih", "Tasbih", Icons.Filled.Fingerprint, Icons.Outlined.Fingerprint),
    PRAYER("prayer", "Prayer", Icons.Filled.AccessTime, Icons.Outlined.AccessTime),
    JOURNAL("journal", "Journal", Icons.Filled.EditNote, Icons.Outlined.EditNote),
    SETTINGS("settings", "Settings", Icons.Filled.Settings, Icons.Outlined.Settings)
}

@Composable
fun NoorApp(viewModel: NoorViewModel) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: NoorDestination.HOME.route

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp,
                modifier = Modifier.testTag("noor_bottom_navigation")
            ) {
                val destinations = listOf(
                    NoorDestination.HOME,
                    NoorDestination.NAMES,
                    NoorDestination.DUAS,
                    NoorDestination.TASBIH,
                    NoorDestination.PRAYER,
                    NoorDestination.JOURNAL,
                    NoorDestination.SETTINGS
                )

                destinations.forEach { dest ->
                    val isSelected = currentRoute == dest.route
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = {
                            if (currentRoute != dest.route) {
                                navController.navigate(dest.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = if (isSelected) dest.selectedIcon else dest.unselectedIcon,
                                contentDescription = dest.label,
                                tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        label = {
                            Text(
                                text = dest.label,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                        ),
                        modifier = Modifier.testTag("nav_tab_${dest.route}")
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = NoorDestination.HOME.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(NoorDestination.HOME.route) {
                HomeScreen(
                    viewModel = viewModel,
                    onNavigateToNames = {
                        navController.navigate(NoorDestination.NAMES.route)
                    },
                    onNavigateToDuas = {
                        navController.navigate(NoorDestination.DUAS.route)
                    },
                    onNavigateToTasbih = {
                        navController.navigate(NoorDestination.TASBIH.route)
                    },
                    onNavigateToPrayer = {
                        navController.navigate(NoorDestination.PRAYER.route)
                    },
                    onNavigateToJournal = {
                        navController.navigate(NoorDestination.JOURNAL.route)
                    }
                )
            }

            composable(NoorDestination.NAMES.route) {
                NamesListScreen(
                    viewModel = viewModel,
                    onSelectNameAndGoHome = { nameId ->
                        viewModel.jumpToName(nameId)
                        navController.navigate(NoorDestination.HOME.route)
                    }
                )
            }

            composable(NoorDestination.DUAS.route) {
                DuaLibraryScreen(viewModel = viewModel)
            }

            composable(NoorDestination.TASBIH.route) {
                TasbihScreen(viewModel = viewModel)
            }

            composable(NoorDestination.PRAYER.route) {
                PrayerScreen(viewModel = viewModel)
            }

            composable(NoorDestination.JOURNAL.route) {
                JournalScreen(viewModel = viewModel)
            }

            composable(NoorDestination.SETTINGS.route) {
                SettingsScreen(
                    viewModel = viewModel,
                    onNavigateToHomeName = { nameId ->
                        viewModel.jumpToName(nameId)
                        navController.navigate(NoorDestination.HOME.route)
                    }
                )
            }
        }
    }
}
