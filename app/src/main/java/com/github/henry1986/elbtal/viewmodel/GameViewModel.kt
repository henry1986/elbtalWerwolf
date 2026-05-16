package com.github.henry1986.elbtal.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.github.henry1986.elbtal.data.GameSetRepository
import com.github.henry1986.elbtal.data.ParticipantRepository
import com.github.henry1986.elbtal.data.RoleRepository
import com.github.henry1986.elbtal.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val participantRepository = ParticipantRepository(application)
    private val gameSetRepository = GameSetRepository(application)
    
    private val _state = MutableStateFlow(GameState())
    val state: StateFlow<GameState> = _state.asStateFlow()

    init {
        val savedPlayers = participantRepository.loadParticipants()
        val savedSets = gameSetRepository.loadSets()
        _state.update { it.copy(players = savedPlayers, savedSets = savedSets) }
    }

    private fun saveCurrentParticipants() {
        participantRepository.saveParticipants(_state.value.players)
    }

    fun addPlayer(name: String, selectedRoleId: String? = null) {
        if (name.isBlank()) return
        _state.update { currentState ->
            val newPlayer = Player(
                id = UUID.randomUUID().toString(),
                name = name.trim(),
                selectedRoleId = selectedRoleId
            )
            currentState.copy(players = currentState.players + newPlayer)
        }
        saveCurrentParticipants()
    }

    fun removePlayer(playerId: String) {
        _state.update { currentState ->
            currentState.copy(players = currentState.players.filter { it.id != playerId })
        }
        saveCurrentParticipants()
    }

    fun updatePlayerStatus(playerId: String, newStatus: PlayerStatus) {
        _state.update { currentState ->
            currentState.copy(
                players = currentState.players.map { player ->
                    if (player.id == playerId) player.copy(status = newStatus) else player
                }
            )
        }
    }

    private fun sortRoles(roles: List<SelectedRole>): List<SelectedRole> {
        val teamOrder = mapOf(
            Team.DORF to 1,
            Team.WERWOELF to 2,
            Team.VAMPIRE to 3,
            Team.SONSTIGE to 4
        )
        return roles.sortedWith(
            compareBy<SelectedRole> { teamOrder[it.role.team] ?: 5 }
                .thenBy { it.role.id }
        )
    }

    fun addRoleToGame(role: Role, isForAssignment: Boolean = true) {
        _state.update { currentState ->
            val newList = currentState.selectedRoles + SelectedRole(role = role, isForAssignment = isForAssignment)
            currentState.copy(selectedRoles = sortRoles(newList))
        }
    }

    fun removeRoleFromGame(selectedRoleId: String) {
        _state.update { currentState ->
            val newPlayers = currentState.players.map { 
                if (it.selectedRoleId == selectedRoleId) it.copy(selectedRoleId = null) else it
            }
            currentState.copy(
                selectedRoles = currentState.selectedRoles.filter { it.id != selectedRoleId },
                players = newPlayers
            )
        }
    }

    fun saveCurrentAsSet(name: String) {
        if (name.isBlank()) return
        _state.update { currentState ->
            val newSet = GameSet(
                name = name,
                roleIds = currentState.selectedRoles.filter { it.isForAssignment }.map { it.role.id },
                extraRoleIds = currentState.selectedRoles.filter { !it.isForAssignment }.map { it.role.id }
            )
            val newSets = currentState.savedSets + newSet
            gameSetRepository.saveSets(newSets)
            currentState.copy(savedSets = newSets)
        }
    }

    fun deleteSet(setId: String) {
        _state.update { currentState ->
            val newSets = currentState.savedSets.filter { it.id != setId }
            gameSetRepository.saveSets(newSets)
            currentState.copy(savedSets = newSets)
        }
    }

    fun loadSet(set: GameSet) {
        _state.update { currentState ->
            val newSelectedRoles = mutableListOf<SelectedRole>()
            
            set.roleIds.forEach { id ->
                RoleRepository.getRoleById(id)?.let { role ->
                    newSelectedRoles.add(SelectedRole(role = role, isForAssignment = true))
                }
            }
            set.extraRoleIds.forEach { id ->
                RoleRepository.getRoleById(id)?.let { role ->
                    newSelectedRoles.add(SelectedRole(role = role, isForAssignment = false))
                }
            }
            
            currentState.copy(selectedRoles = sortRoles(newSelectedRoles))
        }
    }

    fun assignRolesRandomly() {
        _state.update { currentState ->
            val rolesToAssign = currentState.selectedRoles.filter { it.isForAssignment }.shuffled()
            val newPlayers = currentState.players.mapIndexed { index, player ->
                player.copy(selectedRoleId = rolesToAssign.getOrNull(index)?.id)
            }
            currentState.copy(players = newPlayers)
        }
    }

    fun swapSelectedRoles(role1Id: String, role2Id: String) {
        _state.update { currentState ->
            val p1 = currentState.players.find { it.selectedRoleId == role1Id }
            val p2 = currentState.players.find { it.selectedRoleId == role2Id }
            
            val newPlayers = currentState.players.map { player ->
                when {
                    player.id == p1?.id -> player.copy(selectedRoleId = role2Id)
                    player.id == p2?.id -> player.copy(selectedRoleId = role1Id)
                    else -> player
                }
            }
            currentState.copy(players = newPlayers)
        }
    }

    fun assignPlayerToRole(playerId: String, selectedRoleId: String?) {
        _state.update { currentState ->
            val newPlayers = currentState.players.map { player ->
                when {
                    player.id == playerId -> player.copy(selectedRoleId = selectedRoleId)
                    player.selectedRoleId == selectedRoleId && selectedRoleId != null -> player.copy(selectedRoleId = null)
                    else -> player
                }
            }
            currentState.copy(players = newPlayers)
        }
    }

    fun setPhase(phase: GamePhase) {
        _state.update { it.copy(currentPhase = phase) }
    }
}
