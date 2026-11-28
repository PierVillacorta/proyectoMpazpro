package cl.duoc.mpazpro.data.repository

import cl.duoc.mpazpro.data.model.EstadoContenido
import cl.duoc.mpazpro.data.remote.*
import cl.duoc.mpazpro.data.remote.dto.*

class UtpRepository(private val api: UtpApi = ApiClient.utp) {

    suspend fun objetivos(): ApiResult<List<RevisionDto>> =
        llamarApi { api.objetivos() }

    suspend fun cambiarEstado(id: Int, estado: EstadoContenido): ApiResult<ObjetivoDto> =
        llamarApi { api.cambiarEstado(id, CambioEstadoRequest(estado)) }
}
