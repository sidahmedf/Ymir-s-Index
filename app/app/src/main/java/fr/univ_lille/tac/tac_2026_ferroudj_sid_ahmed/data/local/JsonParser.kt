package fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.data.local

import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.domain.model.AoTCharacter


class JsonParser {

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val listType = Types.newParameterizedType(List::class.java, AoTCharacter::class.java)
    private val adapter = moshi.adapter<List<AoTCharacter>>(listType)

    // Export : convertir la liste en String (JSON)
    fun toJson(characters: List<AoTCharacter>): String {
        return try {
            adapter.indent("  ").toJson(characters) // indent makes it readable (pretty print)
        } catch (e: Exception) {
            e.printStackTrace()
            ""
        }
    }

    // Import : Convertir le JSON en liste
    fun fromJson(json: String): List<AoTCharacter>? {
        return try {
            adapter.fromJson(json)
        } catch (e: Exception) {
            e.printStackTrace()
            null // retourner null si fichier vide ou mal formaté
        }
    }
}