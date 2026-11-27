package com.example.app_corpaliv_grupo12.data

import com.example.app_corpaliv_grupo12.data.remote.FeriadosApiService
import com.example.app_corpaliv_grupo12.data.remote.RetrofitClient
import java.time.LocalDate

data class Feriado(val fecha: String, val nombre: String)

class FeriadosRepository(
    private val api: FeriadosApiService = RetrofitClient.feriadosApi
) {
    suspend fun proximoFeriado(): Feriado? = runCatching {
        val year = LocalDate.now().year
        api.obtenerFeriados(year)
            .firstOrNull { LocalDate.parse(it.date) >= LocalDate.now() }
            ?.let { Feriado(it.date, it.localName) }
    }.getOrNull()
}