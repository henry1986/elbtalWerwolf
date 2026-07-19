package com.github.henry1986.elbtal.data

import android.util.Log
import com.github.henry1986.elbtal.model.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

class FirebaseService {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private var lobbyListener: ListenerRegistration? = null
    private var playersListener: ListenerRegistration? = null

    fun getCurrentUser(): FirebaseUser? = auth.currentUser

    fun addAuthStateListener(listener: FirebaseAuth.AuthStateListener) {
        auth.addAuthStateListener(listener)
    }

    fun removeAuthStateListener(listener: FirebaseAuth.AuthStateListener) {
        auth.removeAuthStateListener(listener)
    }

    fun signInWithGoogle(idToken: String, onSuccess: (FirebaseUser) -> Unit, onFailure: (Exception) -> Unit) {
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        auth.signInWithCredential(credential)
            .addOnSuccessListener { result ->
                result.user?.let { onSuccess(it) }
            }
            .addOnFailureListener { e ->
                onFailure(e)
            }
    }

    fun signInWithEmail(email: String, password: String, onSuccess: (FirebaseUser) -> Unit, onFailure: (Exception) -> Unit) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener { result ->
                result.user?.let { onSuccess(it) }
            }
            .addOnFailureListener { e ->
                onFailure(e)
            }
    }

    fun registerWithEmail(email: String, password: String, onSuccess: (FirebaseUser) -> Unit, onFailure: (Exception) -> Unit) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener { result ->
                result.user?.let { onSuccess(it) }
            }
            .addOnFailureListener { e ->
                onFailure(e)
            }
    }

    fun signOut() {
        auth.signOut()
    }

    /**
     * Erstellt eine neue Lobby in Firestore mit einer 4-stelligen ID.
     */
    fun createLobby(visibility: String, onSuccess: (String) -> Unit, onFailure: (Exception) -> Unit) {
        val lobbyId = (1000..9999).random().toString()
        val lobbyData = hashMapOf(
            "id" to lobbyId,
            "phase" to GamePhase.SETUP.name,
            "nightCount" to 0,
            "locked" to false,
            "visibility" to visibility,
            "ownerUid" to auth.currentUser?.uid,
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
     * Aktualisiert den Sperr-Status der Lobby (neue Beitritte erlaubt/verhindert).
     */
    fun updateLobbyLockStatus(lobbyId: String, locked: Boolean) {
        db.collection("lobbies").document(lobbyId)
            .update("locked", locked)
            .addOnFailureListener { e ->
                Log.e("FirebaseService", "Fehler beim Aktualisieren des Sperr-Status", e)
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
     * Bereinigt Listener und löscht die Lobby samt aller Spieler aus Firestore.
     */
    fun closeLobby(lobbyId: String) {
        playersListener?.remove()
        lobbyListener?.remove()
        
        db.collection("lobbies").document(lobbyId).collection("players")
            .get()
            .addOnSuccessListener { snapshots ->
                val batch = db.batch()
                snapshots.documents.forEach { doc ->
                    batch.delete(doc.reference)
                }
                batch.delete(db.collection("lobbies").document(lobbyId))
                batch.commit()
                    .addOnSuccessListener { Log.d("FirebaseService", "Lobby $lobbyId und alle Spieler erfolgreich gelöscht.") }
                    .addOnFailureListener { Log.e("FirebaseService", "Fehler beim Batch-Löschen der Lobby", it) }
            }
            .addOnFailureListener {
                // Fallback: Versuche zumindest das Hauptdokument zu löschen
                db.collection("lobbies").document(lobbyId).delete()
            }
    }

    /**
     * Aktualisiert die Sichtbarkeit einer Lobby.
     */
    fun updateLobbyVisibility(lobbyId: String, visibility: String) {
        db.collection("lobbies").document(lobbyId)
            .update("visibility", visibility)
            .addOnFailureListener { e ->
                Log.e("FirebaseService", "Fehler beim Aktualisieren der Lobby-Sichtbarkeit", e)
            }
    }

    /**
     * Beobachtet alle aktiven Lobbies in Firestore für die Admin-Ansicht.
     */
    fun observeAllLobbies(onLobbiesChanged: (List<Map<String, Any>>) -> Unit): ListenerRegistration {
        return db.collection("lobbies")
            .orderBy("createdAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .addSnapshotListener { snapshots, e ->
                if (e != null) {
                    Log.w("FirebaseService", "Fehler beim Beobachten aller Lobbies", e)
                    return@addSnapshotListener
                }

                if (snapshots != null) {
                    val lobbies = snapshots.documents.mapNotNull { doc ->
                        val data = doc.data ?: return@mapNotNull null
                        data.toMutableMap().apply { put("id", doc.id) }
                    }
                    onLobbiesChanged(lobbies)
                }
            }
    }

    /**
     * Löscht alle Lobbies in Firestore mitsamt allen Spielern (Admin-Cleanup).
     */
    fun deleteAllLobbies() {
        db.collection("lobbies")
            .get()
            .addOnSuccessListener { snapshots ->
                snapshots.documents.forEach { doc ->
                    closeLobby(doc.id)
                }
            }
            .addOnFailureListener { e ->
                Log.e("FirebaseService", "Fehler beim Laden aller Lobbies zum Löschen", e)
            }
    }
}
