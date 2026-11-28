package cl.duoc.mpazpro.data.remote

import cl.duoc.mpazpro.data.remote.dto.*
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Path

interface UtpApi {

    @GET("api/utp/objetivos")
    suspend fun objetivos(): List<RevisionDto>

    @PUT("api/utp/objetivos/{id}/estado")
    suspend fun cambiarEstado(
        @Path("id") id: Int,
        @Body req: CambioEstadoRequest
    ): ObjetivoDto
}
