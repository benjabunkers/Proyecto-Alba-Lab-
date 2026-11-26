package com.example.app_corpaliv_grupo12.domain

data class ContactErrors(val nombre: String? = null, val correo: String? = null, val telefono: String? = null)

fun interface ContactRegistrationGateway {
    suspend fun registrar(nombre: String, correo: String, telefono: String): Boolean
}

/** Reglas de negocio para validar y registrar una solicitud de contacto. */
class RegistrarContactoUseCase(private val contactoRepository: ContactRegistrationGateway) {
    fun validar(nombreRaw: String, correoRaw: String, telefonoRaw: String): ContactErrors {
        val nombre = nombreRaw.trim().replace(Regex("\\s+"), " ")
        val correo = correoRaw.trim()
        val telefono = telefonoRaw.trim()
        return validarNormalizado(nombre, correo, telefono)
    }

    suspend fun registrar(nombreRaw: String, correoRaw: String, telefonoRaw: String): Boolean {
        val nombre = nombreRaw.trim().replace(Regex("\\s+"), " ")
        val correo = correoRaw.trim()
        val telefono = telefonoRaw.trim()
        return contactoRepository.registrar(nombre, correo, telefono)
    }

    private fun validarNormalizado(nombre: String, correo: String, telefono: String) = ContactErrors(
        nombre = if (!nombre.matches(Regex("^[\\p{L}][\\p{L} .'-]{1,59}$"))) "Ingresa tu nombre completo" else null,
        correo = if (!correo.matches(Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"))) "Ingresa un correo válido" else null,
        telefono = if (!telefono.matches(Regex("^\\+?[0-9][0-9 ()-]{6,18}$")) || telefono.count(Char::isDigit) !in 8..15) "Ingresa un teléfono válido" else null
    )
}
