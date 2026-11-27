package com.example.app_corpaliv_grupo12.data.remote

import retrofit2.http.GET
import retrofit2.http.Path

data class FeriadoDto(
    val date: String,
    val localName: String
)

interface FeriadosApiService {
    @GET("api/v3/PublicHolidays/{year}/CL")
    suspend fun obtenerFeriados(@Path("year") year: Int): List<FeriadoDto>
}
