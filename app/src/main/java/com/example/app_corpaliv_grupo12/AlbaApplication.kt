package com.example.app_corpaliv_grupo12

import android.app.Application
import com.example.app_corpaliv_grupo12.data.ContactoRepository
import com.example.app_corpaliv_grupo12.data.DonacionDatabase
import com.example.app_corpaliv_grupo12.data.DonacionRepository
import com.example.app_corpaliv_grupo12.domain.RegistrarContactoUseCase

/** Composition root: construye las dependencias de datos y dominio una sola vez. */
class AlbaApplication : Application() {
    val container: AlbaContainer by lazy {
        val database = DonacionDatabase.get(this)
        val contactoRepository = ContactoRepository(database.contactoDonadorDao())
        AlbaContainer(
            donacionRepository = DonacionRepository(database.donacionDao()),
            contactoRepository = contactoRepository,
            registrarContacto = RegistrarContactoUseCase(contactoRepository)
        )
    }
}

data class AlbaContainer(
    val donacionRepository: DonacionRepository,
    val contactoRepository: ContactoRepository,
    val registrarContacto: RegistrarContactoUseCase
)
