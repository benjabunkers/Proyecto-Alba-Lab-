package com.example.app_corpaliv_grupo12.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

data class ContactoDto(
    val id: String,
    val nombre: String,
    val correo: String,
    val telefono: String
)

interface AlbaApiService {
    @GET("api/contactos")
    suspend fun listarContactos(): List<ContactoDto>

    @GET("api/contactos/{id}")
    suspend fun obtenerContacto(@Path("id") id: String): ContactoDto

    @POST("api/contactos")
    suspend fun crearContacto(@Body contacto: ContactoDto): Response<ContactoDto>
}