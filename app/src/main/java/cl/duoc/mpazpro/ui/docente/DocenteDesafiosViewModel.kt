package cl.duoc.mpazpro.ui.docente

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.mpazpro.data.remote.ApiResult
import cl.duoc.mpazpro.data.remote.dto.DesafioDocenteDto
import cl.duoc.mpazpro.data.remote.dto.ObjetivoDto
import cl.duoc.mpazpro.data.repository.DocenteRepository
import kotlinx.coroutines.launch

data class DesafioUi(val desafio: DesafioDocenteDto, val objetivo: ObjetivoDto?)

class DocenteDesafiosViewModel(
    private val repo: DocenteRepository = DocenteRepository()
) : ViewModel() {

    var desafios by mutableStateOf<List<DesafioUi>>(emptyList())
        private set
    var cargando by mutableStateOf(true)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var errorAccion by mutableStateOf<String?>(null)
        private set

    fun cargar() {
        viewModelScope.launch {
            if (desafios.isEmpty()) cargando = true
            error = null
            when (val r = repo.desafios()) {
                is ApiResult.Exito -> {
                    // El desafío solo trae el id del OA; el detalle sale de la lista de objetivos.
                    val oas = (repo.objetivos() as? ApiResult.Exito)?.datos
                        ?.flatMap { it.objetivos }
                        ?.associate { it.objetivo.id to it.objetivo }
                        ?: emptyMap()
                    desafios = r.datos.map { DesafioUi(it, oas[it.actividad.oaId]) }
                }
                is ApiResult.Fallo -> {
                    desafios = emptyList()
                    error = r.mensaje
                }
            }
            cargando = false
        }
    }

    fun alternar(actividadId: Int, asignado: Boolean) {
        viewModelScope.launch {
            errorAccion = null
            when (val r = repo.asignarDesafio(actividadId, asignado)) {
                is ApiResult.Exito -> desafios = desafios.map {
                    if (it.desafio.actividad.id == actividadId)
                        it.copy(desafio = it.desafio.copy(asignado = r.datos.asignado))
                    else it
                }
                is ApiResult.Fallo -> errorAccion = r.mensaje
            }
        }
    }
}
