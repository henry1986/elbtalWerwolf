package com.github.henry1986.elbtal.model

import androidx.annotation.StringRes
import kotlinx.serialization.Serializable

enum class Team {
    DORF, WERWOELF, VAMPIRE, SONSTIGE
}

enum class Alignment {
    MENSCH, MONSTER
}

@Serializable
enum class PlayerStatus {
    LEBENDIG, GEIST, TOT
}

data class Role(
    val id: String,
    @get:StringRes val nameResId: Int,
    @get:StringRes val descriptionResId: Int,
    val team: Team,
    val alignment: Alignment,
    val isActive: Boolean,
    val callOrder: Int? = null
)

@Serializable
data class Player(
    val id: String,
    val name: String,
    val selectedRoleId: String? = null,
    val status: PlayerStatus = PlayerStatus.LEBENDIG,
    val hasGhostVoted: Boolean = false,
    val effects: List<String> = emptyList()
)

data class SelectedRole(
    val id: String = java.util.UUID.randomUUID().toString(),
    val role: Role,
    val isForAssignment: Boolean = true
)

@Serializable
data class GameSet(
    val id: String = java.util.UUID.randomUUID().toString(),
    val name: String,
    val roleIds: List<String>, // Wir speichern nur IDs für Persistenz
    val extraRoleIds: List<String> = emptyList()
)

data class GameState(
    val players: List<Player> = emptyList(),
    val selectedRoles: List<SelectedRole> = emptyList(),
    val savedSets: List<GameSet> = emptyList(),
    val currentPhase: GamePhase = GamePhase.SETUP,
    val nightCount: Int = 0
)

enum class GamePhase {
    SETUP, NIGHT, DAY, LYNCHING
}
