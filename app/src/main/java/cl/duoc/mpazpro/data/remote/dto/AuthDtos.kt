package cl.duoc.mpazpro.data.remote.dto

import cl.duoc.mpazpro.data.local.enums.Rol
import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(val nombre: String, val clave: String)

@Serializable
data class RegistroRequest(val nombre: String, val clave: String, val curso: String)

@Serializable
data class UsuarioDto(val id: Int, val nombre: String, val rol: Rol, val curso: String)

@Serializable
data class LoginResponse(val token: String, val usuario: UsuarioDto)

@Serializable
data class ErrorApi(val message: String? = null, val detail: String? = null)