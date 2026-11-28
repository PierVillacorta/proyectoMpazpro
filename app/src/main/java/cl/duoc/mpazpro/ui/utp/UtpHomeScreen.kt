package cl.duoc.mpazpro.ui.utp

import androidx.compose.animation.AnimatedVisibility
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
import cl.duoc.mpazpro.ui.components.AppScaffold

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

            else -> LazyColumn(
                modifier = Modifier.padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        "Revisa que los contenidos y las preguntas correspondan a su objetivo de aprendizaje. " +
                                "Solo lo autorizado puede ser asignado por los docentes.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                vm.errorAccion?.let {
                    item { Text(it, color = MaterialTheme.colorScheme.error) }
                }
                if (vm.items.isEmpty()) {
                    item { Text("No hay objetivos para revisar") }
                }

                items(vm.items, key = { it.objetivo.id }) { r ->
                    var expandido by remember { mutableStateOf(false) }
                    val oa = r.objetivo
                    val autorizado = oa.estado == EstadoContenido.AUTORIZADO ||
                            oa.estado == EstadoContenido.PUBLICADO

                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                "${oa.asignatura.nombre} · ${oa.unidad}",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Text("${oa.codigo}: ${oa.descripcion}", style = MaterialTheme.typography.titleMedium)
                            Text("Estado: ${oa.estado.etiqueta}", fontWeight = FontWeight.Bold)
                            Text(
                                "${r.contenidos.size} contenido(s) · ${r.preguntas.size} pregunta(s) · " +
                                        "${r.actividades.size} actividad(es)",
                                style = MaterialTheme.typography.bodySmall
                            )

                            TextButton(onClick = { expandido = !expandido }) {
                                Text(if (expandido) "Ocultar detalle" else "Ver detalle")
                            }

                            AnimatedVisibility(visible = expandido) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    r.contenidos.forEach { c ->
                                        Text(c.titulo, fontWeight = FontWeight.Bold)
                                        Text(c.explicacion)
                                        Text(
                                            "Origen: ${c.origen.etiqueta}",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    r.preguntas.forEach { p ->
                                        Text("• ${p.enunciado}  (correcta: ${p.correcta.name})")
                                    }
                                    r.actividades.forEach { a ->
                                        Text("${a.tipo.emoji} ${a.titulo}  (correcta: ${a.correcta.name})")
                                    }
                                    Spacer(Modifier.height(4.dp))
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
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
