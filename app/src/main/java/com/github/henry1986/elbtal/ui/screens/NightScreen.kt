package com.github.henry1986.elbtal.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.github.henry1986.elbtal.model.*
import com.github.henry1986.elbtal.data.RoleRepository
import com.github.henry1986.elbtal.viewmodel.GameViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NightScreen(viewModel: GameViewModel, onBack: () -> Unit) {
    val state by viewModel.state.collectAsState()
    val activeGame = state.activeGame

    if (activeGame == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Kein aktives Spiel vorhanden.")
        }
        return
    }

    val nightSteps = remember(activeGame, state.selectedRoles) {
        val playerRoles = activeGame.players.map { it.role }
        val extraRoles = state.selectedRoles.filter { !it.isForAssignment }.map { it.role }
        val allActiveRoles = (playerRoles + extraRoles).filter { it.isActive }

        val rawSteps = allActiveRoles
            .filter { !it.id.contains("BLOB") }
            .distinctBy { 
                when (it.team) {
                    Team.WERWOELF -> "WERWOELF_GROUP"
                    Team.VAMPIRE -> "VAMPIRE_GROUP"
                    else -> it.id
                }
            }
            .sortedBy { it.callOrder ?: 999 }

        rawSteps.map { role ->
            when (role.team) {
                Team.WERWOELF -> {
                    val baseWerwolf = RoleRepository.getRoleById("WERWOLF")
                    role.copy(actions = baseWerwolf?.actions ?: role.actions)
                }
                Team.VAMPIRE -> {
                    val baseVampir = RoleRepository.getRoleById("VAMPIR")
                    role.copy(actions = baseVampir?.actions ?: role.actions)
                }
                else -> role
            }
        }
    }

    // Map to keep track of which role cards are expanded
    val expandedRoles = remember { mutableStateMapOf<String, Boolean>() }
    
    // Get living players for target selection
    val livingPlayers = remember(activeGame.players) {
        activeGame.players.filter { it.status == PlayerStatus.LEBENDIG }
    }

    // Filter event log for the current night
    val currentNightEvents = remember(activeGame.eventLog, activeGame.nightCount) {
        activeGame.eventLog.filter { 
            it.nightNumber == activeGame.nightCount && it.phase == GamePhase.NIGHT 
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nacht-Aufrufe (Nacht ${activeGame.nightCount})") },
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
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Spacer(Modifier.height(8.dp))
                Text(
                    "Führe die Aktionen für die anwesenden Rollen aus:",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
            }
            
            items(nightSteps) { role ->
                val label = when (role.team) {
                    Team.WERWOELF -> "Werwölfe (alle aufwachen)"
                    Team.VAMPIRE -> "Vampire (alle aufwachen)"
                    else -> stringResource(role.nameResId)
                }

                val teamColor = when (role.team) {
                    Team.DORF -> Color(0xFFFFD54F) // Muted yellow
                    Team.WERWOELF -> Color(0xFFE57373) // Muted red
                    Team.VAMPIRE -> Color(0xFFF06292) // Muted pink/magenta
                    Team.SONSTIGE -> Color(0xFFB39DDB) // Muted purple
                }

                val isExpanded = expandedRoles[role.id] ?: false

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { expandedRoles[role.id] = !isExpanded }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(teamColor)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                if (!isExpanded && role.team != Team.WERWOELF && role.team != Team.VAMPIRE) {
                                    Text(
                                        text = stringResource(role.descriptionResId),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                            }
                            IconButton(onClick = { expandedRoles[role.id] = !isExpanded }) {
                                Icon(
                                    imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    contentDescription = if (isExpanded) "Details einklappen" else "Details ausklappen"
                                )
                            }
                        }

                        if (isExpanded) {
                            Spacer(Modifier.height(8.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f))
                            Spacer(Modifier.height(8.dp))
                            
                            if (role.team != Team.WERWOELF && role.team != Team.VAMPIRE) {
                                Text(
                                    text = stringResource(role.descriptionResId),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(bottom = 12.dp)
                                )
                            }

                            if (role.actions.isEmpty()) {
                                Text(
                                    text = "Keine direkten Aktionen zu protokollieren (Info-Rolle).",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Light,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                role.actions.forEach { action ->
                                    ActionInputRow(
                                        action = action,
                                        livingPlayers = livingPlayers,
                                        participants = state.participants,
                                        onExecute = { targetId ->
                                            viewModel.addEvent(action.type, targetId)
                                        }
                                    )
                                    Spacer(Modifier.height(8.dp))
                                }
                            }
                        }
                    }
                }
            }

            // History / Log Section at the bottom
            item {
                Spacer(Modifier.height(16.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.History, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Aktionen dieser Nacht",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            if (currentNightEvents.isNotEmpty()) {
                                Button(
                                    onClick = { viewModel.undoLastEvent() },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.errorContainer,
                                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                                    ),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Undo,
                                        contentDescription = "Rückgängig",
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text("Rückgängig", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }

                        Spacer(Modifier.height(12.dp))

                        if (currentNightEvents.isEmpty()) {
                            Text(
                                text = "Noch keine Aktionen protokolliert.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f)
                            )
                        } else {
                            currentNightEvents.forEach { event ->
                                val targetName = state.participants.find { it.id == event.targetParticipantId }?.name ?: "Unbekannt"
                                val text = when (event.type) {
                                    EventType.ATTACK_WERWOLF -> "Werwolf attackiert $targetName"
                                    EventType.ATTACK_VAMPIR -> "Vampir attackiert $targetName"
                                    EventType.HEAL_HEXE -> "Hexe heilt $targetName"
                                    EventType.POISON_HEXE -> "Hexe vergiftet $targetName"
                                    EventType.PROTECT_LEIBWAECHTER -> "Leibwächter beschützt $targetName"
                                    EventType.CHECK_SEHERIN -> "Seherin überprüft $targetName"
                                    EventType.INFECT_VIRUS -> "Virus infiziert $targetName"
                                    EventType.GIVE_AMULETT_SCHUTZ -> "Amulett des Schutzes an $targetName gegeben"
                                    EventType.GIVE_AMULETT_SCHMUTZ -> "Amulett des Schmutzes an $targetName gegeben"
                                    else -> "${event.type} auf $targetName"
                                }
                                Text(
                                    text = "• $text",
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
            
            item {
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = { viewModel.stopGame(); onBack() },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Spiel beenden")
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun ActionInputRow(
    action: ActionDefinition,
    livingPlayers: List<PlayerInGame>,
    participants: List<Participant>,
    onExecute: (String) -> Unit
) {
    var selectedTargetId by remember { mutableStateOf<String?>(null) }
    var dropdownExpanded by remember { mutableStateOf(false) }

    val actionLabel = when (action.type) {
        EventType.ATTACK_WERWOLF -> "Töten"
        EventType.ATTACK_VAMPIR -> "Töten"
        EventType.HEAL_HEXE -> "Heilen"
        EventType.POISON_HEXE -> "Vergiften"
        EventType.PROTECT_LEIBWAECHTER -> "Beschützen"
        EventType.CHECK_SEHERIN -> "Scannen"
        EventType.INFECT_VIRUS -> "Infizieren"
        EventType.GIVE_AMULETT_SCHUTZ -> "Geben"
        EventType.GIVE_AMULETT_SCHMUTZ -> "Geben"
        else -> "Ausführen"
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(Modifier.height(4.dp))
            
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                        RoundedCornerShape(8.dp)
                    )
                    .clickable { dropdownExpanded = true }
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val displayName = selectedTargetId?.let { id ->
                        participants.find { it.id == id }?.name
                    } ?: "Ziel wählen..."
                    
                    Text(
                        text = displayName,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = null
                    )
                }

                DropdownMenu(
                    expanded = dropdownExpanded,
                    onDismissRequest = { dropdownExpanded = false },
                    modifier = Modifier.fillMaxWidth(0.6f)
                ) {
                    livingPlayers.forEach { player ->
                        val name = participants.find { it.id == player.participantId }?.name ?: "Unbekannt"
                        DropdownMenuItem(
                            text = { Text(name) },
                            onClick = {
                                selectedTargetId = player.participantId
                                dropdownExpanded = false
                            }
                        )
                    }
                }
            }
        }

        Spacer(Modifier.width(16.dp))

        Button(
            onClick = {
                selectedTargetId?.let { targetId ->
                    onExecute(targetId)
                    selectedTargetId = null
                }
            },
            enabled = selectedTargetId != null,
            modifier = Modifier.align(Alignment.Bottom),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary
            ),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("Go", style = MaterialTheme.typography.labelLarge)
        }
    }
}
