package fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity(tableName = "characters")
data class AoTCharacter(
    @PrimaryKey
    val id: Int,

    val name: String,
    val img: String?,
    val age: String = "Unknown",
    val status: String = "Unknown",
    val gender: String = "Unknown",
    val occupation: String = "Unknown",
    val height: String = "Unknown",
    val birthplace: String = "Unknown",
    val residence: String = "Unknown",

    val species: List<String> = emptyList(),
    val alias: List<String> = emptyList(),
    val roles: List<String> = emptyList(),

    // Nouvelle propriété pour le statut favori
    val isFavorite: Boolean = false
)