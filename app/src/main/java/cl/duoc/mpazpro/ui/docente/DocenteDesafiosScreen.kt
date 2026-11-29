package cl.duoc.mpazpro.ui.docente

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.mpazpro.ui.components.AvisoError
import cl.duoc.mpazpro.ui.theme.colorTema

@Composable
fun DocenteDesafiosScreen() {
    val vm: DocenteDesafiosViewModel = viewModel()
    LaunchedEffect(Unit) { vm.cargar() }

    EstadoDeCarga(vm.cargando, vm.error, onReintentar = { vm.cargar() }) {
        val asignados = vm.desafios.count { it.desafio.asignado }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("Desafíos", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                    Text(
                        if (vm.desafios.isEmpty()) "Asigna primero algún objetivo para ver sus desafíos"
                        else "$asignados de ${vm.desafios.size} activos · las actividades de práctica ya están disponibles",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            vm.errorAccion?.let {
                item { AvisoError(it) }
            }

            items(vm.desafios, key = { it.desafio.actividad.id }) { d ->
                val a = d.desafio.actividad
                val color = d.objetivo?.asignatura?.colorTema ?: MaterialTheme.colorScheme.primary
                Card(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(44.dp)
                                .background(color.copy(alpha = 0.14f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🚀", style = MaterialTheme.typography.titleMedium)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(a.titulo, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyLarge)
                            Text(
                                d.objetivo?.let { "${it.asignatura.nombre} · ${it.codigo}" } ?: "OA ${a.oaId}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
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
