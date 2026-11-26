package cl.duoc.mpazpro.ui.estudiante
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.mpazpro.data.local.enums.Asignatura
import cl.duoc.mpazpro.data.remote.ApiResult
import cl.duoc.mpazpro.data.remote.dto.UnidadDetalleDto
import cl.duoc.mpazpro.data.repository.EstudianteRepository
import kotlinx.coroutines.launch

class UnidadViewModel(
    private val asignatura: Asignatura,
    private val unidad: String,
    private val repo: EstudianteRepository = EstudianteRepository()
) : ViewModel() {

    var detalle by mutableStateOf<UnidadDetalleDto?>(null)
        private set
    var cargando by mutableStateOf(true)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    fun cargar() {
        viewModelScope.launch {
            if (detalle == null) cargando = true
            error = null
            when (val resultado = repo.detalle(asignatura, unidad)) {
                is ApiResult.Exito -> detalle = resultado.datos
                is ApiResult.Fallo -> {
                    detalle = null
                    error = resultado.mensaje
                }
            }
            cargando = false
        }
    }
}