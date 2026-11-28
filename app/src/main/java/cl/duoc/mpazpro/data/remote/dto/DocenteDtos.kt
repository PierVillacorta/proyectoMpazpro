package cl.duoc.mpazpro.data.remote.dto

import cl.duoc.mpazpro.data.model.*
import kotlinx.serialization.Serializable

// ---------- Asignación de objetivos e intentos ----------

@Serializable
data class ObjetivoAsignableDto(val objetivo: ObjetivoDto, val asignado: Boolean)

@Serializable
data class UnidadDocenteDto(
    val asignatura: Asignatura,
    val unidad: String,
    val maxIntentosPrueba: Int,
    val maxIntentosActividad: Int,
    val objetivos: List<ObjetivoAsignableDto>
)

@Serializable
data class AsignacionRequest(val asignado: Boolean)

@Serializable
data class AsignacionResponse(val id: Int, val asignado: Boolean)

@Serializable
data class IntentosDto(val maxIntentosPrueba: Int, val maxIntentosActividad: Int)

// ---------- Desafíos ----------

@Serializable
data class ActividadDocenteDto(
    val id: Int,
    val oaId: Int,
    val titulo: String,
    val tipo: TipoActividad,
    val enunciado: String,
    val opcionA: String,
    val opcionB: String,
    val opcionC: String,
    val opcionD: String,
    val correcta: Opcion,
    val dificultad: Dificultad
)

@Serializable
data class DesafioDocenteDto(val actividad: ActividadDocenteDto, val asignado: Boolean)

// ---------- Informes ----------

@Serializable
data class InformeDto(
    val id: Int,
    val alumno: String,
    val asignatura: Asignatura,
    val unidad: String,
    val codigoOa: String,
    val descripcionOa: String,
    val intento: Int,
    val correctas: Int,
    val incorrectas: Int,
    val porcentaje: Int,
    val clasificacion: Clasificacion,
    val fecha: String,
    val estado: EstadoInforme,
    val docenteResponsable: String? = null
)

// ---------- Creación de objetivos ----------

@Serializable
data class NuevoContenidoDto(
    val titulo: String,
    val explicacion: String,
    val ejemplo: String,
    val origen: OrigenMaterial
)

@Serializable
data class NuevaPreguntaDto(
    val enunciado: String,
    val opcionA: String,
    val opcionB: String,
    val opcionC: String,
    val opcionD: String,
    val correcta: Opcion,
    val dificultad: Dificultad
)

@Serializable
data class NuevaActividadDto(
    val titulo: String,
    val tipo: TipoActividad,
    val enunciado: String,
    val opcionA: String,
    val opcionB: String,
    val opcionC: String,
    val opcionD: String,
    val correcta: Opcion,
    val dificultad: Dificultad
)

@Serializable
data class CrearObjetivoRequest(
    val asignatura: Asignatura,
    val unidad: String,
    val codigo: String,
    val descripcion: String,
    val eje: String,
    val textoEscolar: String? = null,
    val contenidos: List<NuevoContenidoDto>,
    val preguntas: List<NuevaPreguntaDto>,
    val actividades: List<NuevaActividadDto> = emptyList()
)
