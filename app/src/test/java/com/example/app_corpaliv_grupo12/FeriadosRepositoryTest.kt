package com.example.app_corpaliv_grupo12

import com.example.app_corpaliv_grupo12.data.FeriadosRepository
import com.example.app_corpaliv_grupo12.data.remote.FeriadoDto
import com.example.app_corpaliv_grupo12.data.remote.FeriadosApiService
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class FeriadosRepositoryTest {

    private val api: FeriadosApiService = mockk()

    @Test
    fun `proximoFeriado filtra fechas pasadas y retorna el siguiente feriado`() = runTest {
        val hoy = LocalDate.now()
        val pasado = hoy.minusDays(10).toString()
        val futuro = hoy.plusDays(5).toString()

        coEvery { api.obtenerFeriados(hoy.year) } returns listOf(
            FeriadoDto(pasado, "Feriado Pasado"),
            FeriadoDto(futuro, "Próximo Feriado")
        )

        val repository = FeriadosRepository(api)
        val feriado = repository.proximoFeriado()

        assertNotNull(feriado)
        assertEquals(futuro, feriado?.fecha)
        assertEquals("Próximo Feriado", feriado?.nombre)
    }

    @Test
    fun `proximoFeriado retorna null si la API falla`() = runTest {
        coEvery { api.obtenerFeriados(any()) } throws RuntimeException("Sin internet")

        val repository = FeriadosRepository(api)
        val feriado = repository.proximoFeriado()

        assertNull(feriado)
    }
}