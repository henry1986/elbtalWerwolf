package com.github.henry1986.elbtal.model

import androidx.annotation.StringRes

enum class Team {
    DORF, WERWOELF, VAMPIRE, KULT, SONSTIGE
}

enum class Alignment {
    MENSCH, MONSTER
}

enum class PlayerStatus {
    LEBENDIG, GEIST, TOT
}

data class Role(
    val id: String, // Eindeutige ID für Logik-Checks (z.B. "HEXE", "SEHERIN")
    @get:StringRes val nameResId: Int,
    @get:StringRes val descriptionResId: Int,
    val team: Team,
    val alignment: Alignment,
    val isActive: Boolean,
    val callOrder: Int? = null
)

data class Player(
    val id: String,
    val name: String,
    val role: Role,
    val status: PlayerStatus = PlayerStatus.LEBENDIG,
    val hasGhostVoted: Boolean = false, // Falls Geist, hat er schon einmalig abgestimmt?
    val effects: List<String> = emptyList() // z.B. "infiziert", "verliebt", "geschützt"
)

data class GameState(
    val players: List<Player> = emptyList(),
    val currentPhase: GamePhase = GamePhase.SETUP,
    val nightCount: Int = 0
)

enum class GamePhase {
    SETUP, NIGHT, DAY, LYNCHING
}
