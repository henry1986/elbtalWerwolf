package com.github.henry1986.elbtal.data

import com.github.henry1986.elbtal.R
import com.github.henry1986.elbtal.model.*

object RoleRepository {
    val allRoles: List<Role> = listOf(
        // --- 1. SPEZIAL-PHASE (1. Nacht / Einmalige Aktionen) ---
        Role("DOEPPELGAENGER", R.string.role_doppelgaenger_name, R.string.role_doppelgaenger_desc, Team.DORF, Alignment.MENSCH, true, 10),
        Role("AMOR", R.string.role_amor_name, R.string.role_amor_desc, Team.DORF, Alignment.MENSCH, true, 20),
        Role("SCHWARZE_WITWE", R.string.role_schwarze_witwe_name, R.string.role_schwarze_witwe_desc, Team.SONSTIGE, Alignment.MENSCH, true, 30),
        Role("FREIMAURER", R.string.role_freimaurer_name, R.string.role_freimaurer_desc, Team.DORF, Alignment.MENSCH, false, 40),
        Role("TRUNKENBOLD", R.string.role_trunkenbold_name, R.string.role_trunkenbold_desc, Team.DORF, Alignment.MENSCH, true, 50),

        // --- 2. AMULETT-PHASE (Jede Nacht) ---
        Role(
            id = "AMULETT_SCHUTZ",
            nameResId = R.string.role_amulett_schutz_name,
            descriptionResId = R.string.role_amulett_schutz_desc,
            team = Team.SONSTIGE,
            alignment = Alignment.MENSCH,
            isActive = true,
            callOrder = 60,
            actions = listOf(ActionDefinition(EventType.GIVE_AMULETT_SCHUTZ, ActionFrequency.EVERY_NIGHT, R.string.role_amulett_schutz_name, GamePhase.NIGHT))
        ),
        Role(
            id = "AMULETT_SCHMUTZ",
            nameResId = R.string.role_amulett_schmutz_name,
            descriptionResId = R.string.role_amulett_schmutz_desc,
            team = Team.SONSTIGE,
            alignment = Alignment.MENSCH,
            isActive = true,
            callOrder = 70,
            actions = listOf(ActionDefinition(EventType.GIVE_AMULETT_SCHMUTZ, ActionFrequency.EVERY_NIGHT, R.string.role_amulett_schmutz_name, GamePhase.NIGHT))
        ),

        // --- 3. SPEZIAL AKTIVE (Vor Schutz) ---
        Role("ANGELA_MERKEL", R.string.role_angela_merkel_name, R.string.role_angela_merkel_desc, Team.DORF, Alignment.MENSCH, true, 80),

        // --- 4. WERWOLF-GRUPPE ---
        Role(
            id = "WERWOLF",
            nameResId = R.string.role_werwolf_name,
            descriptionResId = R.string.role_werwolf_desc,
            team = Team.WERWOELF,
            alignment = Alignment.MONSTER,
            isActive = true,
            callOrder = 90,
            actions = listOf(ActionDefinition(EventType.ATTACK_WERWOLF, ActionFrequency.ONCE_PER_NIGHT, R.string.role_werwolf_name, GamePhase.NIGHT))
        ),
        Role("WERWOLFSJUNGE", R.string.role_werwolfsjunge_name, R.string.role_werwolfsjunge_desc, Team.WERWOELF, Alignment.MONSTER, true, 91),
        Role("WOLFGANG", R.string.role_wolfgang_name, R.string.role_wolfgang_desc, Team.WERWOELF, Alignment.MENSCH, true, 92),
        Role("EINSAMER_WOLF", R.string.role_einsamer_wolf_name, R.string.role_einsamer_wolf_desc, Team.WERWOELF, Alignment.MONSTER, true, 93),
        Role("TRAUMWOLF", R.string.role_traumwolf_name, R.string.role_traumwolf_desc, Team.WERWOELF, Alignment.MONSTER, false, 94),
        Role("GUENSTLING", R.string.role_guenstling_name, R.string.role_guenstling_desc, Team.WERWOELF, Alignment.MENSCH, false, 100),
        Role("URWOLF", R.string.role_urwolf_name, R.string.role_urwolf_desc, Team.WERWOELF, Alignment.MONSTER, true, 110),
        Role("ZAUBERMEISTERIN", R.string.role_zaubermeisterin_name, R.string.role_zaubermeisterin_desc, Team.WERWOELF, Alignment.MENSCH, true, 120),

        // --- 5. VAMPIR-GRUPPE ---
        Role(
            id = "VAMPIR",
            nameResId = R.string.role_vampir_name,
            descriptionResId = R.string.role_vampir_desc,
            team = Team.VAMPIRE,
            alignment = Alignment.MONSTER,
            isActive = true,
            callOrder = 130,
            actions = listOf(ActionDefinition(EventType.ATTACK_VAMPIR, ActionFrequency.ONCE_PER_NIGHT, R.string.role_vampir_name, GamePhase.NIGHT))
        ),
        Role("CLAUDIA", R.string.role_claudia_name, R.string.role_claudia_desc, Team.VAMPIRE, Alignment.MONSTER, true, 131),
        Role("CLAIRE", R.string.role_claire_name, R.string.role_claire_desc, Team.VAMPIRE, Alignment.MENSCH, true, 132),
        Role("NOSFERATU", R.string.role_nosferatu_name, R.string.role_nosferatu_desc, Team.VAMPIRE, Alignment.MONSTER, true, 133),
        Role("DORMIAN", R.string.role_dormian_name, R.string.role_dormian_desc, Team.VAMPIRE, Alignment.MONSTER, false, 134),
        Role("RENFIELD", R.string.role_renfield_name, R.string.role_renfield_desc, Team.VAMPIRE, Alignment.MENSCH, false, 140),
        Role("GRAF_DRACULA", R.string.role_graf_dracula_name, R.string.role_graf_dracula_desc, Team.VAMPIRE, Alignment.MONSTER, true, 150),
        Role("VALENTINA", R.string.role_valentina_name, R.string.role_valentina_desc, Team.VAMPIRE, Alignment.MONSTER, true, 160),

        // --- 6. WEITERE BÖSE ---
        Role("VIRUS", R.string.role_virus_name, R.string.role_virus_desc, Team.SONSTIGE, Alignment.MONSTER, true, 170, actions = listOf(ActionDefinition(EventType.INFECT_VIRUS, ActionFrequency.ONCE_PER_NIGHT, R.string.role_virus_name, GamePhase.NIGHT))),

        // --- 7. SCHUTZ-PHASE ---
        Role(
            id = "LEIBWAECHTER",
            nameResId = R.string.role_leibwaechter_name,
            descriptionResId = R.string.role_leibwaechter_desc,
            team = Team.DORF,
            alignment = Alignment.MENSCH,
            isActive = true,
            callOrder = 180,
            actions = listOf(ActionDefinition(EventType.PROTECT_LEIBWAECHTER, ActionFrequency.ONCE_PER_NIGHT, R.string.role_leibwaechter_name, GamePhase.NIGHT))
        ),
        Role("PRIESTER", R.string.role_priester_name, R.string.role_priester_desc, Team.DORF, Alignment.MENSCH, true, 181),
        Role("DORFSCHLAMPE", R.string.role_dorfschlampe_name, R.string.role_dorfschlampe_desc, Team.DORF, Alignment.MENSCH, true, 190),
        Role("DORFDOMINA", R.string.role_dorfdomina_name, R.string.role_dorfdomina_desc, Team.DORF, Alignment.MENSCH, true, 191),
        Role("DRAHTZIEHER", R.string.role_drahtzieher_name, R.string.role_drahtzieher_desc, Team.DORF, Alignment.MENSCH, true, 200),

        // --- 8. RETTUNGS- & INFO-PHASE ---
        Role(
            id = "HEXE",
            nameResId = R.string.role_hexe_name,
            descriptionResId = R.string.role_hexe_desc,
            team = Team.DORF,
            alignment = Alignment.MENSCH,
            isActive = true,
            callOrder = 210,
            actions = listOf(
                ActionDefinition(EventType.HEAL_HEXE, ActionFrequency.ONCE_PER_GAME, R.string.role_hexe_name, GamePhase.NIGHT),
                ActionDefinition(EventType.POISON_HEXE, ActionFrequency.ONCE_PER_GAME, R.string.role_hexe_name, GamePhase.NIGHT)
            )
        ),
        Role("VERFLUCHTE", R.string.role_verfluchte_name, R.string.role_verfluchte_desc, Team.DORF, Alignment.MENSCH, true, 220),
        Role("RECHTHABER", R.string.role_rechthaber_name, R.string.role_rechthaber_desc, Team.DORF, Alignment.MENSCH, true, 230),
        Role("CASANOVA", R.string.role_casanova_name, R.string.role_casanova_desc, Team.SONSTIGE, Alignment.MENSCH, true, 240),
        Role("KULTFUEHRER", R.string.role_kultfuehrer_name, R.string.role_kultfuehrer_desc, Team.SONSTIGE, Alignment.MENSCH, true, 241),
        
        // Sehende Rollen
        Role("SEHERIN", R.string.role_seherin_name, R.string.role_seherin_desc, Team.DORF, Alignment.MENSCH, true, 250, actions = listOf(ActionDefinition(EventType.CHECK_SEHERIN, ActionFrequency.ONCE_PER_NIGHT, R.string.role_seherin_name, GamePhase.NIGHT))),
        Role("TAROT", R.string.role_tarot_name, R.string.role_tarot_desc, Team.DORF, Alignment.MENSCH, true, 251),
        Role("AURASEHER", R.string.role_auraseher_name, R.string.role_auraseher_desc, Team.DORF, Alignment.MENSCH, true, 252),
        Role("P_ERMITTLER", R.string.role_p_ermittler_name, R.string.role_p_ermittler_desc, Team.DORF, Alignment.MENSCH, true, 253),
        Role("SCHLAFLOSER", R.string.role_schlafloser_name, R.string.role_schlafloser_desc, Team.DORF, Alignment.MENSCH, true, 254),
        Role("ALTER_MANN", R.string.role_alter_mann_name, R.string.role_alter_mann_desc, Team.DORF, Alignment.MENSCH, true, 255),

        // Stimmrecht & Chaos
        Role("AGITATOR", R.string.role_agitator_name, R.string.role_agitator_desc, Team.DORF, Alignment.MENSCH, true, 260),
        Role("MUMIE", R.string.role_mumie_name, R.string.role_mumie_desc, Team.DORF, Alignment.MONSTER, true, 261),
        Role("UNRUHESTIFTER", R.string.role_unruhestifter_name, R.string.role_unruhestifter_desc, Team.DORF, Alignment.MENSCH, true, 270),
        Role("BESCHWOERERIN", R.string.role_beschwoererin_name, R.string.role_beschwoererin_desc, Team.DORF, Alignment.MENSCH, true, 271),
        Role("BLOODY_MARY", R.string.role_bloody_mary_name, R.string.role_bloody_mary_desc, Team.DORF, Alignment.MENSCH, false, 280),

        // --- 9. PASSIVE ROLLEN (Ohne Aufruf) ---
        Role("DORFBEWOHNER", R.string.role_dorfbewohner_name, R.string.role_dorfbewohner_desc, Team.DORF, Alignment.MENSCH, false),
        Role("PRINZ", R.string.role_prinz_name, R.string.role_prinz_desc, Team.DORF, Alignment.MENSCH, false),
        Role("SCHLAEUFERER", R.string.role_schlaeuferer_name, R.string.role_schlaeuferer_desc, Team.DORF, Alignment.MENSCH, false),
        Role("HARTER_BURSCHE", R.string.role_harter_bursche_name, R.string.role_harter_bursche_desc, Team.DORF, Alignment.MENSCH, false),
        Role("AUSSAETZIGE", R.string.role_aussaetzige_name, R.string.role_aussaetzige_desc, Team.DORF, Alignment.MENSCH, false),
        Role("HOLDE_MAID", R.string.role_holde_maid_name, R.string.role_holde_maid_desc, Team.DORF, Alignment.MENSCH, false),
        Role("MAERTYRERIN", R.string.role_maertyrerin_name, R.string.role_maertyrerin_desc, Team.DORF, Alignment.MENSCH, false),
        Role("LYKANTHROP", R.string.role_lykanthrop_name, R.string.role_lykanthrop_desc, Team.DORF, Alignment.MONSTER, false),
        Role("FRANKS_MONSTER", R.string.role_franks_monster_name, R.string.role_franks_monster_desc, Team.DORF, Alignment.MONSTER, false),
        Role("SEHERLEHRLING", R.string.role_seherlehrling_name, R.string.role_seherlehrling_desc, Team.DORF, Alignment.MENSCH, false),
        Role("DR_BOOM", R.string.role_dr_boom_name, R.string.role_dr_boom_desc, Team.DORF, Alignment.MENSCH, false),
        Role("JAEGER", R.string.role_jaeger_name, R.string.role_jaeger_desc, Team.DORF, Alignment.MENSCH, false, actions = listOf(ActionDefinition(EventType.HUNTER_SHOT, ActionFrequency.ONCE_PER_GAME, R.string.role_jaeger_name, GamePhase.DAY))),
        Role("ROTKAEPPCHEN", R.string.role_rotkaeppchen_name, R.string.role_rotkaeppchen_desc, Team.DORF, Alignment.MENSCH, false),
        Role("ROTKAPPE", R.string.role_rotkappe_name, R.string.role_rotkappe_desc, Team.DORF, Alignment.MENSCH, false),
        Role("DIKTATOR", R.string.role_diktator_name, R.string.role_diktator_desc, Team.DORF, Alignment.MENSCH, false),
        Role("IDIOT", R.string.role_idiot_name, R.string.role_idiot_desc, Team.DORF, Alignment.MENSCH, false),
        Role("PAZIFISTIN", R.string.role_pazifistin_name, R.string.role_pazifistin_desc, Team.DORF, Alignment.MENSCH, false),
        Role("LINKER_BLOB", R.string.role_linker_blob_name, R.string.role_linker_blob_desc, Team.SONSTIGE, Alignment.MONSTER, false),
        Role("RECHTER_BLOB", R.string.role_rechter_blob_name, R.string.role_rechter_blob_desc, Team.SONSTIGE, Alignment.MONSTER, false),
        Role("GERBER", R.string.role_gerber_name, R.string.role_gerber_desc, Team.SONSTIGE, Alignment.MENSCH, false),
        Role("MASOCHIST", R.string.role_masochist_name, R.string.role_masochist_desc, Team.SONSTIGE, Alignment.MENSCH, false)
    )

    fun getRoleById(id: String): Role? = allRoles.find { it.id == id }
}
