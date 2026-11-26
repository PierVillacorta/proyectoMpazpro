package cl.duoc.mpazpro.ui.estudiante

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.mpazpro.data.remote.ApiResult
import cl.duoc.mpazpro.data.remote.dto.UnidadResumenDto
import cl.duoc.mpazpro.data.repository.EstudianteRepository
import kotlinx.coroutines.launch

class EstudianteHomeViewModel(
    private val repo: EstudianteRepository = EstudianteRepository()
) : ViewModel() {

    var unidades by mutableStateOf<List<UnidadResumenDto>>(emptyList())
        private set
    var cargando by mutableStateOf(true)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    fun cargar() {
        viewModelScope.launch {
            if (unidades.isEmpty()) cargando = true
            error = null
            when (val resultado = repo.unidades()) {
                is ApiResult.Exito -> unidades = resultado.datos
                is ApiResult.Fallo -> error = resultado.mensaje
            }
            cargando = false
        }
    }
}