package fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.domain.usecase

import fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.domain.model.AoTCharacter
import fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.domain.model.CharacterRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map


class GetCharactersUseCase(private val repository: CharacterRepository) {

     operator fun invoke(): Flow<List<AoTCharacter>> {
         // Logic métier ici : trier les personnages par nom
         return repository.getCharacters().map { characters ->
             characters.sortedBy { it.name }
         }
     }
}