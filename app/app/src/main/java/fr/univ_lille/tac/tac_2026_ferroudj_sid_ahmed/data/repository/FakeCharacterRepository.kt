package fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.data.repository

import fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.data.remote.Resource
import fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.domain.model.AoTCharacter
import fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.domain.model.CharacterRepository
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow


class FakeCharacterRepository : CharacterRepository {

    private val allCharacters = MutableStateFlow(
        listOf(
            // 1. ARMIN
            AoTCharacter(
                id = 1,
                name = "Armin Arlelt",
                img = "https://static.wikia.nocookie.net/shingekinokyojin/images/9/93/Armin_Arlelt_%28Anime%29_character_image.png/revision/latest/scale-to-width-down/350?cb=20210322005647",
                species = listOf("Human", "Intelligent Titan"),
                alias = listOf("Colossal Titan"),
                roles = listOf("Colossal Titans", "Scout Regiment Commanders"),
                gender = "Male",
                age = "19",
                height = "60 m (Colossal Titan form)",
                birthplace = "Shiganshina District",
                residence = "Wall Rose",
                status = "Alive",
                occupation = "Soldier"
            ),
            // 2. MIKASA
            AoTCharacter(
                id = 2,
                name = "Mikasa Ackermann",
                img = "https://static.wikia.nocookie.net/shingekinokyojin/images/4/4f/Mikasa_Ackermann_%28Anime%29_character_image.png/revision/latest/scale-to-width-down/350?cb=20210221220718",
                species = listOf("Human"),
                alias = emptyList(),
                roles = emptyList(),
                gender = "Female",
                age = "19",
                height = "unknown",
                birthplace = "Shiganshina District Outskirts? → Shiganshina District",
                residence = "Wall Rose",
                status = "Alive",
                occupation = "Soldier"
            ),
            // 3. JEAN
            AoTCharacter(
                id = 3,
                name = "Jean Kirschtein",
                img = "https://static.wikia.nocookie.net/shingekinokyojin/images/3/38/Jean_Kirschtein_%28Anime%29_character_image.png/revision/latest/scale-to-width-down/350?cb=20210207230042",
                species = listOf("Human"),
                alias = listOf("Horse face"),
                roles = emptyList(),
                gender = "Male",
                age = "19",
                height = "unknown",
                birthplace = "Trost District",
                residence = "Wall Rose",
                status = "Alive",
                occupation = "Soldier"
            ),
            // 4. CONNY
            AoTCharacter(
                id = 4,
                name = "Conny Springer",
                img = "https://static.wikia.nocookie.net/shingekinokyojin/images/3/37/Conny_Springer_%28Anime%29_character_image.png/revision/latest/scale-to-width-down/350?cb=20210211105306",
                species = listOf("Human"),
                alias = emptyList(),
                roles = emptyList(),
                gender = "Male",
                age = "19",
                height = "unknown",
                birthplace = "Ragako",
                residence = "Wall Rose",
                status = "Alive",
                occupation = "Soldier"
            ),
            // 5. LEVI
            AoTCharacter(
                id = 5,
                name = "Levi Ackermann",
                img = "https://static.wikia.nocookie.net/shingekinokyojin/images/b/b1/Levi_Ackermann_%28Anime%29_character_image.png/revision/latest/scale-to-width-down/350?cb=20230309145235",
                species = listOf("Human"),
                alias = listOf("Humanity's Strongest Soldier"),
                roles = emptyList(),
                gender = "Male",
                age = "30",
                height = "unknown",
                birthplace = "Underground",
                residence = "Wall Rose",
                status = "Alive",
                occupation = "Thug"
            )
        ))

    override  fun getCharacters(): Flow<List<AoTCharacter>> {
        return allCharacters.asStateFlow()    }

    override suspend fun getCharacterById(id: Int): AoTCharacter? {
        return allCharacters.value.find { it.id == id }
    }

    override suspend fun refreshCharacters() : Resource<Int> {
        // Rien à faire ici, car les données sont statiques
        return Resource.Success(1)
    }

    override suspend fun toggleFavorite(id: Int, isFavorite: Boolean) {
        val currentList = allCharacters.value.toMutableList()
        val index = currentList.indexOfFirst { it.id == id }

        if (index != -1) {
            val updatedChar = currentList[index].copy(isFavorite = isFavorite)
            currentList[index] = updatedChar

            allCharacters.value = currentList
        }
    }

    override suspend fun restoreFavorites(importedCharacters: List<AoTCharacter>) {
        // rien de tout
        return
    }

    override suspend fun clearAllData() {
        allCharacters.value = emptyList()

    }

}