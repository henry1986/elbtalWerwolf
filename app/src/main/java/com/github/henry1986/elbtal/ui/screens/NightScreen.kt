package com.github.henry1986.elbtal.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.github.henry1986.elbtal.model.PlayerStatus
import com.github.henry1986.elbtal.model.Team
import com.github.henry1986.elbtal.viewmodel.GameViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NightScreen(viewModel: GameViewModel, onBack: () -> Unit) {
    val state by viewModel.state.collectAsState()
    val activeGame = state.activeGame
    var currentStepIndex by remember { mutableIntStateOf(0) }
    var showPlayerList by remember { mutableStateOf(false) }

    if (activeGame == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Kein aktives Spiel vorhanden.")
        }
        return
    }

    val nightSteps = remember(activeGame.players) {
        activeGame.players
            .map { it.role }
            .filter { it.isActive && !it.id.contains("BLOB") }
            .distinctBy { 
                when (it.team) {
                    Team.WERWOELF -> "WERWOELF_GROUP"
                    Team.VAMPIRE -> "VAMPIRE_GROUP"
                    else -> it.id
                }
            }
            .sortedBy { it.callOrder ?: 999 }
            .map { role ->
                when (role.team) {
                    Team.WERWOELF -> "Werwölfe (alle aufwachen)"
                    Team.VAMPIRE -> "Vampire (alle aufwachen)"
                    else -> "Rolle: " + role.id
                }
            }
    }

    if (showPlayerList) {
        AlertDialog(
            onDismissRequest = { showPlayerList = false },
            title = { Text("Spielerstatus") },
            text = {
                LazyColumn(modifier = Modifier.heightIn(max = 400.dp)) {
                    items(activeGame.players) { player ->
                        val participant = state.participants.find { it.id == player.participantId }
                        ListItem(
                            headlineContent = { Text(participant?.name ?: "???") },
                            supportingContent = { Text(stringResource(player.role.nameResId)) },
                            trailingContent = {
                                Button(
                                    onClick = { 
                                        val newStatus = when(player.status) {
                                            PlayerStatus.LEBENDIG -> PlayerStatus.TOT
                                            PlayerStatus.TOT -> PlayerStatus.GEIST
                                            PlayerStatus.GEIST -> PlayerStatus.LEBENDIG
                                        }
                                        viewModel.updatePlayerStatus(player.participantId, newStatus)
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = when(player.status) {
                                            PlayerStatus.TOT -> Color.Red
                                            PlayerStatus.GEIST -> Color.Gray
                                            PlayerStatus.LEBENDIG -> MaterialTheme.colorScheme.primary
                                        }
                                    )
                                ) {
                                    Text(player.status.name)
                                }
                            }
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showPlayerList = false }) { Text("Schließen") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nacht ${activeGame.nightCount}") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Zurück")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.undoLastEvent() }) {
                        Icon(Icons.Default.Undo, contentDescription = "Rückgängig")
                    }
                    IconButton(onClick = { showPlayerList = true }) {
                        Icon(Icons.AutoMirrored.Filled.List, contentDescription = "Spielerliste")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (currentStepIndex < nightSteps.size) {
                Text("Aktueller Aufruf:", style = MaterialTheme.typography.labelLarge)
                Text(
                    nightSteps[currentStepIndex],
                    style = MaterialTheme.typography.headlineLarge,
                    modifier = Modifier.padding(vertical = 32.dp)
                )
                
                Button(
                    onClick = { currentStepIndex++ },
                    modifier = Modifier.fillMaxWidth().height(64.dp)
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Erledigt / Nächster")
                }
                
                Text(
                    "Schritt ${currentStepIndex + 1} von ${nightSteps.size}",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 16.dp)
                )
            } else {
                Text(
                    "Die Nacht ist vorbei!",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color(0xFF4CAF50)
                )
                Spacer(Modifier.height(16.dp))
                Button(onClick = { viewModel.stopGame(); onBack() }) {
                    Text("Spiel beenden & Zum Dorf zurück")
                }
            }
        }
    }
}
