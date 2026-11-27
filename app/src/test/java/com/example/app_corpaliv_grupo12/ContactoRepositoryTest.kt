package com.example.app_corpaliv_grupo12

import com.example.app_corpaliv_grupo12.data.ContactoDonadorDao
import com.example.app_corpaliv_grupo12.data.ContactoRepository
import com.example.app_corpaliv_grupo12.data.remote.AlbaApiService
import com.example.app_corpaliv_grupo12.data.remote.ContactoDto
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response

class ContactoRepositoryTest {

    private val dao: ContactoDonadorDao = mockk {
        every { observarContactos() } returns flowOf(emptyList())
        coEvery { insertar(any()) } just Runs
    }
    private val api: AlbaApiService = mockk()

    @Test
    fun `registrar guarda localmente y retorna true cuando el servidor responde 201`() = runTest {
        coEvery { api.crearContacto(any()) } returns Response.success(
            201,
            ContactoDto("1", "Ana Pérez", "ana@test.cl", "+56912345678")
        )
        val repository = ContactoRepository(dao, api)

        val resultado = repository.registrar("Ana Pérez", "ana@test.cl", "+56912345678")

        assertTrue(resultado)
        coVerify(exactly = 1) { dao.insertar(any()) }
        coVerify(exactly = 1) { api.crearContacto(any()) }
    }

    @Test
    fun `registrar guarda localmente pero retorna false si falla la conexion`() = runTest {
        coEvery { api.crearContacto(any()) } returns Response.error(500, mockk(relaxed = true))
        val repository = ContactoRepository(dao, api)

        val resultado = repository.registrar("Ana Pérez", "ana@test.cl", "+56912345678")

        assertFalse(resultado)
        coVerify(exactly = 1) { dao.insertar(any()) }
    }
}