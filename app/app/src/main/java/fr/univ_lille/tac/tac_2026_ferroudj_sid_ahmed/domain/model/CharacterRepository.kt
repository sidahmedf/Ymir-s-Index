package fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.domain.model

import fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.data.remote.Resource
import kotlinx.coroutines.flow.Flow
interface CharacterRepository {
    // The Contract: "Whoever implements this MUST provide a way to get a list of characters"
    // I am doing this to be able to test with an implemenation of a fake repo
    fun getCharacters(): Flow<List<AoTCharacter>> // désormais un Flow (pas besoin de suspend)

    suspend fun getCharacterById(id: Int): AoTCharacter?

    suspend fun refreshCharacters() : Resource<Int>

    suspend fun toggleFavorite(id: Int, isFavorite: Boolean)

    suspend fun restoreFavorites(importedCharacters: List<AoTCharacter>) // pour la fonctionnalité import / export favoris

    // pour l'écran about : pour donner la possiblité de suppérimer les données
    suspend fun clearAllData()

}