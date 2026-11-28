package cl.duoc.mpazpro.ui.docente

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.mpazpro.data.remote.ApiResult
import cl.duoc.mpazpro.data.remote.dto.ObjetivoDto
import cl.duoc.mpazpro.data.repository.DocenteRepository
import kotlinx.coroutines.launch

class DocenteMisObjetivosViewModel(
    private val repo: DocenteRepository = DocenteRepository()
) : ViewModel() {

    var objetivos by mutableStateOf<List<ObjetivoDto>>(emptyList())
        private set
    var cargando by mutableStateOf(true)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var errorAccion by mutableStateOf<String?>(null)
        private set

    fun cargar() {
        viewModelScope.launch {
            if (objetivos.isEmpty()) cargando = true
            error = null
            when (val r = repo.misObjetivos()) {
                is ApiResult.Exito -> objetivos = r.datos
                is ApiResult.Fallo -> {
                    objetivos = emptyList()
                    error = r.mensaje
                }
            }
            cargando = false
        }
    }

    fun enviarARevision(id: Int) {
        viewModelScope.launch {
            errorAccion = null
            when (val r = repo.enviarARevision(id)) {
                is ApiResult.Exito -> objetivos = objetivos.map { if (it.id == id) r.datos else it }
                is ApiResult.Fallo -> {
                    errorAccion = r.mensaje
                    // 409: el estado cambió (p. ej. ya estaba en revisión); se resincroniza la lista.
                    if (r.codigo == 409) cargar()
                }
            }
        }
    }
}
