package com.github.henry1986.elbtal.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.github.henry1986.elbtal.model.Team
import com.github.henry1986.elbtal.viewmodel.GameViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssignmentScreen(
    viewModel: GameViewModel, 
    onBack: () -> Unit,
    onStartGame: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    var selectedRoleId by remember { mutableStateOf<String?>(null) }
    var newPlayerName by remember { mutableStateOf("") }

    fun getCategoryColor(team: Team?): Color {
        return when (team) {
            Team.DORF -> Color(0xFFFFEB3B) // Gelblich
            Team.WERWOELF -> Color(0xFFB71C1C) // Dunkelrot
            Team.VAMPIRE -> Color(0xFFFF1744) // Knalliges Rot
            Team.SONSTIGE -> Color(0xFF9575CD) // Violett
            else -> Color.Gray
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Rollen zuordnen") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Zurück")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.assignRolesRandomly() }) {
                        Icon(Icons.Default.Shuffle, contentDescription = "Zufällig mischen")
                    }
                }
            )
        },
        floatingActionButton = {
            val allAssigned = state.selectedRoles.filter { it.isForAssignment }
                .all { sRole -> state.players.any { it.selectedRoleId == sRole.id } }
            
            if (allAssigned && state.players.isNotEmpty()) {
                ExtendedFloatingActionButton(
                    onClick = onStartGame,
                    icon = { Icon(Icons.Default.PlayArrow, contentDescription = null) },
                    text = { Text("Spiel starten") }
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = newPlayerName,
                    onValueChange = { newPlayerName = it },
                    label = { Text("Neuer Spieler") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                IconButton(onClick = {
                    if (newPlayerName.isNotBlank()) {
                        viewModel.addPlayer(newPlayerName)
                        newPlayerName = ""
                    }
                }) {
                    Icon(Icons.Default.Add, contentDescription = "Spieler hinzufügen")
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                item {
                    Text(
                        "Tippe zwei Rollen an, um die Spieler zu tauschen, oder füge einen Spieler zu einer freien Rolle hinzu.",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }

                items(state.selectedRoles.filter { it.isForAssignment }) { sRole ->
                    val assignedPlayer = state.players.find { it.selectedRoleId == sRole.id }
                    val isSelected = selectedRoleId == sRole.id
                    val teamColor = getCategoryColor(sRole.role.team)

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (selectedRoleId == null) {
                                    selectedRoleId = sRole.id
                                } else if (selectedRoleId == sRole.id) {
                                    selectedRoleId = null
                                } else {
                                    viewModel.swapSelectedRoles(selectedRoleId!!, sRole.id)
                                    selectedRoleId = null
                                }
                            },
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) teamColor.copy(alpha = 0.4f) else teamColor.copy(alpha = 0.15f)
                        ),
                        border = if (isSelected) BorderStroke(2.dp, teamColor) else null
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        stringResource(sRole.role.nameResId),
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        assignedPlayer?.name ?: "Nicht zugewiesen",
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = if (assignedPlayer == null) MaterialTheme.colorScheme.error else Color.Unspecified
                                    )
                                }
                                if (isSelected) {
                                    Icon(Icons.Default.SwapVert, contentDescription = null)
                                }
                            }

                            if (assignedPlayer == null) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    OutlinedTextField(
                                        value = if (isSelected) newPlayerName else "",
                                        onValueChange = { if (isSelected) newPlayerName = it },
                                        label = { Text("Name für diese Rolle") },
                                        modifier = Modifier.weight(1f),
                                        singleLine = true,
                                        enabled = isSelected
                                    )
                                    IconButton(
                                        onClick = {
                                            if (newPlayerName.isNotBlank()) {
                                                viewModel.addPlayer(newPlayerName, sRole.id)
                                                newPlayerName = ""
                                                selectedRoleId = null
                                            }
                                        },
                                        enabled = isSelected && newPlayerName.isNotBlank()
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = "Spieler hinzufügen")
                                    }
                                }
                            }
                        }
                    }
                }
                
                val homelessPlayers = state.players.filter { it.selectedRoleId == null }
                if (homelessPlayers.isNotEmpty()) {
                    item {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))
                        Text("Spieler ohne Rolle:", style = MaterialTheme.typography.titleMedium)
                    }
                    items(homelessPlayers) { player ->
                        ListItem(
                            headlineContent = { Text(player.name) },
                            trailingContent = {
                                Button(
                                    onClick = {
                                        if (selectedRoleId != null) {
                                            viewModel.assignPlayerToRole(player.id, selectedRoleId)
                                            selectedRoleId = null
                                        }
                                    },
                                    enabled = selectedRoleId != null
                                ) {
                                    Text("Zuweisen")
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
