package cl.duoc.mpazpro.data.remote.dto

import cl.duoc.mpazpro.data.local.enums.Asignatura
import kotlinx.serialization.Serializable

@Serializable
data class UnidadResumenDto(val asignatura: Asignatura, val unidad: String)