package com.example.app_corpaliv_grupo12

import com.example.app_corpaliv_grupo12.domain.RegistrarContactoUseCase
import com.example.app_corpaliv_grupo12.domain.ContactRegistrationGateway
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ContactValidatorTest {
    private val validator = RegistrarContactoUseCase(ContactRegistrationGateway { _, _, _ -> true })

    @Test fun aceptaDatosValidosYNormalizaEspacios() {
        assertEquals(null, validator.validar("  Ana   Pérez ", "ana@example.cl", "+56 9 1234 5678").nombre)
        val errors = validator.validar("Ana Pérez", "ana@example.cl", "+56 9 1234 5678")
        assertNull(errors.nombre)
        assertNull(errors.correo)
        assertNull(errors.telefono)
    }

    @Test fun rechazaCorreoYTelefonoInvalidos() {
        val errors = validator.validar("Ana Pérez", "correo-invalido", "123")
        assertNull(errors.nombre)
        assertEquals("Ingresa un correo válido", errors.correo)
        assertEquals("Ingresa un teléfono válido", errors.telefono)
    }

    @Test fun rechazaNombreVacio() {
        assertEquals("Ingresa tu nombre completo", validator.validar("", "ana@example.cl", "+56912345678").nombre)
    }
}
