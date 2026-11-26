package cl.duoc.mpazpro.data.remote.dto

import cl.duoc.mpazpro.data.local.enums.*
import kotlinx.serialization.Serializable

@Serializable
data class UnidadResumenDto(val asignatura: Asignatura, val unidad: String)

@Serializable
data class ObjetivoDto(
    val id: Int,
    val asignatura: Asignatura,
    val unidad: String,
    val codigo: String,
    val descripcion: String,
    val estado: EstadoContenido,
    val eje: String,
    val textoEscolar: String,
    val nivel: String
)

@Serializable
data class ContenidoDto(
    val id: Int,
    val oaId: Int,
    val titulo: String,
    val explicacion: String,
    val ejemplo: String,
    val origen: OrigenMaterial,
    val imagen: String? = null,
    val audio: String? = null
)

@Serializable
data class ObjetivoConContenidoDto(
    val objetivo: ObjetivoDto,
    val contenidos: List<ContenidoDto>
)

@Serializable
data class ActividadEstudianteDto(
    val id: Int,
    val oaId: Int,
    val titulo: String,
    val tipo: TipoActividad,
    val enunciado: String,
    val opcionA: String,
    val opcionB: String,
    val opcionC: String,
    val opcionD: String,
    val dificultad: Dificultad,
    val intentosUsados: Int,
    val completada: Boolean
)

@Serializable
data class UnidadDetalleDto(
    val asignatura: Asignatura,
    val unidad: String,
    val objetivos: List<ObjetivoConContenidoDto>,
    val actividades: List<ActividadEstudianteDto>,
    val intentosPrueba: Int,
    val maxIntentosPrueba: Int,
    val maxIntentosActividad: Int
)

@Serializable
data class RespuestaActividadRequest(val opcion: Opcion)

@Serializable
data class ResultadoActividadDto(
    val correcta: Boolean,
    val intentosUsados: Int,
    val intentosRestantes: Int,
    val opcionCorrecta: Opcion? = null
)

@Serializable
data class PreguntaEstudianteDto(
    val id: Int,
    val oaId: Int,
    val enunciado: String,
    val opcionA: String,
    val opcionB: String,
    val opcionC: String,
    val opcionD: String,
    val dificultad: Dificultad
)

@Serializable
data class RespuestaItem(val preguntaId: Int, val opcion: Opcion)

@Serializable
data class EnvioPruebaRequest(val respuestas: List<RespuestaItem>)

@Serializable
data class DetalleRespuestaDto(
    val preguntaId: Int,
    val enunciado: String,
    val elegida: Opcion,
    val textoElegida: String,
    val esCorrecta: Boolean,
    val correcta: Opcion,
    val textoCorrecta: String
)

@Serializable
data class ResultadoPruebaDto(
    val intento: Int,
    val correctas: Int,
    val total: Int,
    val detalle: List<DetalleRespuestaDto>
)