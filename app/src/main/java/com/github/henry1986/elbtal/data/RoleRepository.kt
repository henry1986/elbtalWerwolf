package com.github.henry1986.elbtal.data

import com.github.henry1986.elbtal.R
import com.github.henry1986.elbtal.model.*

object RoleRepository {
    val allRoles: List<Role> = listOf(
        // --- 1. SCHUTZ-PHASE ---
        Role(
            id = "LEIBWAECHTER",
            nameResId = R.string.role_leibwaechter_name,
            descriptionResId = R.string.role_leibwaechter_desc,
            team = Team.DORF,
            alignment = Alignment.MENSCH,
            isActive = true,
            callOrder = 100,
            actions = listOf(ActionDefinition(EventType.PROTECT_LEIBWAECHTER, ActionFrequency.ONCE_PER_NIGHT, R.string.role_leibwaechter_name, GamePhase.NIGHT))
        ),
        Role(
            id = "DORFSCHLAMPE",
            nameResId = R.string.role_dorfschlampe_name,
            descriptionResId = R.string.role_dorfschlampe_desc,
            team = Team.DORF,
            alignment = Alignment.MENSCH,
            isActive = true,
            callOrder = 110
            // Später: Spezial-Aktion "Schlafen bei..."
        ),
        Role(
            id = "DORFDOMINA",
            nameResId = R.string.role_dorfdomina_name,
            descriptionResId = R.string.role_dorfdomina_desc,
            team = Team.DORF,
            alignment = Alignment.MENSCH,
            isActive = true,
            callOrder = 120
        ),

        // --- 2. MORD-PHASE ---
        Role(
            id = "WERWOLF",
            nameResId = R.string.role_werwolf_name,
            descriptionResId = R.string.role_werwolf_desc,
            team = Team.WERWOELF,
            alignment = Alignment.MONSTER,
            isActive = true,
            callOrder = 200,
            actions = listOf(ActionDefinition(EventType.ATTACK_WERWOLF, ActionFrequency.ONCE_PER_NIGHT, R.string.role_werwolf_name, GamePhase.NIGHT))
        ),
        Role(
            id = "VAMPIR",
            nameResId = R.string.role_vampir_name,
            descriptionResId = R.string.role_vampir_desc,
            team = Team.VAMPIRE,
            alignment = Alignment.MONSTER,
            isActive = true,
            callOrder = 210,
            actions = listOf(ActionDefinition(EventType.ATTACK_VAMPIR, ActionFrequency.ONCE_PER_NIGHT, R.string.role_vampir_name, GamePhase.NIGHT))
        ),

        // --- 3. RETTUNGS- & INFO-PHASE ---
        Role(
            id = "HEXE",
            nameResId = R.string.role_hexe_name,
            descriptionResId = R.string.role_hexe_desc,
            team = Team.DORF,
            alignment = Alignment.MENSCH,
            isActive = true,
            callOrder = 300,
            actions = listOf(
                ActionDefinition(EventType.HEAL_HEXE, ActionFrequency.ONCE_PER_GAME, R.string.role_hexe_name, GamePhase.NIGHT),
                ActionDefinition(EventType.POISON_HEXE, ActionFrequency.ONCE_PER_GAME, R.string.role_hexe_name, GamePhase.NIGHT)
            )
        ),
        Role(
            id = "SEHERIN",
            nameResId = R.string.role_seherin_name,
            descriptionResId = R.string.role_seherin_desc,
            team = Team.DORF,
            alignment = Alignment.MENSCH,
            isActive = true,
            callOrder = 310,
            actions = listOf(ActionDefinition(EventType.CHECK_SEHERIN, ActionFrequency.ONCE_PER_NIGHT, R.string.role_seherin_name, GamePhase.NIGHT))
        ),

        // --- ANDERE ---
        Role("DORFBEWOHNER", R.string.role_dorfbewohner_name, R.string.role_dorfbewohner_desc, Team.DORF, Alignment.MENSCH, false),
        Role("JAEGER", R.string.role_jaeger_name, R.string.role_jaeger_desc, Team.DORF, Alignment.MENSCH, false, actions = listOf(ActionDefinition(EventType.HUNTER_SHOT, ActionFrequency.ONCE_PER_GAME, R.string.role_jaeger_name, GamePhase.DAY))),
        Role("VIRUS", R.string.role_virus_name, R.string.role_virus_desc, Team.SONSTIGE, Alignment.MONSTER, true, 250, actions = listOf(ActionDefinition(EventType.INFECT_VIRUS, ActionFrequency.ONCE_PER_NIGHT, R.string.role_virus_name, GamePhase.NIGHT))),
        Role("KULTFUEHRER", R.string.role_kultfuehrer_name, R.string.role_kultfuehrer_desc, Team.SONSTIGE, Alignment.MENSCH, true, 260)
        // ... (Restliche Rollen hier weggelassen für Kürze, CallOrder nach Schema einfügen)
    )

    fun getRoleById(id: String): Role? = allRoles.find { it.id == id }
}
