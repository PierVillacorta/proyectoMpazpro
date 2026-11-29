package cl.duoc.mpazpro.ui.utp

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.mpazpro.data.model.EstadoContenido
import cl.duoc.mpazpro.data.remote.dto.RevisionDto
import cl.duoc.mpazpro.ui.components.AppScaffold
import cl.duoc.mpazpro.ui.components.AvisoError
import cl.duoc.mpazpro.ui.components.BotonExpandir
import cl.duoc.mpazpro.ui.components.CodigoChip
import cl.duoc.mpazpro.ui.components.EstadoChip
import cl.duoc.mpazpro.ui.theme.colorTema

@Composable
fun UtpHomeScreen(onLogout: () -> Unit) {
    val vm: UtpViewModel = viewModel()
    LaunchedEffect(Unit) { vm.cargar() }

    AppScaffold(titulo = "Panel UTP", onLogout = onLogout) { padding ->
        when {
            vm.cargando -> Box(Modifier.fillMaxSize().padding(padding), Alignment.Center) {
                CircularProgressIndicator()
            }

            vm.error != null -> Column(
                modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(vm.error ?: "", color = MaterialTheme.colorScheme.error)
                Spacer(Modifier.height(12.dp))
                Button(onClick = { vm.cargar() }) { Text("Reintentar") }
            }

            else -> {
                val enRevision = vm.items.filter { it.objetivo.estado == EstadoContenido.EN_REVISION }
                val autorizados = vm.items.filter {
                    it.objetivo.estado == EstadoContenido.AUTORIZADO || it.objetivo.estado == EstadoContenido.PUBLICADO
                }
                val borradores = vm.items.filter { it.objetivo.estado == EstadoContenido.BORRADOR }

                LazyColumn(
                    modifier = Modifier.padding(padding),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("Revisión de objetivos", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                            Text(
                                "Comprueba que el contenido y las preguntas correspondan al objetivo. " +
                                        "Solo lo autorizado puede asignarse a un curso.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    vm.errorAccion?.let {
                        item { AvisoError(it) }
                    }
                    if (vm.items.isEmpty()) {
                        item {
                            Text(
                                "No hay objetivos para revisar",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    seccionDeRevision("Pendientes de revisión", enRevision, vm)
                    seccionDeRevision("Autorizados", autorizados, vm)
                    seccionDeRevision("Borradores (sin enviar todavía)", borradores, vm)
                }
            }
        }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.seccionDeRevision(
    titulo: String,
    lista: List<RevisionDto>,
    vm: UtpViewModel
) {
    if (lista.isEmpty()) return
    item {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(titulo, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.width(8.dp))
            Text(
                "${lista.size}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
    items(lista, key = { it.objetivo.id }) { r -> TarjetaRevision(r, vm) }
}

@Composable
private fun TarjetaRevision(r: RevisionDto, vm: UtpViewModel) {
    var expandido by remember { mutableStateOf(false) }
    val oa = r.objetivo
    val autorizado = oa.estado == EstadoContenido.AUTORIZADO || oa.estado == EstadoContenido.PUBLICADO

    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CodigoChip(oa.codigo, oa.asignatura.colorTema)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "${oa.asignatura.nombre} · ${oa.unidad}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(oa.descripcion, style = MaterialTheme.typography.bodyMedium)
                }
                EstadoChip(oa.estado)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                EtiquetaConteo("${r.contenidos.size} contenido(s)")
                EtiquetaConteo("${r.preguntas.size} pregunta(s)")
                if (r.actividades.isNotEmpty()) EtiquetaConteo("${r.actividades.size} actividad(es)")
            }

            BotonExpandir(
                expandido = expandido,
                onClick = { expandido = !expandido },
                textoExpandir = "Ver detalle",
                textoColapsar = "Ocultar detalle"
            )

            AnimatedVisibility(visible = expandido) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    HorizontalDivider()
                    if (r.contenidos.isNotEmpty()) {
                        Subseccion("Contenido") {
                            r.contenidos.forEach { c ->
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(c.titulo, fontWeight = FontWeight.Medium)
                                    Text(c.explicacion, style = MaterialTheme.typography.bodySmall)
                                    Text(
                                        "Origen: ${c.origen.etiqueta}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                    if (r.preguntas.isNotEmpty()) {
                        Subseccion("Preguntas de la prueba") {
                            r.preguntas.forEach { p ->
                                Text(
                                    "${p.enunciado} — correcta: ${p.correcta.name}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                    if (r.actividades.isNotEmpty()) {
                        Subseccion("Actividades y desafíos") {
                            r.actividades.forEach { a ->
                                Text(
                                    "${a.tipo.emoji} ${a.titulo} — correcta: ${a.correcta.name}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            }

            when {
                autorizado -> OutlinedButton(
                    onClick = { vm.cambiarEstado(oa.id, EstadoContenido.EN_REVISION) },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Quitar autorización") }

                oa.estado == EstadoContenido.EN_REVISION -> Button(
                    onClick = { vm.cambiarEstado(oa.id, EstadoContenido.AUTORIZADO) },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Autorizar") }

                else -> Text(
                    "El docente aún no lo envía a revisión",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun Subseccion(titulo: String, contenido: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(titulo, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp), content = contenido)
    }
}

@Composable
private fun EtiquetaConteo(texto: String) {
    Box(
        Modifier
            .background(MaterialTheme.colorScheme.surfaceVariant, androidx.compose.foundation.shape.RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(texto, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
