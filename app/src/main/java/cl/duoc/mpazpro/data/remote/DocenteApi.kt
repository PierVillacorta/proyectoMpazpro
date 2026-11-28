package cl.duoc.mpazpro.data.remote

import cl.duoc.mpazpro.data.remote.dto.*
import okhttp3.ResponseBody
import retrofit2.http.*

interface DocenteApi {

    // ----- objetivos e intentos
    @GET("api/docente/objetivos")
    suspend fun objetivos(): List<UnidadDocenteDto>

    @PUT("api/docente/objetivos/{id}/asignacion")
    suspend fun asignarObjetivo(
        @Path("id") id: Int,
        @Body req: AsignacionRequest
    ): AsignacionResponse

    @PUT("api/docente/unidades/{asignatura}/{unidad}/intentos")
    suspend fun guardarIntentos(
        @Path("asignatura") asignatura: String,
        @Path("unidad") unidad: String,
        @Body req: IntentosDto
    ): IntentosDto

    // ----- desafíos
    @GET("api/docente/desafios")
    suspend fun desafios(): List<DesafioDocenteDto>

    @PUT("api/docente/desafios/{id}/asignacion")
    suspend fun asignarDesafio(
        @Path("id") id: Int,
        @Body req: AsignacionRequest
    ): AsignacionResponse

    // ----- informes
    @GET("api/docente/informes")
    suspend fun informes(): List<InformeDto>

    @PUT("api/docente/informes/{id}/validacion")
    suspend fun validarInforme(@Path("id") id: Int): InformeDto

    @GET("api/docente/informes/{id}/pdf")
    suspend fun informePdf(@Path("id") id: Int): ResponseBody

    // ----- creación de objetivos
    @POST("api/docente/objetivos")
    suspend fun crearObjetivo(@Body req: CrearObjetivoRequest): ObjetivoDto

    @GET("api/docente/mis-objetivos")
    suspend fun misObjetivos(): List<ObjetivoDto>

    @POST("api/docente/objetivos/{id}/enviar-revision")
    suspend fun enviarARevision(@Path("id") id: Int): ObjetivoDto
}
