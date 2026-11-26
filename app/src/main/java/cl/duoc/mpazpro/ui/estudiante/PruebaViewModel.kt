package cl.duoc.mpazpro.ui.estudiante

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.mpazpro.data.local.enums.Asignatura
import cl.duoc.mpazpro.data.local.enums.Opcion
import cl.duoc.mpazpro.data.remote.ApiResult
import cl.duoc.mpazpro.data.remote.dto.PreguntaEstudianteDto
import cl.duoc.mpazpro.data.repository.EstudianteRepository
import kotlinx.coroutines.launch

class PruebaViewModel(
    private val asignatura: Asignatura,
    private val unidad: String,
    private val repo: EstudianteRepository = EstudianteRepository()
) : ViewModel() {

    var preguntas by mutableStateOf<List<PreguntaEstudianteDto>>(emptyList())
        private set
    var indice by mutableIntStateOf(0)
        private set
    var elegida by mutableStateOf<Opcion?>(null)
    var cargando by mutableStateOf(true)
        private set
    var guardando by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var errorEnvio by mutableStateOf<String?>(null)
        private set

    private val respuestas = mutableMapOf<Int, Opcion>()   // preguntaId -> opción elegida

    init {
        cargar()
    }

    fun cargar() {
        viewModelScope.launch {
            cargando = true
            error = null
            when (val resultado = repo.prueba(asignatura, unidad)) {
                is ApiResult.Exito -> preguntas = resultado.datos
                is ApiResult.Fallo -> error = resultado.mensaje
            }
            cargando = false
        }
    }

    fun avanzar(onTerminado: (Int) -> Unit) {
        val pregunta = preguntas.getOrNull(indice) ?: return
        val opcion = elegida ?: return
        respuestas[pregunta.id] = opcion

        if (indice == preguntas.lastIndex) {
            enviar(onTerminado)
        } else {
            indice++
            elegida = null
        }
    }

    private fun enviar(onTerminado: (Int) -> Unit) {
        viewModelScope.launch {
            guardando = true
            errorEnvio = null
            when (val resultado = repo.enviarPrueba(asignatura, unidad, respuestas)) {
                is ApiResult.Exito -> onTerminado(resultado.datos.intento)
                is ApiResult.Fallo -> errorEnvio = resultado.mensaje
            }
            guardando = false
        }
    }
}