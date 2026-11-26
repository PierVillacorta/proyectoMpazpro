package cl.duoc.mpazpro.ui.estudiante

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cl.duoc.mpazpro.data.local.enums.Asignatura
import cl.duoc.mpazpro.ui.components.AppScaffold

@Composable
fun ResultadoScreen(
    asignatura: Asignatura,
    unidad: String,
    intento: Int,
    onVolver: () -> Unit
) {
    val vm: ResultadoViewModel = viewModel(
        factory = viewModelFactory { initializer { ResultadoViewModel(asignatura, unidad, intento) } }
    )
    val verde = Color(0xFF2E7D32)

    AppScaffold(titulo = "Resultado", onBack = onVolver) { padding ->
        val r = vm.resultado

        when {
            vm.cargando -> Box(Modifier.fillMaxSize().padding(padding), Alignment.Center) {
                CircularProgressIndicator()
            }

            r == null -> Column(
                modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(vm.error ?: "No se pudo cargar el resultado", color = MaterialTheme.colorScheme.error)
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
                        "Respondiste bien ${r.correctas} de ${r.total}",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text("Intento ${r.intento}")
                }

                items(r.detalle, key = { it.preguntaId }) { d ->
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(d.enunciado, fontWeight = FontWeight.Bold)
                            if (d.esCorrecta) {
                                Text("✓ Correcta: ${d.textoElegida}", color = verde)
                            } else {
                                Text(
                                    "✗ Tu respuesta: ${d.textoElegida}",
                                    color = MaterialTheme.colorScheme.error
                                )
                                Text("Respuesta correcta: ${d.textoCorrecta}")
                            }
                        }
                    }
                }

                item {
                    Button(onClick = onVolver, modifier = Modifier.fillMaxWidth()) {
                        Text("Volver a la unidad")
                    }
                }
            }
        }
    }
}