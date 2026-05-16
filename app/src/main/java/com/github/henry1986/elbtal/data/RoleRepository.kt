package com.github.henry1986.elbtal.data

import com.github.henry1986.elbtal.R
import com.github.henry1986.elbtal.model.Alignment
import com.github.henry1986.elbtal.model.Role
import com.github.henry1986.elbtal.model.Team

object RoleRepository {
    val allRoles: List<Role> = listOf(
        // GUTE ROLLEN - AKTIV
        Role("DOEPPELGAENGER", R.string.role_doppelgaenger_name, R.string.role_doppelgaenger_desc, Team.DORF, Alignment.MENSCH, true, 10),
        Role("AMOR", R.string.role_amor_name, R.string.role_amor_desc, Team.DORF, Alignment.MENSCH, true, 20),
        Role("ANGELA_MERKEL", R.string.role_angela_merkel_name, R.string.role_angela_merkel_desc, Team.DORF, Alignment.MENSCH, true, 80),
        Role("LEIBWAECHTER", R.string.role_leibwaechter_name, R.string.role_leibwaechter_desc, Team.DORF, Alignment.MENSCH, true, 180),
        Role("PRIESTER", R.string.role_priester_name, R.string.role_priester_desc, Team.DORF, Alignment.MENSCH, true, 180),
        Role("DORFSCHLAMPE", R.string.role_dorfschlampe_name, R.string.role_dorfschlampe_desc, Team.DORF, Alignment.MENSCH, true, 190),
        Role("DORFDOMINA", R.string.role_dorfdomina_name, R.string.role_dorfdomina_desc, Team.DORF, Alignment.MENSCH, true, 190),
        Role("DRAHTZIEHER", R.string.role_drahtzieher_name, R.string.role_drahtzieher_desc, Team.DORF, Alignment.MENSCH, true, 200),
        Role("HEXE", R.string.role_hexe_name, R.string.role_hexe_desc, Team.DORF, Alignment.MENSCH, true, 210),
        Role("RECHTHABER", R.string.role_rechthaber_name, R.string.role_rechthaber_desc, Team.DORF, Alignment.MENSCH, true, 230),
        Role("SEHERIN", R.string.role_seherin_name, R.string.role_seherin_desc, Team.DORF, Alignment.MENSCH, true, 250),
        Role("TAROT", R.string.role_tarot_name, R.string.role_tarot_desc, Team.DORF, Alignment.MENSCH, true, 250),
        Role("AURASEHER", R.string.role_auraseher_name, R.string.role_auraseher_desc, Team.DORF, Alignment.MENSCH, true, 250),
        Role("P_ERMITTLER", R.string.role_p_ermittler_name, R.string.role_p_ermittler_desc, Team.DORF, Alignment.MENSCH, true, 250),
        Role("SCHLAFLOSER", R.string.role_schlafloser_name, R.string.role_schlafloser_desc, Team.DORF, Alignment.MENSCH, true, 250),
        Role("ALTER_MANN", R.string.role_alter_mann_name, R.string.role_alter_mann_desc, Team.DORF, Alignment.MENSCH, true, 250),
        Role("AGITATOR", R.string.role_agitator_name, R.string.role_agitator_desc, Team.DORF, Alignment.MENSCH, true, 260),
        Role("MUMIE", R.string.role_mumie_name, R.string.role_mumie_desc, Team.DORF, Alignment.MONSTER, true, 260),
        Role("UNRUHESTIFTER", R.string.role_unruhestifter_name, R.string.role_unruhestifter_desc, Team.DORF, Alignment.MENSCH, true, 270),
        Role("BESCHWOERERIN", R.string.role_beschwoererin_name, R.string.role_beschwoererin_desc, Team.DORF, Alignment.MENSCH, true, 270),
        Role("TRUNKENBOLD", R.string.role_trunkenbold_name, R.string.role_trunkenbold_desc, Team.DORF, Alignment.MENSCH, true, 50),
        Role("VERFLUCHTE", R.string.role_verfluchte_name, R.string.role_verfluchte_desc, Team.DORF, Alignment.MENSCH, true, 220),

        // GUTE ROLLEN - PASSIV
        Role("DORFBEWOHNER", R.string.role_dorfbewohner_name, R.string.role_dorfbewohner_desc, Team.DORF, Alignment.MENSCH, false),
        Role("FREIMAURER", R.string.role_freimaurer_name, R.string.role_freimaurer_desc, Team.DORF, Alignment.MENSCH, false, 40),
        Role("PRINZ", R.string.role_prinz_name, R.string.role_prinz_desc, Team.DORF, Alignment.MENSCH, false),
        Role("SCHLAEUFERER", R.string.role_schlaeuferer_name, R.string.role_schlaeuferer_desc, Team.DORF, Alignment.MENSCH, false),
        Role("HARTER_BURSCHE", R.string.role_harter_bursche_name, R.string.role_harter_bursche_desc, Team.DORF, Alignment.MENSCH, false),
        Role("AUSSAETZIGE", R.string.role_aussaetzige_name, R.string.role_aussaetzige_desc, Team.DORF, Alignment.MENSCH, false),
        Role("HOLDE_MAID", R.string.role_holde_maid_name, R.string.role_holde_maid_desc, Team.DORF, Alignment.MENSCH, false),
        Role("MAERTYRERIN", R.string.role_maertyrerin_name, R.string.role_maertyrerin_desc, Team.DORF, Alignment.MENSCH, false),
        Role("BLOODY_MARY", R.string.role_bloody_mary_name, R.string.role_bloody_mary_desc, Team.DORF, Alignment.MENSCH, false, 280),
        Role("LYKANTHROP", R.string.role_lykanthrop_name, R.string.role_lykanthrop_desc, Team.DORF, Alignment.MONSTER, false),
        Role("FRANKS_MONSTER", R.string.role_franks_monster_name, R.string.role_franks_monster_desc, Team.DORF, Alignment.MONSTER, false),
        Role("SEHERLEHRLING", R.string.role_seherlehrling_name, R.string.role_seherlehrling_desc, Team.DORF, Alignment.MENSCH, false),
        Role("DR_BOOM", R.string.role_dr_boom_name, R.string.role_dr_boom_desc, Team.DORF, Alignment.MENSCH, false),
        Role("JAEGER", R.string.role_jaeger_name, R.string.role_jaeger_desc, Team.DORF, Alignment.MENSCH, false),
        Role("ROTKAEPPCHEN", R.string.role_rotkaeppchen_name, R.string.role_rotkaeppchen_desc, Team.DORF, Alignment.MENSCH, false),
        Role("ROTKAPPE", R.string.role_rotkappe_name, R.string.role_rotkappe_desc, Team.DORF, Alignment.MENSCH, false),
        Role("DIKTATOR", R.string.role_diktator_name, R.string.role_diktator_desc, Team.DORF, Alignment.MENSCH, false),
        Role("IDIOT", R.string.role_idiot_name, R.string.role_idiot_desc, Team.DORF, Alignment.MENSCH, false),
        Role("PAZIFISTIN", R.string.role_pazifistin_name, R.string.role_pazifistin_desc, Team.DORF, Alignment.MENSCH, false),

        // TEAM WERWÖLFE
        Role("WERWOLF", R.string.role_werwolf_name, R.string.role_werwolf_desc, Team.WERWOELF, Alignment.MONSTER, true, 90),
        Role("WERWOLFSJUNGE", R.string.role_werwolfsjunge_name, R.string.role_werwolfsjunge_desc, Team.WERWOELF, Alignment.MONSTER, true, 90),
        Role("WOLFGANG", R.string.role_wolfgang_name, R.string.role_wolfgang_desc, Team.WERWOELF, Alignment.MENSCH, true, 90),
        Role("EINSAMER_WOLF", R.string.role_einsamer_wolf_name, R.string.role_einsamer_wolf_desc, Team.WERWOELF, Alignment.MONSTER, true, 90),
        Role("URWOLF", R.string.role_urwolf_name, R.string.role_urwolf_desc, Team.WERWOELF, Alignment.MONSTER, true, 110),
        Role("TRAUMWOLF", R.string.role_traumwolf_name, R.string.role_traumwolf_desc, Team.WERWOELF, Alignment.MONSTER, false, 90),
        Role("GUENSTLING", R.string.role_guenstling_name, R.string.role_guenstling_desc, Team.WERWOELF, Alignment.MENSCH, false, 100),
        Role("ZAUBERMEISTERIN", R.string.role_zaubermeisterin_name, R.string.role_zaubermeisterin_desc, Team.WERWOELF, Alignment.MENSCH, true, 120),

        // TEAM VAMPIRE
        Role("VAMPIR", R.string.role_vampir_name, R.string.role_vampir_desc, Team.VAMPIRE, Alignment.MONSTER, true, 130),
        Role("CLAUDIA", R.string.role_claudia_name, R.string.role_claudia_desc, Team.VAMPIRE, Alignment.MONSTER, true, 130),
        Role("CLAIRE", R.string.role_claire_name, R.string.role_claire_desc, Team.VAMPIRE, Alignment.MENSCH, true, 130),
        Role("GRAF_DRACULA", R.string.role_graf_dracula_name, R.string.role_graf_dracula_desc, Team.VAMPIRE, Alignment.MONSTER, true, 150),
        Role("NOSFERATU", R.string.role_nosferatu_name, R.string.role_nosferatu_desc, Team.VAMPIRE, Alignment.MONSTER, true, 130),
        Role("DORMIAN", R.string.role_dormian_name, R.string.role_dormian_desc, Team.VAMPIRE, Alignment.MONSTER, false, 130),
        Role("RENFIELD", R.string.role_renfield_name, R.string.role_renfield_desc, Team.VAMPIRE, Alignment.MENSCH, false, 140),
        Role("VALENTINA", R.string.role_valentina_name, R.string.role_valentina_desc, Team.VAMPIRE, Alignment.MONSTER, true, 160),

        // SONSTIGE BÖSE
        Role("KULTFUEHRER", R.string.role_kultfuehrer_name, R.string.role_kultfuehrer_desc, Team.SONSTIGE, Alignment.MENSCH, true, 240),
        Role("LINKER_BLOB", R.string.role_linker_blob_name, R.string.role_linker_blob_desc, Team.SONSTIGE, Alignment.MONSTER, false),
        Role("RECHTER_BLOB", R.string.role_rechter_blob_name, R.string.role_rechter_blob_desc, Team.SONSTIGE, Alignment.MONSTER, false),
        Role("VIRUS", R.string.role_virus_name, R.string.role_virus_desc, Team.SONSTIGE, Alignment.MONSTER, true, 170),
        Role("GERBER", R.string.role_gerber_name, R.string.role_gerber_desc, Team.SONSTIGE, Alignment.MENSCH, false),
        Role("MASOCHIST", R.string.role_masochist_name, R.string.role_masochist_desc, Team.SONSTIGE, Alignment.MENSCH, false),
        Role("SCHWARZE_WITWE", R.string.role_schwarze_witwe_name, R.string.role_schwarze_witwe_desc, Team.SONSTIGE, Alignment.MENSCH, true, 30),
        Role("CASANOVA", R.string.role_casanova_name, R.string.role_casanova_desc, Team.SONSTIGE, Alignment.MENSCH, true, 240),

        // ITEMS (als Rollen für den Spielleiter)
        Role("AMULETT_SCHUTZ", R.string.role_amulett_schutz_name, R.string.role_amulett_schutz_desc, Team.SONSTIGE, Alignment.MENSCH, true, 60),
        Role("AMULETT_SCHMUTZ", R.string.role_amulett_schmutz_name, R.string.role_amulett_schmutz_desc, Team.SONSTIGE, Alignment.MENSCH, true, 70)
    )

    fun getRoleById(id: String): Role? = allRoles.find { it.id == id }
}
