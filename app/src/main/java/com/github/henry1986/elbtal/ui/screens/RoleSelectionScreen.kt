package com.github.henry1986.elbtal.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.github.henry1986.elbtal.data.RoleRepository
import com.github.henry1986.elbtal.model.Role
import com.github.henry1986.elbtal.model.Team
import com.github.henry1986.elbtal.viewmodel.GameViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoleSelectionScreen(
    viewModel: GameViewModel,
    onBack: () -> Unit,
    onNavigateToSeating: () -> Unit,
    onMenuClick: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    
    var selectedCategory by remember { mutableStateOf<String?>("Dorfbewohner") }
    var showActiveOnly by remember { mutableStateOf<Boolean?>(true) }
    var roleToShowDesc by remember { mutableStateOf<Role?>(null) }
    var showSaveDialog by remember { mutableStateOf(false) }
    var setName by remember { mutableStateOf("") }
    var showSetsDialog by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    val categories = listOf("Dorfbewohner", "Werwölfe", "Vampire", "Andere")

    fun getCategoryColor(category: String?): Color {
        return when (category) {
            "Dorfbewohner" -> Color(Team.DORF.colorHex)
            "Werwölfe" -> Color(Team.WERWOELF.colorHex)
            "Vampire" -> Color(Team.VAMPIRE.colorHex)
            "Andere" -> Color(Team.SONSTIGE.colorHex)
            else -> Color.Gray
        }
    }

    fun getTeamCategory(team: Team): String {
        return when (team) {
            Team.DORF -> "Dorfbewohner"
            Team.WERWOELF -> "Werwölfe"
            Team.VAMPIRE -> "Vampire"
            Team.SONSTIGE -> "Andere"
        }
    }

    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text("Spielset speichern") },
            text = {
                OutlinedTextField(
                    value = setName,
                    onValueChange = { setName = it },
                    label = { Text("Name des Sets") },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.saveCurrentAsSet(setName)
                    setName = ""
                    showSaveDialog = false
                }) { Text("Speichern") }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) { Text("Abbrechen") }
            }
        )
    }

    if (showSetsDialog) {
        AlertDialog(
            onDismissRequest = { showSetsDialog = false },
            title = { Text("Gespeicherte Sets") },
            text = {
                LazyColumn(modifier = Modifier.heightIn(max = 400.dp)) {
                    items(state.savedSets) { set ->
                        ListItem(
                            headlineContent = { Text(set.name) },
                            supportingContent = { Text("${set.roleIds.size} Rollen") },
                            trailingContent = {
                                Row {
                                    IconButton(onClick = { 
                                        viewModel.loadSet(set)
                                        showSetsDialog = false 
                                    }) {
                                        Icon(Icons.Default.Add, "Laden")
                                    }
                                    IconButton(onClick = { viewModel.deleteSet(set.id) }) {
                                        Icon(Icons.Default.Delete, "Löschen")
                                    }
                                }
                            }
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSetsDialog = false }) { Text("Schließen") }
            }
        )
    }

    if (roleToShowDesc != null) {
        AlertDialog(
            onDismissRequest = { roleToShowDesc = null },
            title = { Text(stringResource(roleToShowDesc!!.nameResId)) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text(stringResource(roleToShowDesc!!.descriptionResId))
                }
            },
            confirmButton = {
                TextButton(onClick = { roleToShowDesc = null }) { Text("Schließen") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Rollen auswählen") },
                navigationIcon = {
                    IconButton(onClick = onMenuClick) {
                        Icon(Icons.Default.Menu, contentDescription = "Menü")
                    }
                },
                actions = {
                    IconButton(onClick = { showSetsDialog = true }) {
                        Icon(Icons.AutoMirrored.Filled.List, contentDescription = "Sets laden")
                    }
                    IconButton(onClick = { showSaveDialog = true }) {
                        Icon(Icons.Default.Save, contentDescription = "Set speichern")
                    }
                    IconButton(onClick = onNavigateToSeating) {
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Sitzordnung")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Suchfunktion
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Rolle suchen...") },
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                singleLine = true,
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "Löschen")
                        }
                    }
                }
            )

            // Team Auswahl
            Text("Team wählen:", style = MaterialTheme.typography.titleMedium)
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { category ->
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = { 
                            selectedCategory = category
                            showActiveOnly = if (category == "Dorfbewohner") true else null
                        },
                        label = { Text(category) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = getCategoryColor(category).copy(alpha = 0.4f)
                        )
                    )
                }
            }

            if (selectedCategory == "Dorfbewohner") {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Kategorie:", style = MaterialTheme.typography.titleSmall)
                    FilterChip(
                        selected = showActiveOnly == true,
                        onClick = { showActiveOnly = true },
                        label = { Text("Aktiv") }
                    )
                    FilterChip(
                        selected = showActiveOnly == false,
                        onClick = { showActiveOnly = false },
                        label = { Text("Passiv") }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            val context = LocalContext.current
            val filteredRoles = RoleRepository.allRoles.filter { role ->
                val roleName = context.getString(role.nameResId)
                val matchesSearch = roleName.contains(searchQuery, ignoreCase = true)
                
                val matchesCategory = when (selectedCategory) {
                    "Dorfbewohner" -> role.team == Team.DORF
                    "Werwölfe" -> role.team == Team.WERWOELF
                    "Vampire" -> role.team == Team.VAMPIRE
                    "Andere" -> role.team == Team.SONSTIGE
                    else -> true
                }
                val matchesSub = if (selectedCategory == "Dorfbewohner" && showActiveOnly != null) {
                    role.isActive == showActiveOnly
                } else true
                
                matchesSearch && matchesCategory && matchesSub
            }

            Text("Verfügbare Rollen:", style = MaterialTheme.typography.titleMedium)
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(filteredRoles) { role ->
                    ListItem(
                        headlineContent = { Text(stringResource(role.nameResId)) },
                        trailingContent = {
                            Row {
                                IconButton(onClick = { roleToShowDesc = role }) {
                                    Icon(Icons.Default.Info, contentDescription = "Info")
                                }
                                IconButton(onClick = { viewModel.addRoleToGame(role, true) }) {
                                    Icon(Icons.Default.Add, contentDescription = "Zu vergeben")
                                }
                                IconButton(onClick = { viewModel.addRoleToGame(role, false) }) {
                                    Text("(Ex)")
                                }
                            }
                        }
                    )
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            // Ausgewählte Rollen
            val rolesToAssign = state.selectedRoles.filter { it.isForAssignment }
            val extraRoles = state.selectedRoles.filter { !it.isForAssignment }

            Text("Zu vergeben (${rolesToAssign.size}/${state.participants.size}):", style = MaterialTheme.typography.titleMedium)
            LazyColumn(modifier = Modifier.height(120.dp)) {
                items(rolesToAssign) { sRole ->
                    val cat = getTeamCategory(sRole.role.team)
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                        colors = CardDefaults.cardColors(containerColor = getCategoryColor(cat).copy(alpha = 0.2f))
                    ) {
                        ListItem(
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                            headlineContent = { Text(stringResource(sRole.role.nameResId)) },
                            trailingContent = {
                                IconButton(onClick = { viewModel.removeRoleFromGame(sRole.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Entfernen")
                                }
                            }
                        )
                    }
                }
            }

            Text("Extra Rollen (${extraRoles.size}):", style = MaterialTheme.typography.titleMedium)
            LazyColumn(modifier = Modifier.height(80.dp)) {
                items(extraRoles) { sRole ->
                    val cat = getTeamCategory(sRole.role.team)
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                        colors = CardDefaults.cardColors(containerColor = getCategoryColor(cat).copy(alpha = 0.2f))
                    ) {
                        ListItem(
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                            headlineContent = { Text(stringResource(sRole.role.nameResId)) },
                            trailingContent = {
                                IconButton(onClick = { viewModel.removeRoleFromGame(sRole.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Entfernen")
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
