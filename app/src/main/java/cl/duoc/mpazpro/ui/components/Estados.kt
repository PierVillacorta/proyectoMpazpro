package cl.duoc.mpazpro.ui.components
import androidx.compose.runtime.getValue

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.duoc.mpazpro.data.model.Clasificacion
import cl.duoc.mpazpro.data.model.EstadoContenido
import cl.duoc.mpazpro.data.model.EstadoInforme
import cl.duoc.mpazpro.ui.theme.Ambar
import cl.duoc.mpazpro.ui.theme.AmbarTenue
import cl.duoc.mpazpro.ui.theme.AmbarTenueOscuro
import cl.duoc.mpazpro.ui.theme.GrisTenue
import cl.duoc.mpazpro.ui.theme.GrisTenueOscuro
import cl.duoc.mpazpro.ui.theme.Rojo
import cl.duoc.mpazpro.ui.theme.RojoTenue
import cl.duoc.mpazpro.ui.theme.RojoTenueOscuro
import cl.duoc.mpazpro.ui.theme.TextoOscuro
import cl.duoc.mpazpro.ui.theme.Verde
import cl.duoc.mpazpro.ui.theme.VerdeTenue
import cl.duoc.mpazpro.ui.theme.VerdeTenueOscuro

/**
 * El vocabulario visual de estado que comparten las pantallas de docente y UTP:
 * un objetivo avanza borrador → en revisión → autorizado/publicado, y ese
 * avance se lee siempre con el mismo color, tenga la forma que tenga (chip,
 * punto de lista, tarjeta de informe).
 */
private data class TonoEstado(val fondo: Color, val texto: Color)

@Composable
private fun tono(fuerte: Color, tenueClaro: Color, tenueOscuro: Color): TonoEstado {
    val oscuro = isSystemInDarkTheme()
    return TonoEstado(
        fondo = if (oscuro) tenueOscuro else tenueClaro,
        texto = if (oscuro) TextoOscuro else fuerte
    )
}

@Composable
private fun tonoDe(estado: EstadoContenido): TonoEstado = when (estado) {
    EstadoContenido.BORRADOR -> tono(MaterialTheme.colorScheme.onSurfaceVariant, GrisTenue, GrisTenueOscuro)
    EstadoContenido.EN_REVISION -> tono(Ambar, AmbarTenue, AmbarTenueOscuro)
    EstadoContenido.AUTORIZADO, EstadoContenido.PUBLICADO -> tono(Verde, VerdeTenue, VerdeTenueOscuro)
}

@Composable
private fun tonoDe(estado: EstadoInforme): TonoEstado = when (estado) {
    EstadoInforme.GENERADO -> tono(MaterialTheme.colorScheme.onSurfaceVariant, GrisTenue, GrisTenueOscuro)
    EstadoInforme.PENDIENTE_VALIDACION -> tono(Ambar, AmbarTenue, AmbarTenueOscuro)
    EstadoInforme.VALIDADO -> tono(Verde, VerdeTenue, VerdeTenueOscuro)
}

@Composable
private fun tonoDe(clasificacion: Clasificacion): TonoEstado = when (clasificacion) {
    Clasificacion.FORTALEZA -> tono(Verde, VerdeTenue, VerdeTenueOscuro)
    Clasificacion.EN_DESARROLLO -> tono(MaterialTheme.colorScheme.onSurfaceVariant, GrisTenue, GrisTenueOscuro)
    Clasificacion.NECESITA_REFUERZO -> tono(Rojo, RojoTenue, RojoTenueOscuro)
}

@Composable
private fun Chip(texto: String, tono: TonoEstado, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(tono.fondo, RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 5.dp)
    ) {
        Text(texto, color = tono.texto, fontWeight = FontWeight.Medium, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun EstadoChip(estado: EstadoContenido, modifier: Modifier = Modifier) =
    Chip(estado.etiqueta, tonoDe(estado), modifier)

@Composable
fun EstadoChip(estado: EstadoInforme, modifier: Modifier = Modifier) =
    Chip(estado.etiqueta, tonoDe(estado), modifier)

@Composable
fun ClasificacionChip(clasificacion: Clasificacion, modifier: Modifier = Modifier) =
    Chip(clasificacion.etiqueta, tonoDe(clasificacion), modifier)

/** El punto de color que identifica a una asignatura en una lista de staff, sin ocupar una tarjeta entera. */
@Composable
fun PuntoColor(color: Color, modifier: Modifier = Modifier) {
    Box(modifier.background(color, CircleShape))
}

/**
 * Encabezado de una sección agrupada con su recuento: p. ej. "Matemática · Unidad 1"
 * a la izquierda y "2 de 5 asignados" a la derecha. El mismo patrón sirve para
 * docente (asignación) y UTP (revisión), así ambas pantallas se leen igual.
 */
@Composable
fun EncabezadoGrupo(
    color: Color,
    titulo: String,
    subtitulo: String,
    conteo: String? = null,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        PuntoColor(color, Modifier.size(10.dp))
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(titulo, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(subtitulo, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (conteo != null) {
            Spacer(Modifier.width(8.dp))
            Text(
                conteo,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/** La misma etiqueta de objetivo en toda la app de staff: un fondo tenue del color de su asignatura. */
@Composable
fun CodigoChip(codigo: String, color: Color) {
    Box(
        Modifier
            .background(color.copy(alpha = 0.14f), RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(codigo, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
    }
}

/**
 * Fila "Ver más / Ver menos" con una flecha que gira: el mismo gesto para abrir
 * cualquier bloque de contenido largo, en docente y en UTP.
 */
@Composable
fun BotonExpandir(
    expandido: Boolean,
    onClick: () -> Unit,
    textoExpandir: String = "Ver más",
    textoColapsar: String = "Ver menos",
    modifier: Modifier = Modifier
) {
    val rotacion by animateFloatAsState(if (expandido) 180f else 0f, label = "chevron")
    Row(
        modifier = modifier.clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            if (expandido) textoColapsar else textoExpandir,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Icon(
            Icons.Default.KeyboardArrowDown,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.rotate(rotacion)
        )
    }
}

/** Mensaje de error de una acción puntual (asignar, validar, autorizar), igual en docente y UTP. */
@Composable
fun AvisoError(mensaje: String) {
    Card(
        Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
    ) {
        Text(
            mensaje,
            Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            color = MaterialTheme.colorScheme.onErrorContainer,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
