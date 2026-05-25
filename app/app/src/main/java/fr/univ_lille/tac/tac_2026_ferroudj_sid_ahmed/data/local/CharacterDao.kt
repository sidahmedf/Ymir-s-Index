package fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.domain.model.AoTCharacter
import kotlinx.coroutines.flow.Flow


@Dao
interface CharacterDao {

    @Query("SELECT * FROM characters")
    fun getAllCharacters(): Flow<List<AoTCharacter>>

    @Query("SELECT * FROM characters WHERE id = :id")
    suspend fun getCharacterById(id: Int): AoTCharacter?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCharacters(characters: List<AoTCharacter>)

    @Query("DELETE FROM characters")
    suspend fun deleteAllCharacters()

    @Query("SELECT * FROM characters WHERE isFavorite = 1")
    fun getFavoriteCharacters(): Flow<List<AoTCharacter>>

    // Nouveau : récupérer les IDs des personnages favoris
    @Query("SELECT id FROM characters WHERE isFavorite = 1")
    suspend fun getFavoriteIds(): List<Int>

    // Nouveau : mettre à jour le statut favori d'un personnage
    @Query("UPDATE characters SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun updateFavoriteStatus(id: Int, isFavorite: Boolean)

}