package com.github.henry1986.elbtal.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SyncAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.henry1986.elbtal.R
import com.github.henry1986.elbtal.model.Team
import com.github.henry1986.elbtal.viewmodel.GameViewModel
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class InteractionMode {
    SWAP, ROLE_CARD
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SeatingScreen(
    viewModel: GameViewModel,
    onMenuClick: () -> Unit,
    onStartGame: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    val assignmentMap by viewModel.assignmentMap.collectAsState()
    var selectedIndex by remember { mutableIntStateOf(-1) }
    var showRoles by remember { mutableStateOf(false) }
    var interactionMode by remember { mutableStateOf(InteractionMode.SWAP) }
    var participantForCardId by remember { mutableStateOf<String?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Sitzordnung") },
                    navigationIcon = {
                        IconButton(onClick = onMenuClick) {
                            Icon(Icons.Default.Menu, contentDescription = "Menü")
                        }
                    }
                )
            },
            floatingActionButton = {
                // Nur Start-Button anzeigen, wenn kein Spiel läuft aber Rollen vergeben sind
                if (state.activeGame == null && state.selectedRoles.isNotEmpty()) {
                    ExtendedFloatingActionButton(
                        onClick = onStartGame,
                        icon = { Icon(Icons.Default.PlayArrow, null) },
                        text = { Text("Spiel starten") }
                    )
                }
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .padding(paddingValues)
                    .fillMaxSize()
            ) {
                BoxWithConstraints(
                    modifier = Modifier
                        .weight(0.7f)
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val participants = state.participants
                    if (participants.isEmpty()) {
                        Text("Keine Teilnehmer vorhanden.")
                    } else {
                        val radius = (minOf(maxWidth, maxHeight).value * 0.4f).dp
                        
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Surface(
                                modifier = Modifier.size(60.dp),
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("Dorf", style = MaterialTheme.typography.labelMedium)
                                }
                            }

                            participants.forEachIndexed { index, participant ->
                                val angle = (2 * PI * index / participants.size) - PI / 2
                                
                                // Rolle finden (entweder aus laufendem Spiel oder Vorab-Zuweisung)
                                val assignedRole = if (state.activeGame != null) {
                                    state.activeGame!!.players.find { it.participantId == participant.id }?.role
                                } else {
                                    val selectedRoleId = assignmentMap[participant.id]
                                    state.selectedRoles.find { it.id == selectedRoleId }?.role
                                }
                                
                                val backgroundColor = if (showRoles && assignedRole != null) {
                                    Color(assignedRole.team.colorHex).copy(alpha = 0.3f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                }

                                val borderColor = if (selectedIndex == index) {
                                    MaterialTheme.colorScheme.primary
                                } else if (showRoles && assignedRole != null) {
                                    Color(assignedRole.team.colorHex)
                                } else {
                                    Color.Transparent
                                }

                                Box(
                                    modifier = Modifier
                                        .offset(
                                            x = (radius.value * cos(angle)).dp,
                                            y = (radius.value * sin(angle)).dp
                                        )
                                        .size(90.dp)
                                        .clip(CircleShape)
                                        .background(backgroundColor)
                                        .border(
                                            width = if (selectedIndex == index || (showRoles && assignedRole != null)) 3.dp else 1.dp,
                                            color = borderColor,
                                            shape = CircleShape
                                        )
                                        .clickable {
                                            if (interactionMode == InteractionMode.ROLE_CARD) {
                                                participantForCardId = participant.id
                                            } else {
                                                if (selectedIndex == -1) {
                                                    selectedIndex = index
                                                } else if (selectedIndex == index) {
                                                    selectedIndex = -1
                                                } else {
                                                    viewModel.swapPlayers(selectedIndex, index)
                                                    selectedIndex = -1
                                                }
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.padding(8.dp),
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = participant.name,
                                            style = MaterialTheme.typography.bodyLarge.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp
                                            ),
                                            textAlign = TextAlign.Center,
                                            maxLines = 1
                                        )
                                        if (showRoles && assignedRole != null) {
                                            Text(
                                                text = stringResource(assignedRole.nameResId),
                                                style = MaterialTheme.typography.labelSmall,
                                                textAlign = TextAlign.Center,
                                                fontSize = 10.sp,
                                                maxLines = 1
                                            )
                                        }
                                        if (selectedIndex == index && interactionMode == InteractionMode.SWAP) {
                                            Icon(
                                                Icons.Default.SyncAlt,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp),
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Card(
                    modifier = Modifier
                        .weight(0.3f)
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp).fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Rollen anzeigen", style = MaterialTheme.typography.titleMedium)
                            Switch(
                                checked = showRoles,
                                onCheckedChange = { showRoles = it }
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Interaktion:", style = MaterialTheme.typography.titleMedium)
                            SingleChoiceSegmentedButtonRow {
                                SegmentedButton(
                                    selected = interactionMode == InteractionMode.SWAP,
                                    onClick = { 
                                        interactionMode = InteractionMode.SWAP 
                                        selectedIndex = -1
                                    },
                                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                                ) {
                                    Text("Tauschen")
                                }
                                SegmentedButton(
                                    selected = interactionMode == InteractionMode.ROLE_CARD,
                                    onClick = { 
                                        interactionMode = InteractionMode.ROLE_CARD 
                                        selectedIndex = -1
                                    },
                                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                                ) {
                                    Text("Karte")
                                }
                            }
                        }
                        
                        Text(
                            text = if (interactionMode == InteractionMode.SWAP) 
                                "Tippe zwei Spieler an, um ihre Plätze zu tauschen."
                                else "Tippe einen Spieler an, um ihm seine Rollenkarte zu zeigen.",
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Overlay für Rollenkarte
        if (participantForCardId != null) {
            val participant = state.participants.find { it.id == participantForCardId }
            val assignedRole = if (state.activeGame != null) {
                state.activeGame!!.players.find { it.participantId == participantForCardId }?.role
            } else {
                val selectedRoleId = assignmentMap[participantForCardId]
                state.selectedRoles.find { it.id == selectedRoleId }?.role
            }

            Surface(
                modifier = Modifier.fillMaxSize().clickable { participantForCardId = null },
                color = MaterialTheme.colorScheme.background.copy(alpha = 0.98f)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = participant?.name ?: "",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    if (assignedRole != null) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = Color(assignedRole.team.colorHex).copy(alpha = 0.2f)
                            )
                        ) {
                            Column(modifier = Modifier.padding(24.dp).verticalScroll(rememberScrollState())) {
                                Text(
                                    text = stringResource(assignedRole.nameResId),
                                    style = MaterialTheme.typography.headlineLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = "Erläuterung:",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = stringResource(assignedRole.descriptionResId),
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                Spacer(modifier = Modifier.height(24.dp))
                                Text(
                                    text = "Tipps:",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = assignedRole.tipsResId?.let { stringResource(it) } 
                                        ?: stringResource(if (assignedRole.team == Team.DORF) R.string.role_tip_general else R.string.role_tip_evil),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                                )
                            }
                        }
                    } else {
                        Text("Keine Rolle zugewiesen", style = MaterialTheme.typography.headlineSmall)
                    }
                    
                    Spacer(modifier = Modifier.height(32.dp))
                    Text(
                        "Zum Schließen erneut tippen",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
