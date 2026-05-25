package fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.data.remote

import fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.domain.model.AoTListResponse
import fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.domain.model.AoTCharacter
import retrofit2.http.GET
import retrofit2.http.Query // pour le paramètre "page"
import retrofit2.http.Path // pour le endpoint "characters/{id}"



interface AoTApi {

    // endpoint characters avec paramètre page
    @GET("characters")
    suspend fun getAllCharacters(@Query("page") page: Int): AoTListResponse

    // endpoint characters/{id} avec paramètre id
    @GET("characters/{id}")
    suspend fun getCharacterById(@Path("id") id: Int): AoTCharacter
}