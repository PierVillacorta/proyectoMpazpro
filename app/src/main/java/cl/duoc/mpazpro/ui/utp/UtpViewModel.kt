package cl.duoc.mpazpro.ui.utp

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.mpazpro.data.model.EstadoContenido
import cl.duoc.mpazpro.data.remote.ApiResult
import cl.duoc.mpazpro.data.remote.dto.RevisionDto
import cl.duoc.mpazpro.data.repository.UtpRepository
import kotlinx.coroutines.launch

class UtpViewModel(
    private val repo: UtpRepository = UtpRepository()
) : ViewModel() {

    var items by mutableStateOf<List<RevisionDto>>(emptyList())
        private set
    var cargando by mutableStateOf(true)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    /** Error de una acción (p. ej. "solo se puede autorizar una unidad por asignatura"). */
    var errorAccion by mutableStateOf<String?>(null)
        private set

    fun cargar() {
        viewModelScope.launch {
            if (items.isEmpty()) cargando = true
            error = null
            when (val r = repo.objetivos()) {
                is ApiResult.Exito -> items = r.datos
                is ApiResult.Fallo -> {
                    items = emptyList()
                    error = r.mensaje
                }
            }
            cargando = false
        }
    }

    fun cambiarEstado(oaId: Int, estado: EstadoContenido) {
        viewModelScope.launch {
            errorAccion = null
            when (val r = repo.cambiarEstado(oaId, estado)) {
                // Autorizar puede cambiar el estado de otros objetivos; se recarga la lista completa.
                is ApiResult.Exito -> cargar()
                is ApiResult.Fallo -> errorAccion = r.mensaje
            }
        }
    }
}
