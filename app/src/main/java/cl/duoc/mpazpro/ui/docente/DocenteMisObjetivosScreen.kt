package cl.duoc.mpazpro.ui.docente

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.mpazpro.data.model.EstadoContenido

@Composable
fun DocenteMisObjetivosScreen(onCrear: () -> Unit) {
    val vm: DocenteMisObjetivosViewModel = viewModel()
    LaunchedEffect(Unit) { vm.cargar() }

    EstadoDeCarga(vm.cargando, vm.error, onReintentar = { vm.cargar() }) {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Button(onClick = onCrear, modifier = Modifier.fillMaxWidth()) {
                    Text("Crear nuevo objetivo")
                }
            }
            item {
                Text(
                    "Los objetivos que creas parten como borrador. Envíalos a revisión para que UTP " +
                            "los autorice; solo así podrás asignarlos a tu curso.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            vm.errorAccion?.let {
                item { Text(it, color = MaterialTheme.colorScheme.error) }
            }
            if (vm.objetivos.isEmpty()) {
                item { Text("Aún no has creado objetivos") }
            }

            items(vm.objetivos, key = { it.id }) { oa ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("${oa.codigo} · ${oa.asignatura.nombre}", fontWeight = FontWeight.Bold)
                        Text(oa.unidad, style = MaterialTheme.typography.bodySmall)
                        Text(oa.descripcion, style = MaterialTheme.typography.bodyMedium)
                        Text(
                            oa.estado.etiqueta,
                            style = MaterialTheme.typography.labelLarge,
                            color = when (oa.estado) {
                                EstadoContenido.AUTORIZADO, EstadoContenido.PUBLICADO ->
                                    MaterialTheme.colorScheme.primary
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                        if (oa.estado == EstadoContenido.BORRADOR) {
                            Button(onClick = { vm.enviarARevision(oa.id) }) {
                                Text("Enviar a revisión")
                            }
                        }
                    }
                }
            }
        }
    }
}
