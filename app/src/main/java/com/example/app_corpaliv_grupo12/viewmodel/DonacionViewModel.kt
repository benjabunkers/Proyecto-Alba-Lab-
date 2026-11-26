package com.example.app_corpaliv_grupo12.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.app_corpaliv_grupo12.data.ContactoRepository
import com.example.app_corpaliv_grupo12.data.DonacionRepository
import com.example.app_corpaliv_grupo12.domain.ContactErrors
import com.example.app_corpaliv_grupo12.domain.RegistrarContactoUseCase
import com.example.app_corpaliv_grupo12.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class DonacionUiState(
    val role: UserRole? = null,
    val nombre: String = "",
    val correo: String = "",
    val campana: Campaign = sampleCampaigns.first(),
    val donaciones: List<Donacion> = emptyList(),
    val contactos: List<ContactoDonador> = emptyList(),
    val contactErrors: ContactErrors = ContactErrors(),
    val mensaje: String? = null
)

class DonacionViewModel(
    private val donacionRepository: DonacionRepository,
    private val contactoRepository: ContactoRepository,
    private val registrarContacto: RegistrarContactoUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(DonacionUiState())
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            contactoRepository.limpiarContactosDemo()
            launch { donacionRepository.donaciones.collect { _uiState.value = _uiState.value.copy(donaciones = it) } }
            launch { contactoRepository.contactos.collect { _uiState.value = _uiState.value.copy(contactos = it) } }
        }
    }

    fun iniciarSesion(correoSinFormato: String, clave: String): Boolean {
        val correo = correoSinFormato.trim()
        when {
            !correo.matches(Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) -> { avisar("Ingresa un correo válido"); return false }
            clave.length < 6 -> { avisar("La contraseña debe tener al menos 6 caracteres"); return false }
            else -> {
                val nombre = correo.substringBefore('@').replace('.', ' ').split(' ').joinToString(" ") { it.replaceFirstChar(Char::uppercase) }
                _uiState.value = _uiState.value.copy(role = UserRole.WORKER, nombre = nombre, correo = correo, mensaje = null)
                return true
            }
        }
    }

    fun cerrarSesion() { _uiState.value = _uiState.value.copy(role = null, nombre = "", correo = "", mensaje = null) }
    fun seleccionarCampana(campana: Campaign) { _uiState.value = _uiState.value.copy(campana = campana) }

    fun registrarContacto(nombreRaw: String, correoRaw: String, telefonoRaw: String): Boolean {
        val errores = registrarContacto.validar(nombreRaw, correoRaw, telefonoRaw)
        if (errores.nombre != null || errores.correo != null || errores.telefono != null) {
            _uiState.value = _uiState.value.copy(contactErrors = errores, mensaje = null)
            return false
        }
        _uiState.value = _uiState.value.copy(contactErrors = ContactErrors())
        viewModelScope.launch {
            val synced = registrarContacto.registrar(nombreRaw, correoRaw, telefonoRaw)
            avisar(if (synced) "Solicitud enviada al equipo" else "Guardado en este dispositivo; no se pudo conectar al servidor")
        }
        return true
    }

    fun limpiarErroresContacto() { _uiState.value = _uiState.value.copy(contactErrors = ContactErrors()) }

    fun donar(montoTexto: String) {
        val monto = montoTexto.toLongOrNull()
        if (monto == null || monto < 500) { avisar("La donación mínima es $500"); return }
        val campana = _uiState.value.campana
        val fecha = SimpleDateFormat("dd/MM/yyyy", Locale("es", "CL")).format(Date())
        viewModelScope.launch {
            donacionRepository.registrar(Donacion(campanaId = campana.id, campanaNombre = campana.title, monto = monto, fecha = fecha))
            avisar("¡Gracias por tu aporte!")
        }
    }

    fun actualizarContacto(contacto: ContactoDonador, estado: ContactStatus, observacion: String) {
        viewModelScope.launch {
            contactoRepository.actualizar(contacto.copy(estado = estado.name, observacion = observacion.trim()))
            avisar("Seguimiento actualizado")
        }
    }

    fun limpiarMensaje() { _uiState.value = _uiState.value.copy(mensaje = null) }
    private fun avisar(mensaje: String) { _uiState.value = _uiState.value.copy(mensaje = mensaje) }
}

class DonacionViewModelFactory(
    private val donacionRepository: DonacionRepository,
    private val contactoRepository: ContactoRepository,
    private val registrarContacto: RegistrarContactoUseCase
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
        DonacionViewModel(donacionRepository, contactoRepository, registrarContacto) as T
}



