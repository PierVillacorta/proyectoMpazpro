package cl.duoc.mpazpro.ui.estudiante

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.mpazpro.data.local.enums.Asignatura
import cl.duoc.mpazpro.ui.components.AppScaffold
import cl.duoc.mpazpro.ui.theme.colorTema
import cl.duoc.mpazpro.ui.theme.colorTexto
import cl.duoc.mpazpro.ui.theme.emoji

@Composable
fun EstudianteHomeScreen(
    onUnidadClick: (Asignatura, String) -> Unit,
    onLogout: () -> Unit
) {
    val vm: EstudianteHomeViewModel = viewModel()

    // Se ejecuta cada vez que la pantalla vuelve a mostrarse
    LaunchedEffect(Unit) { vm.cargar() }

    AppScaffold(titulo = "Mis asignaturas", onLogout = onLogout) { padding ->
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

            vm.unidades.isEmpty() -> Box(Modifier.fillMaxSize().padding(padding), Alignment.Center) {
                Text("Tu docente aún no ha asignado contenidos")
            }

            else -> LazyColumn(
                modifier = Modifier.padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(vm.unidades) { item ->
                    val asignatura = item.asignatura
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onUnidadClick(asignatura, item.unidad) },
                        colors = CardDefaults.cardColors(containerColor = asignatura.colorTema)
                    ) {
                        Row(
                            modifier = Modifier.padding(20.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(asignatura.emoji, fontSize = 40.sp)
                            Spacer(Modifier.width(16.dp))
                            Column {
                                Text(
                                    asignatura.nombre,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = asignatura.colorTexto
                                )
                                Text(
                                    item.unidad,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = asignatura.colorTexto.copy(alpha = 0.9f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}