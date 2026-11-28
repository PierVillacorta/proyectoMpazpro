package cl.duoc.mpazpro.ui.docente

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.mpazpro.data.model.*
import cl.duoc.mpazpro.data.remote.ApiResult
import cl.duoc.mpazpro.data.remote.dto.*
import cl.duoc.mpazpro.data.repository.DocenteRepository
import kotlinx.coroutines.launch

/**
 * Formulario simple: un objetivo con un contenido, una pregunta de prueba y,
 * opcionalmente, una actividad o desafío. Los límites repiten los de la API.
 */
class CrearObjetivoViewModel(
    private val repo: DocenteRepository = DocenteRepository()
) : ViewModel() {

    // Objetivo
    var asignatura by mutableStateOf(Asignatura.LENGUAJE)
    var unidad by mutableStateOf("")
    var codigo by mutableStateOf("")
    var descripcion by mutableStateOf("")
    var eje by mutableStateOf("")
    var textoEscolar by mutableStateOf("")

    // Contenido
    var cTitulo by mutableStateOf("")
    var cExplicacion by mutableStateOf("")
    var cEjemplo by mutableStateOf("")
    var cOrigen by mutableStateOf(OrigenMaterial.PROPIO)

    // Pregunta de la prueba
    var pEnunciado by mutableStateOf("")
    var pA by mutableStateOf("")
    var pB by mutableStateOf("")
    var pC by mutableStateOf("")
    var pD by mutableStateOf("")
    var pCorrecta by mutableStateOf(Opcion.A)
    var pDificultad by mutableStateOf(Dificultad.MEDIA)

    // Actividad opcional
    var conActividad by mutableStateOf(false)
    var aTitulo by mutableStateOf("")
    var aTipo by mutableStateOf(TipoActividad.ACTIVIDAD)
    var aEnunciado by mutableStateOf("")
    var aA by mutableStateOf("")
    var aB by mutableStateOf("")
    var aC by mutableStateOf("")
    var aD by mutableStateOf("")
    var aCorrecta by mutableStateOf(Opcion.A)
    var aDificultad by mutableStateOf(Dificultad.FACIL)

    var guardando by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    private fun validar(): String? {
        fun mal(valor: String, nombre: String, max: Int): String? = when {
            valor.isBlank() -> "Completa el campo \"$nombre\""
            valor.trim().length > max -> "\"$nombre\" admite hasta $max caracteres"
            else -> null
        }
        val campos = mutableListOf(
            mal(unidad, "Unidad", 50), mal(codigo, "Código", 30),
            mal(descripcion, "Descripción", 1000), mal(eje, "Eje", 100),
            mal(cTitulo, "Título del contenido", 150), mal(cExplicacion, "Explicación", 2000),
            mal(cEjemplo, "Ejemplo", 500),
            mal(pEnunciado, "Enunciado de la pregunta", 500),
            mal(pA, "Alternativa A", 200), mal(pB, "Alternativa B", 200),
            mal(pC, "Alternativa C", 200), mal(pD, "Alternativa D", 200)
        )
        if (textoEscolar.trim().length > 200) campos += "\"Texto escolar\" admite hasta 200 caracteres"
        if (conActividad) {
            campos += listOf(
                mal(aTitulo, "Título de la actividad", 150),
                mal(aEnunciado, "Enunciado de la actividad", 500),
                mal(aA, "Alternativa A (actividad)", 200), mal(aB, "Alternativa B (actividad)", 200),
                mal(aC, "Alternativa C (actividad)", 200), mal(aD, "Alternativa D (actividad)", 200)
            )
        }
        return campos.firstOrNull { it != null }
    }

    fun guardar(onCreado: () -> Unit) {
        if (guardando) return
        validar()?.let { error = it; return }

        val req = CrearObjetivoRequest(
            asignatura = asignatura,
            unidad = unidad.trim(),
            codigo = codigo.trim(),
            descripcion = descripcion.trim(),
            eje = eje.trim(),
            textoEscolar = textoEscolar.trim().ifBlank { null },
            contenidos = listOf(
                NuevoContenidoDto(cTitulo.trim(), cExplicacion.trim(), cEjemplo.trim(), cOrigen)
            ),
            preguntas = listOf(
                NuevaPreguntaDto(
                    pEnunciado.trim(), pA.trim(), pB.trim(), pC.trim(), pD.trim(),
                    pCorrecta, pDificultad
                )
            ),
            actividades = if (conActividad) listOf(
                NuevaActividadDto(
                    aTitulo.trim(), aTipo, aEnunciado.trim(),
                    aA.trim(), aB.trim(), aC.trim(), aD.trim(), aCorrecta, aDificultad
                )
            ) else emptyList()
        )

        viewModelScope.launch {
            guardando = true
            error = null
            when (val r = repo.crearObjetivo(req)) {
                is ApiResult.Exito -> onCreado()
                is ApiResult.Fallo -> error = r.mensaje
            }
            guardando = false
        }
    }
}
