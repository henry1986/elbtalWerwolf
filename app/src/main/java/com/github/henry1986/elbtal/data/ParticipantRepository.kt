package com.github.henry1986.elbtal.data

import android.content.Context
import com.github.henry1986.elbtal.model.Player
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

class ParticipantRepository(private val context: Context) {
    private val fileName = "participants.json"
    private val file get() = File(context.filesDir, fileName)

    fun saveParticipants(participants: List<Player>) {
        try {
            val json = Json.encodeToString(participants)
            file.writeText(json)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun loadParticipants(): List<Player> {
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
