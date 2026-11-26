package cl.duoc.mpazpro.data.remote

import cl.duoc.mpazpro.data.remote.dto.UsuarioDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object Sesion {

    private val _usuario = MutableStateFlow<UsuarioDto?>(null)
    val usuario: StateFlow<UsuarioDto?> = _usuario.asStateFlow()

    @Volatile
    var token: String? = null
        private set

    fun iniciar(token: String, usuario: UsuarioDto) {
        this.token = token
        _usuario.value = usuario
    }

    fun cerrar() {
        token = null
        _usuario.value = null
    }
}