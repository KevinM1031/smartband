package com.example.smartband

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.smartband.screens.*
import com.example.smartband.ui.theme.SmartBandTheme
import dagger.hilt.android.AndroidEntryPoint
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            SmartBandTheme {
                val navController = rememberNavController()
                val viewModel: MainViewModel = hiltViewModel()
                val connectionState by viewModel.connectionState.collectAsState()
                val context = LocalContext.current

                // 1. Determine required permissions based on Android version
                val blePermissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    arrayOf(
                        Manifest.permission.BLUETOOTH_SCAN,
                        Manifest.permission.BLUETOOTH_CONNECT
                    )
                } else {
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION
                    )
                }

                // 2. Setup the Permission Launcher
                val permissionLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.RequestMultiplePermissions()
                ) { permissions ->
                    val allGranted = permissions.values.all { it }
                    if (allGranted) {
                        Log.d("MainActivity", "Permissions granted, starting scan.")
                        viewModel.startAutoConnect()
                    } else {
                        Log.e("MainActivity", "Permissions denied by user.")
                    }
                }

                // 3. Trigger permission check on Startup
                LaunchedEffect(Unit) {
                    if (viewModel.isDebugMode) {
                        // Bypass for UI Testing
                        return@LaunchedEffect
                    }

                    val hasPermissions = blePermissions.all {
                        ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
                    }

                    if (hasPermissions) {
                        viewModel.startAutoConnect()
                    } else {
                        permissionLauncher.launch(blePermissions)
                    }
                }

                // 4. Handle Navigation when Connected
                LaunchedEffect(connectionState) {
                    if (connectionState == 2) { // Connected
                        navController.navigate("status") {
                            popUpTo("loading") { inclusive = true }
                        }
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color.Black
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = "loading"
                    ) {
                        composable("loading") {
                            ConnectingScreen()
                        }

                        composable("status") {
                            StatusScreen(
                                viewModel = viewModel,
                                onBack = { navController.navigate("menu") }
                            )
                        }

                        composable("menu") {
                            MenuScreen(
                                onNavigateToStatus = { navController.navigate("status") },
                                onNavigateToBattery = { navController.navigate("battery") },
                                onNavigateToImpedance = { navController.navigate("impedance") },
                                onNavigateToSettings = { navController.navigate("settings") }
                            )
                        }

                        composable("battery") {
                            BatteryScreen(onBack = { navController.popBackStack() })
                        }

                        composable("impedance") {
                            ImpedanceScreen(onBack = { navController.popBackStack() })
                        }

                        composable("settings") {
                            SettingsScreen(onBack = { navController.popBackStack() })
                        }
                    }
                }
            }
        }
    }
}