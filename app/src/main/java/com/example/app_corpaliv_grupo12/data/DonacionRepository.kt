package com.example.app_corpaliv_grupo12.data

import com.example.app_corpaliv_grupo12.model.Donacion
import kotlinx.coroutines.flow.Flow

/** Acceso a persistencia local de donaciones. */
class DonacionRepository(private val donacionDao: DonacionDao) {
    val donaciones: Flow<List<Donacion>> = donacionDao.observarDonaciones()

    suspend fun registrar(donacion: Donacion) = donacionDao.insertar(donacion)
}
