package cl.duoc.mpazpro.ui.estudiante

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.mpazpro.data.local.enums.Asignatura
import cl.duoc.mpazpro.data.local.enums.Opcion
import cl.duoc.mpazpro.data.remote.ApiResult
import cl.duoc.mpazpro.data.remote.dto.ActividadEstudianteDto
import cl.duoc.mpazpro.data.remote.dto.ResultadoActividadDto
import cl.duoc.mpazpro.data.repository.EstudianteRepository
import kotlinx.coroutines.launch

class ActividadesViewModel(
    private val asignatura: Asignatura,
    private val unidad: String,
    private val repo: EstudianteRepository = EstudianteRepository()
) : ViewModel() {

    var actividades by mutableStateOf<List<ActividadEstudianteDto>>(emptyList())
        private set
    var maxIntentos by mutableIntStateOf(3)
        private set
    var cargado by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var mensaje by mutableStateOf<String?>(null)
        private set
    var enviandoId by mutableStateOf<Int?>(null)
        private set
    var resultados by mutableStateOf<Map<Int, ResultadoActividadDto>>(emptyMap())
        private set

    val elegidas = mutableStateMapOf<Int, Opcion>()

    init {
        cargar()
    }

    fun cargar() {
        viewModelScope.launch {
            error = null
            when (val resultado = repo.detalle(asignatura, unidad)) {
                is ApiResult.Exito -> {
                    actividades = resultado.datos.actividades
                    maxIntentos = resultado.datos.maxIntentosActividad
                }
                is ApiResult.Fallo -> error = resultado.mensaje
            }
            cargado = true
        }
    }

    fun elegir(actividadId: Int, opcion: Opcion) {
        elegidas[actividadId] = opcion
        resultados = resultados - actividadId   // al cambiar de opción, desaparece el mensaje anterior
    }

    fun comprobar(actividad: ActividadEstudianteDto) {
        val opcion = elegidas[actividad.id] ?: return
        viewModelScope.launch {
            enviandoId = actividad.id
            when (val resultado = repo.responderActividad(actividad.id, opcion)) {
                is ApiResult.Exito -> {
                    val r = resultado.datos
                    resultados = resultados + (actividad.id to r)
                    actividades = actividades.map {
                        if (it.id == actividad.id) {
                            it.copy(intentosUsados = r.intentosUsados, completada = r.correcta)
                        } else it
                    }
                    if (r.correcta) mensaje = "✅ Actividad completada"
                }
                is ApiResult.Fallo -> {
                    mensaje = resultado.mensaje
                    if (resultado.codigo == 409) cargar()   // el estado local quedó desactualizado
                }
            }
            enviandoId = null
        }
    }

    fun mensajeMostrado() {
        mensaje = null
    }
}