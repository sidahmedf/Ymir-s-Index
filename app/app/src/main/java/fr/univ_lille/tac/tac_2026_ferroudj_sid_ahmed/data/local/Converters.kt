package fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.data.local

import androidx.room.TypeConverter

class Converters {
    // Convertir une List<String> en String pour la stocker dans la DB
    @TypeConverter
    fun fromList(list: List<String>?): String {
        return list?.joinToString(",") ?: ""
    }

    // Convertir une String en List<String> pour la lire de la DB
    @TypeConverter
    fun toList(data: String?): List<String> {
        return if (data.isNullOrEmpty()) {
            emptyList()
        } else {
            data.split(",").map { it.trim() }
        }
    }
}