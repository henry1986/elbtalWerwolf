package com.github.henry1986.elbtal.data

import android.content.Context
import com.github.henry1986.elbtal.model.GameSet
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

class GameSetRepository(private val context: Context) {
    private val fileName = "game_sets.json"
    private val file get() = File(context.filesDir, fileName)

    fun saveSets(sets: List<GameSet>) {
        try {
            val json = Json.encodeToString(sets)
            file.writeText(json)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun loadSets(): List<GameSet> {
        return try {
            if (file.exists()) {
                val json = file.readText()
                Json.decodeFromString(json)
            } else {
                emptyList()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
}
