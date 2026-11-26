package cl.duoc.mpazpro.data.remote

import cl.duoc.mpazpro.data.remote.dto.*
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {

    @POST("api/auth/login")
    suspend fun login(@Body req: LoginRequest): LoginResponse

    @POST("api/auth/registro")
    suspend fun registrar(@Body req: RegistroRequest): UsuarioDto
}