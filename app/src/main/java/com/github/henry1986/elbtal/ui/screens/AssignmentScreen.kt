package com.github.henry1986.elbtal.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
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
    onConfirmAssignment: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    val assignmentMap by viewModel.assignmentMap.collectAsState()
    var selectedRoleId by remember { mutableStateOf<String?>(null) }
    var newPlayerName by remember { mutableStateOf("") }

    fun getCategoryColor(team: Team?): Color {
        return team?.let { Color(it.colorHex) } ?: Color.Gray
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
                .all { sRole -> assignmentMap.values.contains(sRole.id) }
            
            if (allAssigned && state.participants.isNotEmpty()) {
                ExtendedFloatingActionButton(
                    onClick = onConfirmAssignment,
                    icon = { Icon(Icons.Default.Check, contentDescription = null) },
                    text = { Text("Sitzordnung prüfen") }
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
            val rolesToAssign = state.selectedRoles.filter { it.isForAssignment }

            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(rolesToAssign) { sRole ->
                    val participantId = assignmentMap.entries.find { it.value == sRole.id }?.key
                    val assignedParticipant = state.participants.find { it.id == participantId }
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
                                    viewModel.swapAssignments(selectedRoleId!!, sRole.id)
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
                                    Text(stringResource(sRole.role.nameResId), style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        assignedParticipant?.name ?: "Nicht zugewiesen",
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = if (assignedParticipant == null) MaterialTheme.colorScheme.error else Color.Unspecified
                                    )
                                }
                                if (isSelected) Icon(Icons.Default.SwapVert, contentDescription = null)
                            }

                            if (assignedParticipant == null) {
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
                                                viewModel.addParticipantAndAssign(newPlayerName, sRole.id)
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
                
                val homelessParticipants = state.participants.filter { p -> !assignmentMap.containsKey(p.id) }
                if (homelessParticipants.isNotEmpty()) {
                    item {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))
                        Text("Teilnehmer ohne Rolle:", style = MaterialTheme.typography.titleMedium)
                    }
                    items(homelessParticipants) { participant ->
                        ListItem(
                            headlineContent = { Text(participant.name) },
                            trailingContent = {
                                Button(
                                    onClick = {
                                        if (selectedRoleId != null) {
                                            viewModel.assignParticipantToSelectedRole(participant.id, selectedRoleId)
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
