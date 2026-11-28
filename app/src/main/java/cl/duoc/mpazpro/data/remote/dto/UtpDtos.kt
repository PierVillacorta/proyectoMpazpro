package cl.duoc.mpazpro.data.remote.dto

import cl.duoc.mpazpro.data.model.*
import kotlinx.serialization.Serializable

@Serializable
data class PreguntaDocenteDto(
    val id: Int,
    val oaId: Int,
    val enunciado: String,
    val opcionA: String,
    val opcionB: String,
    val opcionC: String,
    val opcionD: String,
    val correcta: Opcion,
    val dificultad: Dificultad
)

@Serializable
data class RevisionDto(
    val objetivo: ObjetivoDto,
    val contenidos: List<ContenidoDto>,
    val preguntas: List<PreguntaDocenteDto>,
    val actividades: List<ActividadDocenteDto>
)

@Serializable
data class CambioEstadoRequest(val estado: EstadoContenido)
