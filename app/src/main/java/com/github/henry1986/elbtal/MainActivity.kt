package com.github.henry1986.elbtal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.github.henry1986.elbtal.ui.screens.AssignmentScreen
import com.github.henry1986.elbtal.ui.screens.NightScreen
import com.github.henry1986.elbtal.ui.screens.ParticipantScreen
import com.github.henry1986.elbtal.ui.screens.RoleSelectionScreen
import com.github.henry1986.elbtal.ui.theme.ElbtalWerwolfTheme
import com.github.henry1986.elbtal.viewmodel.GameViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ElbtalWerwolfTheme {
                val gameViewModel: GameViewModel = viewModel()
                val navController = rememberNavController()
                
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    NavHost(navController = navController, startDestination = "participants") {
                        composable("participants") {
                            ParticipantScreen(
                                viewModel = gameViewModel,
                                onNavigateToRoles = { navController.navigate("roles") }
                            )
                        }
                        composable("roles") {
                            RoleSelectionScreen(
                                viewModel = gameViewModel,
                                onBack = { navController.popBackStack() },
                                onNavigateToAssignment = { 
                                    gameViewModel.assignRolesRandomly()
                                    navController.navigate("assignment") 
                                }
                            )
                        }
                        composable("assignment") {
                            AssignmentScreen(
                                viewModel = gameViewModel,
                                onBack = { navController.popBackStack() },
                                onStartGame = { navController.navigate("night") }
                            )
                        }
                        composable("night") {
                            NightScreen(
                                viewModel = gameViewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}
