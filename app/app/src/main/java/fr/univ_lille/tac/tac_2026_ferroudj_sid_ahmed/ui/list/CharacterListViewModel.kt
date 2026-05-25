package fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.ui.list

import android.content.ContentResolver
import android.net.Uri
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.data.repository.NetworkCharacterRepository
import fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.domain.model.AoTCharacter
import fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.domain.usecase.GetCharactersUseCase
import fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.domain.usecase.GetCharacterByIdUseCase
import kotlinx.coroutines.launch
import fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.domain.model.CharacterRepository
import android.util.Log
import kotlinx.coroutines.delay
import androidx.compose.runtime.derivedStateOf
import fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.data.local.JsonParser
import fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.data.local.PreferencesManager
import fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.data.remote.ConnectivityObserver
import fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.data.remote.ConnectivityStatus
import fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.data.remote.ErrorType
import fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.data.remote.Resource
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext


class CharacterListViewModel(
    private val repository: CharacterRepository,
    private val preferencesManager: PreferencesManager,
    private val connectivityObserver: ConnectivityObserver

) : ViewModel() {

    // privé et mutable : modification possible mais pas l'extérieur de la classe
    private val _characters = mutableStateOf<List<AoTCharacter>>(emptyList())
    private val _searchText = mutableStateOf("")

    private val _sortOrder = mutableStateOf(SortOrder.DEFAULT)
    private val _errorMessage = mutableStateOf<String?>(null)

    private val _isLoading = mutableStateOf(false)

    // public et immutable : ne peut pas être modifié depuis l'extérieur de la classe
    // juste un pointeur sur la liste qui est stockée dans la variable privée

    val searchText: State<String> = _searchText

    val characters: State<List<AoTCharacter>> = derivedStateOf {
        val query = _searchText.value
        val sourceList = _characters.value
        val order = _sortOrder.value



        val filteredList = if (query.isBlank()) {
            sourceList // si pas de filtre, on renvoie tout

        } else {
            // filtrer la liste
            sourceList.filter { character ->
                character.name.contains(query, ignoreCase = true) ||
                        character.alias.any { it.contains(query, ignoreCase = true) }
            }
        }

        when (order) {
            SortOrder.NAME_ASC -> filteredList.sortedBy { it.name }
            SortOrder.NAME_DESC -> filteredList.sortedByDescending { it.name }
            SortOrder.DEFAULT -> filteredList.sortedBy { it.id }
        }


    }

    val isLoading: State<Boolean> = _isLoading
    val errorMessage: State<String?> = _errorMessage


    val networkStatus = connectivityObserver.observe()
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            ConnectivityStatus.Unavailable
        )


    // instanciation des dépendances
    private val getCharactersUseCase = GetCharactersUseCase(repository) // pour logger l'appel à l'endpoint all !
    private val getCharacterByIdUseCase = GetCharacterByIdUseCase(repository) // pour logger l'appel à l'endpoint item !

    init {
        loadTitans()

        viewModelScope.launch {
            preferencesManager.sortOrderFlow.collectLatest { savedOrder ->
                _sortOrder.value = savedOrder // mettre à jour l'état avec la valeur récupérée(disque)
            }
        }

        viewModelScope.launch {
            networkStatus.collect { status ->
                if (status == ConnectivityStatus.Available) {
                    refreshTitans() // Mettre à jour les données si la connexion est active
                }
            }
        }
    }

    //
    private fun loadTitans() {

        Log.d("ViewModelTest", "🐣 Un nouveau viewmodel est né. ID: ${this.hashCode()}")

        // coroutine
        viewModelScope.launch {
            getCharactersUseCase().collect { characters ->
                _characters.value = characters
            }
        }
        // refresh les données
        refreshTitans()
    }

    // Nouveau : permettre à mon viewmodel de modifier l'état de favori (db)
    fun toggleFavorite(character: AoTCharacter) {
        viewModelScope.launch {
            // Mettre à jour la base de données
            repository.toggleFavorite(character.id, !character.isFavorite)
        }
    }

    fun onSortOrderChange(newOrder: SortOrder) {
        viewModelScope.launch {
            preferencesManager.saveSortOrder(newOrder) // enregistrer dans le disque

        }
    }

    fun onSearchTextChange(text: String) {
        _searchText.value = text
    }

    val favoriteCharacters: State<List<AoTCharacter>>  = derivedStateOf {

        val rawFavorites = _characters.value.filter { it.isFavorite }

        val order = _sortOrder.value

        val query = _searchText.value

        val filteredFavorites = if (query.isBlank()) {
            rawFavorites
        } else {
            rawFavorites.filter { character ->
                character.name.contains(query, ignoreCase = true) ||
                        character.alias.any { it.contains(query, ignoreCase = true) }
            }
        }


        when (order) {
            SortOrder.NAME_ASC -> filteredFavorites.sortedBy { it.name }
            SortOrder.DEFAULT ->   filteredFavorites.sortedBy { it.id }
            SortOrder.NAME_DESC -> filteredFavorites.sortedByDescending { it.name }
        }

    }

    private fun refreshTitans() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null // Effacer les erreurs précédents

            val startTime = System.currentTimeMillis()

            var result = repository.refreshCharacters() // désromais une res

            val duration = System.currentTimeMillis() - startTime

            when (result) {

                is Resource.Success -> {
                    if (result.data != null && result.data > 0) {
                        _errorMessage.value = "Success: Loaded ${result.data} Characters in ${duration}ms"
                    } else {
                        _errorMessage.value = "Success: No new characters"
                    }
                }
                is Resource.Error -> {
                    val advice = when(result.errorType) {
                        ErrorType.NETWORK -> " (Try turning on Wi-Fi)"
                        ErrorType.TIMEOUT -> " (Retry later)"
                        else -> ""
                    }
                    _errorMessage.value = "${result.message}$advice"
                }
                is Resource.Loading -> {

                }

            }
            _isLoading.value = false
        }

    }

    fun clearError() {
        _errorMessage.value = null
    }


    // Fonction pour récupérer le nom du personnage depuis l'API
    suspend fun fetchCharacterNameFromApi(id: Int): String {
        return try {
            val character = getCharacterByIdUseCase(id)
            "API Says: ${character?.name}" // Success!
        } catch (e: Exception) {
            "Error: Could not fetch name" // Failure
        }
    }

    // Pour l'import/export
    private val jsonParser = JsonParser()

    // Export: BDD -> JSON String -> Fichier
    fun exportFavorites(uri: Uri, contentResolver: ContentResolver) {
        viewModelScope.launch(Dispatchers.IO) { //
            try {
                // récupérer les favoris de l'état actuel
                val favorites = _characters.value.filter { it.isFavorite }

                // convertir en JSON
                val jsonString = jsonParser.toJson(favorites)

                // écrire dans le fichier
                contentResolver.openOutputStream(uri)?.use { outputStream ->
                    outputStream.write(jsonString.toByteArray())
                }


                // réussite
                withContext(Dispatchers.Main) {
                    _errorMessage.value = "Exported ${favorites.size} favorites successfully!"
                }

            // echec
            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    _errorMessage.value = "Export Failed: ${e.localizedMessage}"
                }
            }
        }
    }

    // Import : Ficher -> JSON String -> BDD
    fun importFavorites(uri: Uri, contentResolver: ContentResolver) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                // Lire le fichier
                val jsonString = contentResolver.openInputStream(uri)?.use { inputStream ->
                    inputStream.reader().readText()
                } ?: throw Exception("Could not read file")

                // Parser JSON en objet
                val importedList = jsonParser.fromJson(jsonString)

                if (importedList != null && importedList.isNotEmpty()) {
                    // Sauvegarder dans la base de données
                    repository.restoreFavorites(importedList)

                    // J'ai éssayé de lancer un refresh mais c'est pas nécessaire (+ c'est moche)
                    //refreshTitans()

                    // réussite
                    withContext(Dispatchers.Main) {
                        _errorMessage.value = "Imported ${importedList.size} favorites!"
                    }

                 // echec
                } else {
                    withContext(Dispatchers.Main) {
                        _errorMessage.value = "Import Failed: File is empty or invalid."
                    }
                }

            // echec
            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    _errorMessage.value = "Import Error: ${e.localizedMessage}"
                }
            }
        }
    }



    class Factory(
        private val repository: CharacterRepository,
        private val useCase: GetCharactersUseCase,
        private val preferencesManager: PreferencesManager,
        private val connectivityObserver: ConnectivityObserver
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(CharacterListViewModel::class.java)) {
                return CharacterListViewModel(repository, preferencesManager, connectivityObserver) as T
            }
            throw IllegalArgumentException("Unknown ViewModel")
        }
    }

    fun retryFethchData() {
        refreshTitans()
    }

    fun clearLocalDatabase() {
        viewModelScope.launch(Dispatchers.IO) {

            repository.clearAllData()

            withContext(Dispatchers.Main) {
                _errorMessage.value = "Local database has been cleared."
            }
        }
    }

}


enum class SortOrder {
    DEFAULT,
    NAME_ASC,
    NAME_DESC
}