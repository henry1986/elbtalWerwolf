package com.github.henry1986.elbtal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.github.henry1986.elbtal.ui.screens.LobbiesAdminScreen
import com.github.henry1986.elbtal.ui.screens.LoginScreen
import com.github.henry1986.elbtal.ui.screens.NightScreen
import com.github.henry1986.elbtal.ui.screens.ParticipantScreen
import com.github.henry1986.elbtal.ui.screens.RoleSelectionScreen
import com.github.henry1986.elbtal.ui.screens.SeatingScreen
import com.github.henry1986.elbtal.ui.theme.ElbtalWerwolfTheme
import com.github.henry1986.elbtal.viewmodel.GameViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ElbtalWerwolfTheme {
                val gameViewModel: GameViewModel = viewModel()
                val currentUser by gameViewModel.currentUser.collectAsState()

                if (currentUser == null) {
                    LoginScreen(viewModel = gameViewModel)
                } else {
                    val navController = rememberNavController()
                    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
                    val scope = rememberCoroutineScope()
                    
                    ModalNavigationDrawer(
                        drawerState = drawerState,
                        drawerContent = {
                            ModalDrawerSheet {
                                Spacer(Modifier.height(12.dp))
                                NavigationDrawerItem(
                                    icon = { Icon(Icons.Default.Group, null) },
                                    label = { Text("Teilnehmer") },
                                    selected = false,
                                    onClick = {
                                        navController.navigate("participants")
                                        scope.launch { drawerState.close() }
                                    }
                                )
                                NavigationDrawerItem(
                                    icon = { Icon(Icons.Default.Groups, null) },
                                    label = { Text("Sitzordnung") },
                                    selected = false,
                                    onClick = {
                                        navController.navigate("seating")
                                        scope.launch { drawerState.close() }
                                    }
                                )
                                NavigationDrawerItem(
                                    icon = { Icon(Icons.Default.Settings, null) },
                                    label = { Text("Rollenwahl") },
                                    selected = false,
                                    onClick = {
                                        navController.navigate("roles")
                                        scope.launch { drawerState.close() }
                                    }
                                )
                                NavigationDrawerItem(
                                    icon = { Icon(Icons.Default.NightsStay, null) },
                                    label = { Text("Nachtphase") },
                                    selected = false,
                                    onClick = {
                                        navController.navigate("night")
                                        scope.launch { drawerState.close() }
                                    }
                                )
                                NavigationDrawerItem(
                                    icon = { Icon(Icons.Default.List, null) },
                                    label = { Text("Räume verwalten") },
                                    selected = false,
                                    onClick = {
                                        navController.navigate("lobbies_admin")
                                        scope.launch { drawerState.close() }
                                    }
                                )
                                Spacer(modifier = Modifier.weight(1f))
                                NavigationDrawerItem(
                                    icon = { Icon(Icons.Default.ExitToApp, null) },
                                    label = { Text("Abmelden (Logout)") },
                                    selected = false,
                                    onClick = {
                                        gameViewModel.signOut()
                                        scope.launch { drawerState.close() }
                                    },
                                    modifier = Modifier.padding(bottom = 12.dp)
                                )
                            }
                        }
                    ) {
                        Surface(
                            modifier = Modifier.fillMaxSize(),
                            color = MaterialTheme.colorScheme.background
                        ) {
                            NavHost(navController = navController, startDestination = "participants") {
                                composable("participants") {
                                    ParticipantScreen(
                                        viewModel = gameViewModel,
                                        onNavigateToRoles = { navController.navigate("roles") },
                                        onMenuClick = { scope.launch { drawerState.open() } }
                                    )
                                }
                                composable("seating") {
                                    SeatingScreen(
                                        viewModel = gameViewModel,
                                        onMenuClick = { scope.launch { drawerState.open() } },
                                        onStartGame = { 
                                            gameViewModel.startGame()
                                            navController.navigate("night") 
                                        }
                                    )
                                }
                                composable("roles") {
                                    RoleSelectionScreen(
                                        viewModel = gameViewModel,
                                        onBack = { navController.popBackStack() },
                                        onNavigateToSeating = { 
                                            navController.navigate("seating") 
                                        },
                                        onMenuClick = { scope.launch { drawerState.open() } }
                                    )
                                }
                                composable("night") {
                                    NightScreen(
                                        viewModel = gameViewModel,
                                        onBack = { navController.popBackStack() }
                                    )
                                }
                                composable("lobbies_admin") {
                                    LobbiesAdminScreen(
                                        viewModel = gameViewModel,
                                        onMenuClick = { scope.launch { drawerState.open() } }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
