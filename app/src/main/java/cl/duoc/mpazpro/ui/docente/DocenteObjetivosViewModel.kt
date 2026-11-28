package cl.duoc.mpazpro.ui.docente

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.mpazpro.data.remote.ApiResult
import cl.duoc.mpazpro.data.remote.dto.UnidadDocenteDto
import cl.duoc.mpazpro.data.repository.DocenteRepository
import kotlinx.coroutines.launch

class DocenteObjetivosViewModel(
    private val repo: DocenteRepository = DocenteRepository()
) : ViewModel() {

    var unidades by mutableStateOf<List<UnidadDocenteDto>>(emptyList())
        private set
    var cargando by mutableStateOf(true)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    /** Error de una acción puntual (asignar, cambiar intentos); no reemplaza la lista. */
    var errorAccion by mutableStateOf<String?>(null)
        private set

    fun cargar() {
        viewModelScope.launch {
            if (unidades.isEmpty()) cargando = true
            error = null
            when (val r = repo.objetivos()) {
                is ApiResult.Exito -> unidades = r.datos
                is ApiResult.Fallo -> {
                    unidades = emptyList()
                    error = r.mensaje
                }
            }
            cargando = false
        }
    }

    fun alternarAsignacion(oaId: Int, asignado: Boolean) {
        viewModelScope.launch {
            errorAccion = null
            when (val r = repo.asignarObjetivo(oaId, asignado)) {
                is ApiResult.Exito -> unidades = unidades.map { u ->
                    u.copy(objetivos = u.objetivos.map {
                        if (it.objetivo.id == oaId) it.copy(asignado = r.datos.asignado) else it
                    })
                }
                is ApiResult.Fallo -> errorAccion = r.mensaje
            }
        }
    }

    fun cambiarIntentos(u: UnidadDocenteDto, prueba: Int, actividad: Int) {
        val p = prueba.coerceIn(1, 5)
        val a = actividad.coerceIn(1, 5)
        if (p == u.maxIntentosPrueba && a == u.maxIntentosActividad) return
        viewModelScope.launch {
            errorAccion = null
            when (val r = repo.guardarIntentos(u.asignatura, u.unidad, p, a)) {
                is ApiResult.Exito -> unidades = unidades.map {
                    if (it.asignatura == u.asignatura && it.unidad == u.unidad)
                        it.copy(
                            maxIntentosPrueba = r.datos.maxIntentosPrueba,
                            maxIntentosActividad = r.datos.maxIntentosActividad
                        )
                    else it
                }
                is ApiResult.Fallo -> errorAccion = r.mensaje
            }
        }
    }
}
