package com.github.henry1986.elbtal.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.github.henry1986.elbtal.data.FirebaseService
import com.github.henry1986.elbtal.data.GameSetRepository
import com.github.henry1986.elbtal.data.ParticipantRepository
import com.github.henry1986.elbtal.data.RoleRepository
import com.github.henry1986.elbtal.model.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val participantRepository = ParticipantRepository(application)
    private val gameSetRepository = GameSetRepository(application)
    private val firebaseService = FirebaseService()
    
    private val _state = MutableStateFlow(GameState())
    val state: StateFlow<GameState> = _state.asStateFlow()

    // Temporäre Zuordnung während des Setups (ParticipantID -> SelectedRoleID)
    private val _assignmentMap = MutableStateFlow<Map<String, String>>(emptyMap())
    val assignmentMap: StateFlow<Map<String, String>> = _assignmentMap.asStateFlow()

    private val _currentUser = MutableStateFlow<FirebaseUser?>(firebaseService.getCurrentUser())
    val currentUser: StateFlow<FirebaseUser?> = _currentUser.asStateFlow()

    private val authStateListener = FirebaseAuth.AuthStateListener { auth ->
        _currentUser.value = auth.currentUser
    }

    init {
        firebaseService.addAuthStateListener(authStateListener)
        val savedParticipants = participantRepository.loadParticipants()
        val savedSets = gameSetRepository.loadSets()
        _state.update { it.copy(participants = savedParticipants, savedSets = savedSets) }
    }

    private fun saveParticipants() {
        participantRepository.saveParticipants(_state.value.participants)
    }

    // --- TEILNEHMER & SITZORDNUNG ---

    fun createFirebaseLobby(isPublic: Boolean, onComplete: (String?) -> Unit = {}) {
        val visibility = if (isPublic) "PUBLIC" else "PRIVATE"
        firebaseService.createLobby(
            visibility = visibility,
            onSuccess = { code ->
                _state.update { it.copy(lobbyId = code, lobbyLocked = false) }
                firebaseService.observePlayers(code) { onlineParticipants ->
                    _state.update { it.copy(participants = onlineParticipants) }
                    saveParticipants()
                }
                onComplete(code)
            },
            onFailure = {
                onComplete(null)
            }
        )
    }

    fun toggleLobbyLock() {
        val code = _state.value.lobbyId ?: return
        val nextLockState = !_state.value.lobbyLocked
        _state.update { it.copy(lobbyLocked = nextLockState) }
        firebaseService.updateLobbyLockStatus(code, nextLockState)
    }

    fun toggleActiveLobbyVisibility() {
        val code = _state.value.lobbyId ?: return
        val nextPublicState = !_state.value.lobbyPublic
        _state.update { it.copy(lobbyPublic = nextPublicState) }
        firebaseService.updateLobbyVisibility(code, if (nextPublicState) "PUBLIC" else "PRIVATE")
    }

    fun deleteLobbyById(lobbyId: String) {
        firebaseService.closeLobby(lobbyId)
    }

    fun observeAllLobbies(onLobbiesChanged: (List<Map<String, Any>>) -> Unit) =
        firebaseService.observeAllLobbies(onLobbiesChanged)

    fun addParticipant(name: String) {
        if (name.isBlank()) return
        val newId = UUID.randomUUID().toString()
        val participant = Participant(newId, name.trim())
        _state.update { it.copy(participants = it.participants + participant) }
        saveParticipants()
        
        _state.value.lobbyId?.let { lobbyId ->
            firebaseService.addPlayerToLobby(lobbyId, participant)
        }
    }

    fun addParticipantAndAssign(name: String, selectedRoleId: String) {
        if (name.isBlank()) return
        val newId = UUID.randomUUID().toString()
        val participant = Participant(newId, name.trim())
        _state.update { it.copy(participants = it.participants + participant) }
        _assignmentMap.update { it + (newId to selectedRoleId) }
        saveParticipants()
        
        _state.value.lobbyId?.let { lobbyId ->
            firebaseService.addPlayerToLobby(lobbyId, participant)
        }
    }

    fun removeParticipant(id: String) {
        _state.update { it.copy(participants = it.participants.filter { p -> p.id != id }) }
        _assignmentMap.update { it.filterKeys { k -> k != id } }
        saveParticipants()
        
        _state.value.lobbyId?.let { lobbyId ->
            firebaseService.removePlayerFromLobby(lobbyId, id)
        }
    }

    fun swapPlayers(index1: Int, index2: Int) {
        _state.update { currentState ->
            val newList = currentState.participants.toMutableList()
            if (index1 in newList.indices && index2 in newList.indices) {
                val temp = newList[index1]
                newList[index1] = newList[index2]
                newList[index2] = temp
                currentState.copy(participants = newList)
            } else currentState
        }
        saveParticipants()
    }

    // --- ROLLENWAHL ---

    fun addRoleToGame(role: Role, isForAssignment: Boolean = true) {
        _state.update { it.copy(selectedRoles = sortRoles(it.selectedRoles + SelectedRole(role = role, isForAssignment = isForAssignment))) }
    }

    fun removeRoleFromGame(selectedRoleId: String) {
        _state.update { it.copy(selectedRoles = it.selectedRoles.filter { r -> r.id != selectedRoleId }) }
        _assignmentMap.update { it.filterValues { v -> v != selectedRoleId } }
    }

    private fun sortRoles(roles: List<SelectedRole>): List<SelectedRole> {
        val teamOrder = mapOf(Team.DORF to 1, Team.WERWOELF to 2, Team.VAMPIRE to 3, Team.SONSTIGE to 4)
        return roles.sortedWith(compareBy<SelectedRole> { teamOrder[it.role.team] ?: 5 }.thenBy { it.role.id })
    }

    // --- ZUORDNUNG (Assignment) ---

    fun assignParticipantToSelectedRole(participantId: String, selectedRoleId: String?) {
        _assignmentMap.update { current ->
            val newMap = current.toMutableMap()
            if (selectedRoleId == null) {
                newMap.remove(participantId)
            } else {
                // Falls die Rolle schon jemand anderem gehört, dort entfernen (Eindeutigkeit)
                newMap.entries.removeIf { it.value == selectedRoleId }
                newMap[participantId] = selectedRoleId
            }
            newMap
        }
    }

    fun assignRolesRandomly() {
        val participants = _state.value.participants
        val roles = _state.value.selectedRoles.filter { it.isForAssignment }.shuffled()
        val newMap = mutableMapOf<String, String>()
        participants.forEachIndexed { index, participant ->
            roles.getOrNull(index)?.let { newMap[participant.id] = it.id }
        }
        _assignmentMap.value = newMap
    }

    fun swapAssignments(role1Id: String, role2Id: String) {
        _assignmentMap.update { current ->
            val newMap = current.toMutableMap()
            val p1Id = current.entries.find { it.value == role1Id }?.key
            val p2Id = current.entries.find { it.value == role2Id }?.key
            
            if (p1Id != null) newMap[p1Id] = role2Id
            if (p2Id != null) newMap[p2Id] = role1Id
            
            newMap
        }
    }

    /**
     * Tauscht die Rollen zwischen zwei Teilnehmern.
     */
    fun swapRolesOfParticipants(p1Id: String, p2Id: String) {
        _assignmentMap.update { current ->
            val newMap = current.toMutableMap()
            val r1Id = current[p1Id]
            val r2Id = current[p2Id]
            
            if (r1Id != null) newMap[p2Id] = r1Id else newMap.remove(p2Id)
            if (r2Id != null) newMap[p1Id] = r2Id else newMap.remove(p1Id)
            
            newMap
        }
    }

    // --- SPIEL-LOGIK ---

    fun startGame() {
        val currentLobbyId = _state.value.lobbyId
        _state.update { currentState ->
            val players = currentState.participants.mapNotNull { p ->
                val sRoleId = _assignmentMap.value[p.id]
                val sRole = currentState.selectedRoles.find { it.id == sRoleId }
                sRole?.let { PlayerInGame(p.id, it.role) }
            }
            if (currentLobbyId != null) {
                firebaseService.syncGamePlayers(currentLobbyId, players)
                firebaseService.updateLobbyState(currentLobbyId, GamePhase.NIGHT, 1)
            }
            currentState.copy(activeGame = GameSession(players = players, currentPhase = GamePhase.NIGHT, nightCount = 1))
        }
    }

    fun stopGame() {
        val currentLobbyId = _state.value.lobbyId
        if (currentLobbyId != null) {
            firebaseService.closeLobby(currentLobbyId)
        }
        _state.update { it.copy(activeGame = null, lobbyId = null, lobbyLocked = false) }
    }

    fun addEvent(type: EventType, targetId: String, actorId: String? = null) {
        val game = _state.value.activeGame ?: return
        val event = GameEvent(
            phase = game.currentPhase,
            nightNumber = game.nightCount,
            type = type,
            actorParticipantId = actorId,
            targetParticipantId = targetId
        )
        _state.update { currentState ->
            val updatedGame = currentState.activeGame?.let { it.copy(eventLog = it.eventLog + event) }
            currentState.copy(activeGame = updatedGame)
        }
    }

    fun undoLastEvent() {
        _state.update { currentState ->
            val game = currentState.activeGame ?: return@update currentState
            if (game.eventLog.isEmpty()) return@update currentState
            currentState.copy(activeGame = game.copy(eventLog = game.eventLog.dropLast(1)))
        }
    }

    fun updatePlayerStatus(participantId: String, newStatus: PlayerStatus) {
        val currentLobbyId = _state.value.lobbyId
        _state.update { currentState ->
            val game = currentState.activeGame ?: return@update currentState
            val newPlayers = game.players.map { 
                if (it.participantId == participantId) it.copy(status = newStatus) else it
            }
            if (currentLobbyId != null) {
                firebaseService.updatePlayerStatus(currentLobbyId, participantId, newStatus)
            }
            currentState.copy(activeGame = game.copy(players = newPlayers))
        }
        addEvent(EventType.STATUS_CHANGE_MANUAL, participantId)
    }

    override fun onCleared() {
        super.onCleared()
        firebaseService.removeAuthStateListener(authStateListener)
        val currentLobbyId = _state.value.lobbyId
        if (currentLobbyId != null) {
            firebaseService.closeLobby(currentLobbyId)
        }
    }

    fun signInWithGoogle(idToken: String, onComplete: (Boolean) -> Unit = {}) {
        firebaseService.signInWithGoogle(
            idToken = idToken,
            onSuccess = {
                onComplete(true)
            },
            onFailure = {
                onComplete(false)
            }
        )
    }

    fun signOut() {
        firebaseService.signOut()
    }

    fun signInWithEmail(email: String, password: String, onComplete: (Boolean, String?) -> Unit) {
        firebaseService.signInWithEmail(
            email = email,
            password = password,
            onSuccess = {
                onComplete(true, null)
            },
            onFailure = { e ->
                onComplete(false, e.localizedMessage)
            }
        )
    }

    fun registerWithEmail(email: String, password: String, onComplete: (Boolean, String?) -> Unit) {
        firebaseService.registerWithEmail(
            email = email,
            password = password,
            onSuccess = {
                onComplete(true, null)
            },
            onFailure = { e ->
                onComplete(false, e.localizedMessage)
            }
        )
    }

    fun deleteAllLobbies() {
        firebaseService.deleteAllLobbies()
    }

    // --- SETS ---
    fun saveCurrentAsSet(name: String) {
        if (name.isBlank()) return
        val newSet = GameSet(
            name = name,
            roleIds = _state.value.selectedRoles.filter { it.isForAssignment }.map { it.role.id },
            extraRoleIds = _state.value.selectedRoles.filter { !it.isForAssignment }.map { it.role.id }
        )
        val newSets = _state.value.savedSets + newSet
        gameSetRepository.saveSets(newSets)
        _state.update { it.copy(savedSets = newSets) }
    }

    fun deleteSet(setId: String) {
        val newSets = _state.value.savedSets.filter { it.id != setId }
        gameSetRepository.saveSets(newSets)
        _state.update { it.copy(savedSets = newSets) }
    }

    fun loadSet(set: GameSet) {
        val newSelectedRoles = mutableListOf<SelectedRole>()
        set.roleIds.forEach { id -> RoleRepository.getRoleById(id)?.let { role -> newSelectedRoles.add(SelectedRole(role = role, isForAssignment = true)) } }
        set.extraRoleIds.forEach { id -> RoleRepository.getRoleById(id)?.let { role -> newSelectedRoles.add(SelectedRole(role = role, isForAssignment = false)) } }
        _state.update { it.copy(selectedRoles = sortRoles(newSelectedRoles)) }
    }
}
