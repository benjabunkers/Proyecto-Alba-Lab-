package com.example.app_corpaliv_grupo12.data

import android.util.Log
import com.example.app_corpaliv_grupo12.data.remote.AlbaApiService
import com.example.app_corpaliv_grupo12.data.remote.ContactoDto
import com.example.app_corpaliv_grupo12.data.remote.RetrofitClient
import com.example.app_corpaliv_grupo12.domain.ContactRegistrationGateway
import com.example.app_corpaliv_grupo12.model.ContactoDonador
import kotlinx.coroutines.flow.Flow
import java.util.UUID

/** Coordina persistencia local (Room) y sincronización remota (Retrofit). */
class ContactoRepository(
    private val contactoDao: ContactoDonadorDao,
    private val api: AlbaApiService = RetrofitClient.albaApi
) : ContactRegistrationGateway {
    val contactos: Flow<List<ContactoDonador>> = contactoDao.observarContactos()

    suspend fun limpiarContactosDemo() = contactoDao.limpiarContactosDemo()

    override suspend fun registrar(nombre: String, correo: String, telefono: String): Boolean {
        val contacto = ContactoDonador(
            id = UUID.randomUUID().toString(),
            nombre = nombre,
            correo = correo,
            telefono = telefono
        )
        contactoDao.insertar(contacto)

        return runCatching {
            val dto = ContactoDto(
                id = contacto.id,
                nombre = nombre,
                correo = correo,
                telefono = telefono
            )
            val response = api.crearContacto(dto)
            response.isSuccessful
        }.onFailure {
            Log.e("AlbaApi", "No se pudo enviar el contacto al microservicio", it)
        }.getOrDefault(false)
    }

    suspend fun actualizar(contacto: ContactoDonador) = contactoDao.actualizar(contacto)
}