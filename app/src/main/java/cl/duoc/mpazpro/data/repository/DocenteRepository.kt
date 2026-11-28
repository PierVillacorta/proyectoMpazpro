package cl.duoc.mpazpro.data.repository

import cl.duoc.mpazpro.data.model.Asignatura
import cl.duoc.mpazpro.data.remote.*
import cl.duoc.mpazpro.data.remote.dto.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class DocenteRepository(private val api: DocenteApi = ApiClient.docente) {

    suspend fun objetivos(): ApiResult<List<UnidadDocenteDto>> =
        llamarApi { api.objetivos() }

    suspend fun asignarObjetivo(id: Int, asignado: Boolean): ApiResult<AsignacionResponse> =
        llamarApi { api.asignarObjetivo(id, AsignacionRequest(asignado)) }

    suspend fun guardarIntentos(
        asignatura: Asignatura,
        unidad: String,
        maxPrueba: Int,
        maxActividad: Int
    ): ApiResult<IntentosDto> =
        llamarApi { api.guardarIntentos(asignatura.name, unidad, IntentosDto(maxPrueba, maxActividad)) }

    suspend fun desafios(): ApiResult<List<DesafioDocenteDto>> =
        llamarApi { api.desafios() }

    suspend fun asignarDesafio(id: Int, asignado: Boolean): ApiResult<AsignacionResponse> =
        llamarApi { api.asignarDesafio(id, AsignacionRequest(asignado)) }

    suspend fun informes(): ApiResult<List<InformeDto>> =
        llamarApi { api.informes() }

    suspend fun validarInforme(id: Int): ApiResult<InformeDto> =
        llamarApi { api.validarInforme(id) }

    suspend fun informePdf(id: Int): ApiResult<ByteArray> =
        llamarApi { withContext(Dispatchers.IO) { api.informePdf(id).use { it.bytes() } } }

    suspend fun crearObjetivo(req: CrearObjetivoRequest): ApiResult<ObjetivoDto> =
        llamarApi { api.crearObjetivo(req) }

    suspend fun misObjetivos(): ApiResult<List<ObjetivoDto>> =
        llamarApi { api.misObjetivos() }

    suspend fun enviarARevision(id: Int): ApiResult<ObjetivoDto> =
        llamarApi { api.enviarARevision(id) }
}
