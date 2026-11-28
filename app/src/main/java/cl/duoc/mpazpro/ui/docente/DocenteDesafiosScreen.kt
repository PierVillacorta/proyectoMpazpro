package cl.duoc.mpazpro.ui.docente

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun DocenteDesafiosScreen() {
    val vm: DocenteDesafiosViewModel = viewModel()
    LaunchedEffect(Unit) { vm.cargar() }

    EstadoDeCarga(vm.cargando, vm.error, onReintentar = { vm.cargar() }) {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    "Activa los desafíos que quieres asignar a tu curso. Las actividades de práctica " +
                            "están siempre disponibles para los objetivos que ya asignaste.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            vm.errorAccion?.let {
                item { Text(it, color = MaterialTheme.colorScheme.error) }
            }
            if (vm.desafios.isEmpty()) {
                item { Text("No hay desafíos disponibles. Asigna primero algún objetivo.") }
            }

            items(vm.desafios, key = { it.desafio.actividad.id }) { d ->
                val a = d.desafio.actividad
                Card(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("🚀 ${a.titulo}", fontWeight = FontWeight.Bold)
                            Text(
                                d.objetivo?.let { "${it.asignatura.nombre} · ${it.codigo}" } ?: "OA ${a.oaId}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Switch(
                            checked = d.desafio.asignado,
                            onCheckedChange = { vm.alternar(a.id, it) }
                        )
                    }
                }
            }
        }
    }
}
