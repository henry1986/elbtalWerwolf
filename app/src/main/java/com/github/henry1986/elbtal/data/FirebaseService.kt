package com.github.henry1986.elbtal.data

import android.util.Log
import com.github.henry1986.elbtal.model.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

class FirebaseService {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private var lobbyListener: ListenerRegistration? = null
    private var playersListener: ListenerRegistration? = null

    init {
        // Sicherstellen, dass der Spielleiter anonym angemeldet ist
        if (auth.currentUser == null) {
            auth.signInAnonymously()
                .addOnSuccessListener {
                    Log.d("FirebaseService", "Erfolgreich anonym angemeldet: ${it.user?.uid}")
                }
                .addOnFailureListener {
                    Log.e("FirebaseService", "Anonyme Anmeldung fehlgeschlagen", it)
                }
        }
    }

    /**
     * Erstellt eine neue Lobby in Firestore mit einer 4-stelligen ID.
     */
    fun createLobby(onSuccess: (String) -> Unit, onFailure: (Exception) -> Unit) {
        val lobbyId = (1000..9999).random().toString()
        val lobbyData = hashMapOf(
            "id" to lobbyId,
            "phase" to GamePhase.SETUP.name,
            "nightCount" to 0,
            "createdAt" to com.google.firebase.Timestamp.now()
        )

        db.collection("lobbies").document(lobbyId)
            .set(lobbyData)
            .addOnSuccessListener {
                Log.d("FirebaseService", "Lobby $lobbyId erfolgreich erstellt.")
                onSuccess(lobbyId)
            }
            .addOnFailureListener { e ->
                Log.e("FirebaseService", "Fehler beim Erstellen der Lobby", e)
                onFailure(e)
            }
    }

    /**
     * Beobachtet die Spieler, die über die Web-App der Lobby beitreten.
     */
    fun observePlayers(lobbyId: String, onPlayersChanged: (List<Participant>) -> Unit) {
        playersListener?.remove()
        playersListener = db.collection("lobbies").document(lobbyId).collection("players")
            .orderBy("joinedAt", com.google.firebase.firestore.Query.Direction.ASCENDING)
            .addSnapshotListener { snapshots, e ->
                if (e != null) {
                    Log.w("FirebaseService", "Listen failed.", e)
                    return@addSnapshotListener
                }

                if (snapshots != null) {
                    val participants = snapshots.documents.mapNotNull { doc ->
                        val id = doc.id
                        val name = doc.getString("name") ?: return@mapNotNull null
                        Participant(id, name)
                    }
                    onPlayersChanged(participants)
                }
            }
    }

    /**
     * Aktualisiert den Spielstatus in der Lobby (Phase, Nachtnummer).
     */
    fun updateLobbyState(lobbyId: String, phase: GamePhase, nightCount: Int) {
        db.collection("lobbies").document(lobbyId)
            .update(
                mapOf(
                    "phase" to phase.name,
                    "nightCount" to nightCount
                )
            )
            .addOnFailureListener { e ->
                Log.e("FirebaseService", "Fehler beim Aktualisieren des Lobby-Status", e)
            }
    }

    /**
     * Teilt allen Spielern in der Lobby ihre Rollen und ihren Zustand mit.
     */
    fun syncGamePlayers(lobbyId: String, players: List<PlayerInGame>) {
        val batch = db.batch()
        val playersCol = db.collection("lobbies").document(lobbyId).collection("players")

        players.forEach { player ->
            val playerDoc = playersCol.document(player.participantId)
            batch.update(playerDoc, mapOf(
                "roleId" to player.role.id,
                "roleName" to player.role.id, // Alternativ lesbarer Name
                "status" to player.status.name
            ))
        }

        batch.commit()
            .addOnSuccessListener {
                Log.d("FirebaseService", "Rollen erfolgreich mit Firestore synchronisiert.")
            }
            .addOnFailureListener { e ->
                Log.e("FirebaseService", "Fehler beim Batch-Schreiben der Rollen", e)
            }
    }

    /**
     * Aktualisiert den Zustand eines einzelnen Spielers.
     */
    fun updatePlayerStatus(lobbyId: String, playerId: String, status: PlayerStatus) {
        db.collection("lobbies").document(lobbyId).collection("players").document(playerId)
            .update("status", status.name)
            .addOnFailureListener { e ->
                Log.e("FirebaseService", "Fehler beim Aktualisieren des Spielerstatus", e)
            }
    }

    /**
     * Fügt einen Spieler manuell zur Firebase-Lobby hinzu (z.B. vom Moderator).
     */
    fun addPlayerToLobby(lobbyId: String, participant: Participant) {
        val playerData = hashMapOf(
            "name" to participant.name,
            "joinedAt" to com.google.firebase.Timestamp.now()
        )
        db.collection("lobbies").document(lobbyId).collection("players").document(participant.id)
            .set(playerData)
            .addOnFailureListener { e ->
                Log.e("FirebaseService", "Fehler beim manuellen Hinzufügen des Spielers", e)
            }
    }

    /**
     * Entfernt einen Spieler aus der Firebase-Lobby.
     */
    fun removePlayerFromLobby(lobbyId: String, playerId: String) {
        db.collection("lobbies").document(lobbyId).collection("players").document(playerId).delete()
            .addOnFailureListener { e ->
                Log.e("FirebaseService", "Fehler beim Löschen des Spielers", e)
            }
    }

    /**
     * Bereinigt Listener und löscht optional die Lobby.
     */
    fun closeLobby(lobbyId: String) {
        playersListener?.remove()
        lobbyListener?.remove()
        
        // Optional: Die Lobby aus Firestore löschen, damit die Datenbank sauber bleibt
        db.collection("lobbies").document(lobbyId).delete()
            .addOnSuccessListener { Log.d("FirebaseService", "Lobby $lobbyId gelöscht.") }
    }
}
