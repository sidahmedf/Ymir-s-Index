package fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.ui.list

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.data.repository.NetworkCharacterRepository
import fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.domain.model.AoTCharacter
import fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.domain.usecase.GetCharacterByIdUseCase
import kotlinx.coroutines.launch
import androidx.lifecycle.ViewModelProvider
import fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.domain.model.CharacterRepository

class CharacterDetailViewModel(
    private val getCharacterByIdUseCase: GetCharacterByIdUseCase,
    private val repository: CharacterRepository
) : ViewModel() {

    // privé et mutable
    private val _character = mutableStateOf<AoTCharacter?>(null)
    // public et non mutable
    val character : State<AoTCharacter?> = _character


    init {
        // rien à initier pour le moement
    }

    fun toggleFavorite() {
        val currentChar = _character.value ?: return
        val newStatus = !currentChar.isFavorite

        viewModelScope.launch {
            // Mettre à jour la base de données
            repository.toggleFavorite(currentChar.id, newStatus)

            // Mettre à jour l'état local
            _character.value = currentChar.copy(isFavorite = newStatus)
        }
    }

    fun loadCharacterDetail(id:Int) {
        viewModelScope.launch {
            _character.value = null
            var result = getCharacterByIdUseCase(id)
            _character.value = result

        }
    }

    class Factory(private val useCase: GetCharacterByIdUseCase, private val repository: CharacterRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CharacterDetailViewModel(useCase, repository) as T
        }
    }
}