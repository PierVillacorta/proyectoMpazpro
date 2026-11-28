package cl.duoc.mpazpro.ui.estudiante

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.mpazpro.data.model.Asignatura
import cl.duoc.mpazpro.data.remote.ApiResult
import cl.duoc.mpazpro.data.remote.dto.ResultadoPruebaDto
import cl.duoc.mpazpro.data.repository.EstudianteRepository
import kotlinx.coroutines.launch

class ResultadoViewModel(
    private val asignatura: Asignatura,
    private val unidad: String,
    private val intento: Int,
    private val repo: EstudianteRepository = EstudianteRepository()
) : ViewModel() {

    var resultado by mutableStateOf<ResultadoPruebaDto?>(null)
        private set
    var cargando by mutableStateOf(true)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    init {
        cargar()
    }

    fun cargar() {
        viewModelScope.launch {
            cargando = true
            error = null
            when (val r = repo.resultado(asignatura, unidad, intento)) {
                is ApiResult.Exito -> resultado = r.datos
                is ApiResult.Fallo -> error = r.mensaje
            }
            cargando = false
        }
    }
}