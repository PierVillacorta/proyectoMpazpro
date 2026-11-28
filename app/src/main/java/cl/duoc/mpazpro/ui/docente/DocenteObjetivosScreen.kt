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
import cl.duoc.mpazpro.data.remote.dto.UnidadDocenteDto

@Composable
fun DocenteObjetivosScreen() {
    val vm: DocenteObjetivosViewModel = viewModel()
    LaunchedEffect(Unit) { vm.cargar() }

    EstadoDeCarga(vm.cargando, vm.error, onReintentar = { vm.cargar() }) {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    "Activa los objetivos que quieres asignar a tu curso y define cuántos intentos " +
                            "tendrán en la prueba final y en las actividades.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            vm.errorAccion?.let {
                item { Text(it, color = MaterialTheme.colorScheme.error) }
            }
            if (vm.unidades.isEmpty()) {
                item { Text("Aún no hay objetivos autorizados por UTP") }
            }

            items(vm.unidades, key = { "${it.asignatura}-${it.unidad}" }) { u ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            "${u.asignatura.nombre} · ${u.unidad}",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Contador(
                            etiqueta = "Intentos de la prueba",
                            valor = u.maxIntentosPrueba,
                            onCambio = { vm.cambiarIntentos(u, it, u.maxIntentosActividad) }
                        )
                        Contador(
                            etiqueta = "Intentos por actividad",
                            valor = u.maxIntentosActividad,
                            onCambio = { vm.cambiarIntentos(u, u.maxIntentosPrueba, it) }
                        )

                        Spacer(Modifier.height(4.dp))

                        u.objetivos.forEach { item ->
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(item.objetivo.codigo, fontWeight = FontWeight.Bold)
                                    Text(item.objetivo.descripcion, style = MaterialTheme.typography.bodySmall)
                                }
                                Switch(
                                    checked = item.asignado,
                                    onCheckedChange = { vm.alternarAsignacion(item.objetivo.id, it) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Contador(etiqueta: String, valor: Int, onCambio: (Int) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(etiqueta, Modifier.weight(1f))
        OutlinedButton(onClick = { onCambio(valor - 1) }, enabled = valor > 1) { Text("−") }
        Text("$valor", Modifier.padding(horizontal = 12.dp))
        OutlinedButton(onClick = { onCambio(valor + 1) }, enabled = valor < 5) { Text("+") }
    }
}
