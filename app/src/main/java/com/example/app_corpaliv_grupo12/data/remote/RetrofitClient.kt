package com.example.app_corpaliv_grupo12.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    // Usamos localhost con adb reverse para evitar bloqueos del Firewall de Windows en 10.0.2.2
    private const val BASE_URL_ALBA = "http://localhost:8081/"
    private const val BASE_URL_FERIADOS = "https://date.nager.at/"

    val albaApi: AlbaApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL_ALBA)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(AlbaApiService::class.java)
    }

    val feriadosApi: FeriadosApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL_FERIADOS)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(FeriadosApiService::class.java)
    }
}