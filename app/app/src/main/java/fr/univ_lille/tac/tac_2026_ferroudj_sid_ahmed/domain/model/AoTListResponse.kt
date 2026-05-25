package fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.domain.model

import com.squareup.moshi.Json

data class AoTListResponse(
    //Dire à moshi que "results" correspond à "results" dans le JSON
    @Json(name = "results")
    val results: List<AoTCharacter>
)