package fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.data.repository

import fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.data.remote.RetrofitInstance
import fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.domain.model.AoTCharacter
import fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.domain.model.CharacterRepository
import fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.data.local.CharacterDao
import fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.data.remote.Resource
import fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.data.remote.ErrorType
import kotlinx.coroutines.flow.Flow
import java.net.SocketTimeoutException
import retrofit2.HttpException
import java.io.IOException

class NetworkCharacterRepository(private val dao: CharacterDao) : CharacterRepository {

    override fun getCharacters(): Flow<List<AoTCharacter>> {
        return dao.getAllCharacters()

    }
    /*
    // 1. Choisir une page au hasard parmi les 11 pages
    val randomPage = (1..11).random()
    val response = RetrofitInstance.api.getAllCharacters(page = randomPage)


    //return response.results
    */

    // 2. Tout récupérer en une seule fois

    // Nouveau : mettre à jour la base de données + trigger mise à jour Flow dans ViewModel
    override suspend fun toggleFavorite(id: Int, isFavorite: Boolean) {
        dao.updateFavoriteStatus(id, isFavorite)
    }

    override suspend fun refreshCharacters(): Resource<Int> {
        val allCharacters = mutableListOf<AoTCharacter>()
        var lastException: Exception? = null




        for (page in 1..11) {
            try {
                val response = RetrofitInstance.api.getAllCharacters(page = page)
                allCharacters.addAll(response.results)
            } catch (e: Exception) {
                e.printStackTrace()
                lastException = e
                break
            }
        }

        // mettre à jour la base de données + trigger mise à jour Flow dans ViewModel
        if (allCharacters.isNotEmpty()) {

            val favoriteIds = dao.getFavoriteIds()

            val charactersToInsert = allCharacters.map { apiChar ->
                if (favoriteIds.contains(apiChar.id)) {
                    apiChar.copy(isFavorite = true)
                } else {
                    apiChar
                }
            }


            dao.insertCharacters(charactersToInsert)

            return Resource.Success(allCharacters.size)
        }

        if (lastException != null) {
            val type = when (lastException) {
                is SocketTimeoutException -> ErrorType.TIMEOUT
                is IOException -> ErrorType.NETWORK
                is HttpException -> ErrorType.API_ERROR
                else -> ErrorType.UNKNOWN
            }

            val msg = when (type) {
                ErrorType.TIMEOUT -> "Server took too long."
                ErrorType.NETWORK -> "Check your internet connection."
                ErrorType.API_ERROR -> "Server Error."
                else -> lastException.localizedMessage ?: "Unknown error"
            }

            return Resource.Error(message = msg, errorType = type)
        }
        return Resource.Success(0)
    }


    override suspend fun getCharacterById(id: Int): AoTCharacter? {

        val localCharacter = dao.getCharacterById(id)
        if (localCharacter != null) {
            return localCharacter
        }

        return try {
            RetrofitInstance.api.getCharacterById(id)
        } catch (e: Exception) {
            e.printStackTrace()
            null // retourer null si erreur

        }
    }

    override suspend fun restoreFavorites(importedCharacters: List<AoTCharacter>) {
        if (importedCharacters.isEmpty()) return

        // marquer les items comme favoris (pas encore dans la DB)
        val favorites = importedCharacters.map { it.copy(isFavorite = true) }

        // Insérer les favoris dans la DB
        // Cela va mettre à jour les données existantes avec les nouvelles données (si elles existent)
        dao.insertCharacters(favorites)
    }

    override suspend fun clearAllData() {
        dao.deleteAllCharacters()
    }


}