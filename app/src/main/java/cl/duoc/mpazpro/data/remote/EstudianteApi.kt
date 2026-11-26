package cl.duoc.mpazpro.data.remote

import cl.duoc.mpazpro.data.remote.dto.UnidadResumenDto
import retrofit2.http.GET

interface EstudianteApi {

    @GET("api/estudiante/unidades")
    suspend fun unidades(): List<UnidadResumenDto>
}