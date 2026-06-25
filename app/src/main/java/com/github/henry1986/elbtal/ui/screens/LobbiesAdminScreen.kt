package com.github.henry1986.elbtal.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.henry1986.elbtal.viewmodel.GameViewModel
import com.google.firebase.firestore.ListenerRegistration
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LobbiesAdminScreen(
    viewModel: GameViewModel,
    onMenuClick: () -> Unit
) {
    var lobbies by remember { mutableStateOf<List<Map<String, Any>>>(emptyList()) }

    DisposableEffect(Unit) {
        val listener: ListenerRegistration = viewModel.observeAllLobbies { list ->
            lobbies = list
        }
        onDispose {
            listener.remove()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Aktive Räume verwalten") },
                navigationIcon = {
                    IconButton(onClick = onMenuClick) {
                        Icon(Icons.Default.Menu, contentDescription = "Menü")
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Existierende Online-Lobbies (${lobbies.size})",
                    style = MaterialTheme.typography.titleMedium
                )
                if (lobbies.isNotEmpty()) {
                    Button(
                        onClick = { viewModel.deleteAllLobbies() },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("Alle löschen")
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))

            if (lobbies.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Keine aktiven Räume in der Datenbank.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(lobbies, key = { it["id"] as String }) { lobby ->
                        val code = lobby["id"] as String
                        val phase = lobby["phase"] as? String ?: "SETUP"
                        val locked = lobby["locked"] as? Boolean ?: false
                        val visibility = lobby["visibility"] as? String ?: "PUBLIC"
                        val timestamp = lobby["createdAt"] as? com.google.firebase.Timestamp
                        
                        val dateFormatted = if (timestamp != null) {
                            val sdf = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
                            sdf.format(Date(timestamp.seconds * 1000))
                        } else {
                            "Unbekannt"
                        }

                        Card(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(16.dp)
                                    .fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = "Raum: $code",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Phase: $phase • ${if (locked) "Gesperrt" else "Offen"}",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Text(
                                        text = "Sichtbarkeit: ${if (visibility == "PUBLIC") "Öffentlich" else "Versteckt"}",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Text(
                                        text = "Erstellt: $dateFormatted",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(
                                    onClick = { viewModel.deleteLobbyById(code) }
                                ) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = "Lobby löschen",
                                        tint = MaterialTheme.colorScheme.error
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
