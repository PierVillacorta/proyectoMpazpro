package cl.duoc.mpazpro.ui.docente

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.mpazpro.data.model.EstadoContenido
import cl.duoc.mpazpro.ui.components.AvisoError
import cl.duoc.mpazpro.ui.components.BotonExpandir
import cl.duoc.mpazpro.ui.components.CodigoChip
import cl.duoc.mpazpro.ui.components.EstadoChip
import cl.duoc.mpazpro.ui.theme.colorTema

@Composable
fun DocenteMisObjetivosScreen(onCrear: () -> Unit) {
    val vm: DocenteMisObjetivosViewModel = viewModel()
    LaunchedEffect(Unit) { vm.cargar() }

    EstadoDeCarga(vm.cargando, vm.error, onReintentar = { vm.cargar() }) {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("Mis objetivos", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                    Text(
                        "Parten como borrador. Envíalos a revisión para que UTP los autorice; " +
                                "solo así podrás asignarlos a tu curso.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            item {
                Button(onClick = onCrear, modifier = Modifier.fillMaxWidth()) {
                    Text("Crear nuevo objetivo")
                }
            }
            vm.errorAccion?.let {
                item { AvisoError(it) }
            }
            if (vm.objetivos.isEmpty()) {
                item {
                    Text(
                        "Aún no has creado objetivos",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            items(vm.objetivos, key = { it.id }) { oa ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CodigoChip(oa.codigo, oa.asignatura.colorTema)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                oa.asignatura.nombre,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                            EstadoChip(oa.estado)
                        }

                        var expandido by remember(oa.id) { mutableStateOf(false) }
                        val esLarga = oa.descripcion.length > 140

                        Text(
                            oa.descripcion,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = if (!esLarga || expandido) Int.MAX_VALUE else 2
                        )
                        if (esLarga) {
                            BotonExpandir(expandido = expandido, onClick = { expandido = !expandido })
                        }
                        Text(oa.unidad, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                        when (oa.estado) {
                            EstadoContenido.BORRADOR -> {
                                HorizontalDivider()
                                Button(onClick = { vm.enviarARevision(oa.id) }, modifier = Modifier.fillMaxWidth()) {
                                    Text("Enviar a revisión")
                                }
                            }
                            EstadoContenido.EN_REVISION -> Text(
                                "Esperando que UTP lo revise",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            EstadoContenido.AUTORIZADO, EstadoContenido.PUBLICADO -> Text(
                                "Ya puedes asignarlo en la pestaña Asignar",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

