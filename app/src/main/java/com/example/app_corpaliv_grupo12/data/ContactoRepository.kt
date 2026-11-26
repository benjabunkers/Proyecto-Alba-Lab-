package com.example.app_corpaliv_grupo12.data

import android.util.Log
import com.example.app_corpaliv_grupo12.model.ContactoDonador
import com.example.app_corpaliv_grupo12.domain.ContactRegistrationGateway
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

/** Coordina persistencia local y sincronización remota de contactos. */
class ContactoRepository(
    private val contactoDao: ContactoDonadorDao,
    private val apiBaseUrl: String = "http://10.0.2.2:8081/api"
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

        return withContext(Dispatchers.IO) {
            runCatching {
                val connection = URL("$apiBaseUrl/contactos").openConnection() as HttpURLConnection
                try {
                    connection.requestMethod = "POST"
                    connection.connectTimeout = 5_000
                    connection.readTimeout = 5_000
                    connection.doOutput = true
                    connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                    val json = JSONObject()
                        .put("id", contacto.id)
                        .put("nombre", nombre)
                        .put("correo", correo)
                        .put("telefono", telefono)
                    connection.outputStream.use { it.write(json.toString().toByteArray(Charsets.UTF_8)) }
                    connection.responseCode in 200..299
                } finally {
                    connection.disconnect()
                }
            }.onFailure { Log.e("AlbaApi", "No se pudo enviar el contacto a $apiBaseUrl/contactos", it) }
                .getOrDefault(false)
        }
    }

    suspend fun actualizar(contacto: ContactoDonador) = contactoDao.actualizar(contacto)
}
