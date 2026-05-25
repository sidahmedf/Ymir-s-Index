package fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.domain.usecase

import fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.domain.model.AoTCharacter
import fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.domain.model.CharacterRepository

class GetCharacterByIdUseCase(private val repository: CharacterRepository) {

    suspend operator fun invoke(id: Int): AoTCharacter? {
        return repository.getCharacterById(id)
    }
}