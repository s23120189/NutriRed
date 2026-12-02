package com.example.nutrired.ui.login
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.nutrired.data.local.SessionManager
import com.example.nutrired.data.model.LoginUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
class LoginViewModel(application: Application) :
    AndroidViewModel(application) {
    private val sessionManager = SessionManager(application)
    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()
    init {
        // Al abrir la app: ¿había una sesión guardada?
        viewModelScope.launch {
            val saved = sessionManager.session.first()
            val rol = saved?.let { s -> Rol.entries.firstOrNull { it.name ==
                    s.second } }
            _uiState.update {
                if (saved != null && rol != null) {
                    it.copy(
                        usuario = saved.first,
                        rolSeleccionado = rol,
                        sesionIniciada = true,
                        cargandoSesion = false
                    )
                } else {
                    it.copy(cargandoSesion = false)
                }
            }
        }
    }
    fun cambiarUsuario(usuario: String) {
        _uiState.update { it.copy(usuario = usuario, mensaje = "") }
    }
    fun cambiarPassword(password: String) {
        _uiState.update { it.copy(password = password, mensaje = "") }
    }
    fun cambiarRol(rol: Rol) {
        _uiState.update { it.copy(rolSeleccionado = rol, mensaje = "") }
    }
    fun cambiarVisibilidadPassword() {
        _uiState.update { it.copy(mostrarPassword = !it.mostrarPassword) }
    }
    fun iniciarSesion() {
        val estado = _uiState.value
        val usuario = estado.usuario.trim()
        val password = estado.password
        if (usuario.isBlank() || password.isBlank()) {
            _uiState.update { it.copy(mensaje = "Completa todos los campos.")
            }
            return
        }
        // Credenciales TEMPORALES de prueba. Más adelante se validan contra la API.
        val accesoValido = when (estado.rolSeleccionado) {
            Rol.ADMIN -> usuario == "admin" && password == "admin123"
            Rol.RESPONSABLE -> usuario == "responsable" && password ==
                    "resp123"
            Rol.VOLUNTARIO -> usuario == "voluntario" && password == "vol123"
        }
        if (accesoValido) {
            viewModelScope.launch {
                sessionManager.save(usuario, estado.rolSeleccionado.name)
            }
            _uiState.update { it.copy(sesionIniciada = true, mensaje = "") }
        } else {
            _uiState.update { it.copy(mensaje = "Usuario, contraseña o rol incorrectos.") }
            }
        }
        fun cerrarSesion() {
            viewModelScope.launch { sessionManager.clear() }
            _uiState.value = LoginUiState(cargandoSesion = false)
        }
    }
    enum class Rol(val titulo: String) {
        ADMIN("Administrador"),
        RESPONSABLE("Responsable de inventario"),
        VOLUNTARIO("Voluntario")
    }