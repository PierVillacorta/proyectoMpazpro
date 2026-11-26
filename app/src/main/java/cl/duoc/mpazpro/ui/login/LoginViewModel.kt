package cl.duoc.mpazpro.ui.login

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.mpazpro.data.remote.ApiResult
import cl.duoc.mpazpro.data.remote.Sesion
import cl.duoc.mpazpro.data.remote.dto.UsuarioDto
import cl.duoc.mpazpro.data.repository.AuthRepository
import kotlinx.coroutines.launch

class LoginViewModel(private val repo: AuthRepository = AuthRepository()) : ViewModel() {

    var nombre by mutableStateOf("")
    var clave by mutableStateOf("")
    var error by mutableStateOf<String?>(null)
    var cargando by mutableStateOf(false)

    fun iniciarSesion(onExito: (UsuarioDto) -> Unit) {
        if (nombre.isBlank() || clave.isBlank()) {
            error = "Completa usuario y contraseña"
            return
        }
        viewModelScope.launch {
            cargando = true
            when (val resultado = repo.login(nombre.trim(), clave)) {
                is ApiResult.Exito -> {
                    Sesion.iniciar(resultado.datos.token, resultado.datos.usuario)
                    error = null
                    onExito(resultado.datos.usuario)
                }
                is ApiResult.Fallo -> error = resultado.mensaje
            }
            cargando = false
        }
    }
}