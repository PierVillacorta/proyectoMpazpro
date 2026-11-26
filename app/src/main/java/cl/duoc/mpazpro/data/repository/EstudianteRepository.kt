package cl.duoc.mpazpro.data.repository

import cl.duoc.mpazpro.data.remote.*
import cl.duoc.mpazpro.data.remote.dto.UnidadResumenDto

class EstudianteRepository(private val api: EstudianteApi = ApiClient.estudiante) {

    suspend fun unidades(): ApiResult<List<UnidadResumenDto>> =
        llamarApi { api.unidades() }
}