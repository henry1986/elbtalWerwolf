package com.github.henry1986.elbtal.model

import androidx.annotation.StringRes
import kotlinx.serialization.Serializable

enum class Team(val colorHex: Long) {
    DORF(0xFFFFEB3B),
    WERWOELF(0xFFB71C1C),
    VAMPIRE(0xFFFF1744),
    SONSTIGE(0xFF9575CD)
}

enum class Alignment {
    MENSCH, MONSTER
}

@Serializable
enum class PlayerStatus {
    LEBENDIG, GEIST, TOT
}

enum class ActionFrequency {
    EVERY_NIGHT,
    EVERY_DAY,
    ONCE_PER_GAME,
    ONCE_PER_NIGHT,
    ON_DEATH
}

data class ActionDefinition(
    val type: EventType,
    val frequency: ActionFrequency,
    @StringRes val labelResId: Int,
    val phase: GamePhase
)

data class Role(
    val id: String,
    @get:StringRes val nameResId: Int,
    @get:StringRes val descriptionResId: Int,
    val team: Team,
    val alignment: Alignment,
    val isActive: Boolean,
    val callOrder: Int? = null,
    @get:StringRes val tipsResId: Int? = null,
    val actions: List<ActionDefinition> = emptyList()
) {
    /**
     * Berechnet, welche Aktionen in der aktuellen Situation verfügbar sind.
     */
    fun getAvailableActions(session: GameSession, player: PlayerInGame): List<ActionDefinition> {
        return actions.filter { action ->
            // 1. Phase muss stimmen
            if (action.phase != session.currentPhase) return@filter false
            
            // 2. Frequenz-Check
            when (action.frequency) {
                ActionFrequency.ONCE_PER_GAME -> {
                    // Prüfe im EventLog, ob dieser Spieler diese Aktion schon mal gemacht hat
                    session.eventLog.none { it.actorParticipantId == player.participantId && it.type == action.type }
                }
                ActionFrequency.ONCE_PER_NIGHT -> {
                    session.eventLog.none { 
                        it.actorParticipantId == player.participantId && 
                        it.type == action.type && 
                        it.nightNumber == session.nightCount 
                    }
                }
                // Spezial-Logik für Leibwächter etc. würde hier oder im ViewModel erfolgen
                else -> true
            }
        }
    }
}

@Serializable
data class Participant(
    val id: String,
    val name: String
)

data class PlayerInGame(
    val participantId: String,
    val role: Role,
    val status: PlayerStatus = PlayerStatus.LEBENDIG,
    val effects: Set<String> = emptySet()
)

data class GameEvent(
    val id: String = java.util.UUID.randomUUID().toString(),
    val phase: GamePhase,
    val nightNumber: Int,
    val type: EventType,
    val actorParticipantId: String?,
    val targetParticipantId: String,
    val timestamp: Long = System.currentTimeMillis()
)

enum class EventType {
    ATTACK_WERWOLF,
    ATTACK_VAMPIR,
    HEAL_HEXE,
    POISON_HEXE,
    PROTECT_LEIBWAECHTER,
    CHECK_SEHERIN,
    INFECT_VIRUS,
    LYNCH_VOTE,
    STATUS_CHANGE_MANUAL,
    HUNTER_SHOT,
    GIVE_AMULETT_SCHUTZ,
    GIVE_AMULETT_SCHMUTZ
}

data class SelectedRole(
    val id: String = java.util.UUID.randomUUID().toString(),
    val role: Role,
    val isForAssignment: Boolean = true
)

@Serializable
data class GameSet(
    val id: String = java.util.UUID.randomUUID().toString(),
    val name: String,
    val roleIds: List<String>,
    val extraRoleIds: List<String> = emptyList()
)

data class GameSession(
    val players: List<PlayerInGame> = emptyList(),
    val eventLog: List<GameEvent> = emptyList(),
    val currentPhase: GamePhase = GamePhase.SETUP,
    val nightCount: Int = 0,
    val currentNightStep: Int = 0
) {
    /**
     * Ermittelt den Teilnehmer, der aktuell das Amulett des Schutzes besitzt.
     */
    fun getAmulettSchutzHolderId(): String? {
        return eventLog
            .filter { it.type == EventType.GIVE_AMULETT_SCHUTZ }
            .lastOrNull()?.targetParticipantId
    }

    /**
     * Ermittelt den Teilnehmer, der aktuell das Amulett des Schmutzes besitzt.
     */
    fun getAmulettSchmutzHolderId(): String? {
        return eventLog
            .filter { it.type == EventType.GIVE_AMULETT_SCHMUTZ }
            .lastOrNull()?.targetParticipantId
    }

    /**
     * Ermittelt die Teilnehmer-IDs, die in der aktuellen Nacht angegriffen wurden.
     */
    fun getCurrentNightVictims(): Set<String> {
        return eventLog
            .filter { it.nightNumber == nightCount && it.phase == GamePhase.NIGHT }
            .filter { it.type == EventType.ATTACK_WERWOLF || it.type == EventType.ATTACK_VAMPIR }
            .map { it.targetParticipantId }
            .toSet()
    }

    /**
     * Ermittelt, wer in dieser Nacht geschützt ist.
     */
    fun getProtectedParticipants(): Set<String> {
        return eventLog
            .filter { it.nightNumber == nightCount && it.type == EventType.PROTECT_LEIBWAECHTER }
            .map { it.targetParticipantId }
            .toSet()
    }
}

data class GameState(
    val participants: List<Participant> = emptyList(),
    val selectedRoles: List<SelectedRole> = emptyList(),
    val savedSets: List<GameSet> = emptyList(),
    val activeGame: GameSession? = null,
    val lobbyId: String? = null,
    val lobbyLocked: Boolean = false,
    val lobbyPublic: Boolean = true
)

enum class GamePhase {
    SETUP, NIGHT, DAY, LYNCHING
}
