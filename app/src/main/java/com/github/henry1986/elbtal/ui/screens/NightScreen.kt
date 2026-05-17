package com.github.henry1986.elbtal.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.github.henry1986.elbtal.model.Team
import com.github.henry1986.elbtal.viewmodel.GameViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NightScreen(viewModel: GameViewModel, onBack: () -> Unit) {
    val state by viewModel.state.collectAsState()
    val activeGame = state.activeGame

    if (activeGame == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
            Text("Kein aktives Spiel vorhanden.")
        }
        return
    }

    val nightSteps = remember(activeGame, state.selectedRoles) {
        val playerRoles = activeGame.players.map { it.role }
        val extraRoles = state.selectedRoles.filter { !it.isForAssignment }.map { it.role }
        val allActiveRoles = (playerRoles + extraRoles).filter { it.isActive }

        allActiveRoles
            .filter { !it.id.contains("BLOB") }
            .distinctBy { 
                when (it.team) {
                    Team.WERWOELF -> "WERWOELF_GROUP"
                    Team.VAMPIRE -> "VAMPIRE_GROUP"
                    else -> it.id
                }
            }
            .sortedBy { it.callOrder ?: 999 }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nacht-Aufrufe") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Zurück")
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Text(
                    "Reihenfolge der Aufrufe für diese Nacht:",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
            
            items(nightSteps) { role ->
                val label = when (role.team) {
                    Team.WERWOELF -> "Werwölfe (alle aufwachen)"
                    Team.VAMPIRE -> "Vampire (alle aufwachen)"
                    else -> stringResource(role.nameResId)
                }
                
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    ListItem(
                        headlineContent = { Text(label) },
                        supportingContent = { 
                            if (role.team != Team.WERWOELF && role.team != Team.VAMPIRE) {
                                Text(stringResource(role.descriptionResId), maxLines = 1)
                            }
                        }
                    )
                }
            }
            
            item {
                Spacer(Modifier.height(32.dp))
                Button(
                    onClick = { viewModel.stopGame(); onBack() },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Spiel beenden")
                }
            }
        }
    }
}
