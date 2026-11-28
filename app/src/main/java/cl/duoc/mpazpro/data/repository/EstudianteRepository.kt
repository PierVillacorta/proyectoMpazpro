package cl.duoc.mpazpro.data.repository

import cl.duoc.mpazpro.data.model.Asignatura
import cl.duoc.mpazpro.data.model.Opcion
import cl.duoc.mpazpro.data.remote.*
import cl.duoc.mpazpro.data.remote.dto.*


class EstudianteRepository(private val api: EstudianteApi = ApiClient.estudiante) {

    suspend fun unidades(): ApiResult<List<UnidadResumenDto>> =
        llamarApi { api.unidades() }

    suspend fun detalle(asignatura: Asignatura, unidad: String): ApiResult<UnidadDetalleDto> =
        llamarApi { api.detalle(asignatura.name, unidad) }

    suspend fun responderActividad(id: Int, opcion: Opcion): ApiResult<ResultadoActividadDto> =
        llamarApi { api.responderActividad(id, RespuestaActividadRequest(opcion)) }

    suspend fun prueba(asignatura: Asignatura, unidad: String): ApiResult<List<PreguntaEstudianteDto>> =
        llamarApi { api.prueba(asignatura.name, unidad) }

    suspend fun enviarPrueba(
        asignatura: Asignatura,
        unidad: String,
        respuestas: Map<Int, Opcion>
    ): ApiResult<ResultadoPruebaDto> =
        llamarApi {
            api.enviarPrueba(
                asignatura.name,
                unidad,
                EnvioPruebaRequest(respuestas.map { (preguntaId, opcion) -> RespuestaItem(preguntaId, opcion) })
            )
        }

    suspend fun resultado(asignatura: Asignatura, unidad: String, intento: Int): ApiResult<ResultadoPruebaDto> =
        llamarApi { api.resultado(asignatura.name, unidad, intento) }
}