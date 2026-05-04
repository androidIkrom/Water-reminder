package com.example.workmanager

import android.Manifest
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.core.content.edit
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.workmanager.ui.screens.ChartScreen
import com.example.workmanager.ui.screens.SetReminderScreen
import com.example.workmanager.ui.screens.SettingsScreen
import com.example.workmanager.ui.screens.WaterTrackerScreen
import com.example.workmanager.ui.theme.WorkManagerTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WorkManagerTheme {
                MainApp()
            }
        }
    }
}

sealed class Screen(val route: String, val label: String) {
    object Tracker : Screen("tracker", "Tracker")
    object Chart : Screen("chart", "Chart")
    object Reminder : Screen("reminder", "Reminder")
    object Settings : Screen("settings", "Settings")
}

@Composable
fun MainApp() {
    val context = LocalContext.current
    val sharedPref = remember { context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE) }
    var isFirstRun by remember { mutableStateOf(!sharedPref.getBoolean("settings_saved", false)) }

    val navController = rememberNavController()

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (!isGranted) {
            Toast.makeText(
                context,
                "Permissionsiz bo`lmaydi, bildirishnomalar kelmaydi",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    if (isFirstRun) {
        SettingsScreen(
            onBackClick = {
            },
            onSaveClick = {
                sharedPref.edit { putBoolean("settings_saved", true) }
                isFirstRun = false
            },
            isFirstRun = true
        )
    } else {
        MainScreenContent(navController)
    }
}

@Composable
fun MainScreenContent(navController: androidx.navigation.NavHostController) {
    val items = listOf(
        Screen.Tracker,
        Screen.Chart,
        Screen.Reminder
    )

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = Color(0xFF0B1D24),
                contentColor = Color(0xFF1CB1C6)
            ) {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination

                items.forEach { screen ->
                    NavigationBarItem(
                        icon = {
                            Image(
                                painter = painterResource(
                                    id = when (screen) {
                                        Screen.Tracker -> R.drawable.ic_home
                                        Screen.Chart -> R.drawable.ic_chart
                                        Screen.Reminder -> R.drawable.ic_reminder
                                        else -> R.drawable.ic_launcher_foreground
                                    }
                                ),
                                contentDescription = screen.label,
                                modifier = Modifier.size(24.dp)
                            )
                        },
                        label = { Text(screen.label) },
                        selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xFF1CB1C6),
                            unselectedIconColor = Color.Gray,
                            selectedTextColor = Color(0xFF1CB1C6),
                            unselectedTextColor = Color.Gray,
                            indicatorColor = Color(0xFF1A3038)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Tracker.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Tracker.route) {
                WaterTrackerScreen(onSettingsClick = {
                    navController.navigate(Screen.Settings.route)
                })
            }
            composable(Screen.Chart.route) {
                ChartScreen()
            }
            composable(Screen.Reminder.route) {
                SetReminderScreen()
            }
            composable(Screen.Settings.route) {
                SettingsScreen(
                    onBackClick = { navController.popBackStack() },
                    onSaveClick = { navController.popBackStack() },
                    isFirstRun = false
                )
            }
        }
    }
}
//b