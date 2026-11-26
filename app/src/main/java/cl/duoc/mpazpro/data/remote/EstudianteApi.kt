package cl.duoc.mpazpro.data.remote

import cl.duoc.mpazpro.data.remote.dto.*
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface EstudianteApi {

    @GET("api/estudiante/unidades")
    suspend fun unidades(): List<UnidadResumenDto>

    @GET("api/estudiante/unidades/{asignatura}/{unidad}")
    suspend fun detalle(
        @Path("asignatura") asignatura: String,
        @Path("unidad") unidad: String
    ): UnidadDetalleDto

    @POST("api/estudiante/actividades/{id}/respuesta")
    suspend fun responderActividad(
        @Path("id") id: Int,
        @Body req: RespuestaActividadRequest
    ): ResultadoActividadDto

    @GET("api/estudiante/unidades/{asignatura}/{unidad}/prueba")
    suspend fun prueba(
        @Path("asignatura") asignatura: String,
        @Path("unidad") unidad: String
    ): List<PreguntaEstudianteDto>

    @POST("api/estudiante/unidades/{asignatura}/{unidad}/prueba")
    suspend fun enviarPrueba(
        @Path("asignatura") asignatura: String,
        @Path("unidad") unidad: String,
        @Body req: EnvioPruebaRequest
    ): ResultadoPruebaDto

    @GET("api/estudiante/unidades/{asignatura}/{unidad}/intentos/{intento}")
    suspend fun resultado(
        @Path("asignatura") asignatura: String,
        @Path("unidad") unidad: String,
        @Path("intento") intento: Int
    ): ResultadoPruebaDto
}