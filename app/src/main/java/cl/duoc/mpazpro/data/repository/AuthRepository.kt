package cl.duoc.mpazpro.data.repository

import cl.duoc.mpazpro.data.remote.ApiClient
import cl.duoc.mpazpro.data.remote.ApiResult
import cl.duoc.mpazpro.data.remote.AuthApi
import cl.duoc.mpazpro.data.remote.dto.LoginRequest
import cl.duoc.mpazpro.data.remote.dto.LoginResponse
import cl.duoc.mpazpro.data.remote.dto.RegistroRequest
import cl.duoc.mpazpro.data.remote.dto.UsuarioDto
import cl.duoc.mpazpro.data.remote.llamarApi

class AuthRepository(private val api: AuthApi = ApiClient.auth) {

    suspend fun login(nombre: String, clave: String): ApiResult<LoginResponse> =
        llamarApi { api.login(LoginRequest(nombre, clave)) }

    suspend fun registrar(nombre: String, clave: String, curso: String): ApiResult<UsuarioDto> =
        llamarApi { api.registrar(RegistroRequest(nombre, clave, curso)) }
}