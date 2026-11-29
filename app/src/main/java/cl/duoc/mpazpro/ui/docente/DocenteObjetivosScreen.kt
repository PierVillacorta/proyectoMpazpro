package cl.duoc.mpazpro.ui.docente

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import cl.duoc.mpazpro.data.remote.dto.UnidadDocenteDto
import cl.duoc.mpazpro.ui.components.AvisoError
import cl.duoc.mpazpro.ui.components.BotonExpandir
import cl.duoc.mpazpro.ui.components.CodigoChip
import cl.duoc.mpazpro.ui.components.EncabezadoGrupo
import cl.duoc.mpazpro.ui.theme.colorTema

@Composable
fun DocenteObjetivosScreen() {
    val vm: DocenteObjetivosViewModel = viewModel()
    LaunchedEffect(Unit) { vm.cargar() }

    EstadoDeCarga(vm.cargando, vm.error, onReintentar = { vm.cargar() }) {
        val totalAsignados = vm.unidades.sumOf { u -> u.objetivos.count { it.asignado } }
        val totalObjetivos = vm.unidades.sumOf { it.objetivos.size }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        "Objetivos para tu curso",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        if (vm.unidades.isEmpty()) "Aún no hay objetivos autorizados por UTP"
                        else "$totalAsignados de $totalObjetivos objetivos asignados a tu curso",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            vm.errorAccion?.let {
                item { AvisoError(it) }
            }

            items(vm.unidades, key = { "${it.asignatura}-${it.unidad}" }) { u ->
                GrupoUnidad(u, onAlternar = vm::alternarAsignacion, onCambiarIntentos = vm::cambiarIntentos)
            }
        }
    }
}

@Composable
private fun GrupoUnidad(
    u: UnidadDocenteDto,
    onAlternar: (Int, Boolean) -> Unit,
    onCambiarIntentos: (UnidadDocenteDto, Int, Int) -> Unit
) {
    val asignados = u.objetivos.count { it.asignado }
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            EncabezadoGrupo(
                color = u.asignatura.colorTema,
                titulo = u.asignatura.nombre,
                subtitulo = u.unidad,
                conteo = "$asignados/${u.objetivos.size} asignados"
            )

            HorizontalDivider()

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Stepper(
                    etiqueta = "Intentos · prueba",
                    valor = u.maxIntentosPrueba,
                    modifier = Modifier.weight(1f),
                    onCambio = { onCambiarIntentos(u, it, u.maxIntentosActividad) }
                )
                Stepper(
                    etiqueta = "Intentos · actividad",
                    valor = u.maxIntentosActividad,
                    modifier = Modifier.weight(1f),
                    onCambio = { onCambiarIntentos(u, u.maxIntentosPrueba, it) }
                )
            }

            // Una unidad puede traer muchos objetivos: se colapsan para no saturar la pantalla,
            // y se abren solos cuando son pocos (3 o menos).
            var expandido by remember(u.asignatura, u.unidad) { mutableStateOf(u.objetivos.size <= 3) }

            BotonExpandir(
                expandido = expandido,
                onClick = { expandido = !expandido },
                textoExpandir = "Ver objetivos (${u.objetivos.size})",
                textoColapsar = "Ocultar objetivos"
            )

            AnimatedVisibility(visible = expandido) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    u.objetivos.forEachIndexed { i, item ->
                        if (i > 0) HorizontalDivider(Modifier.padding(vertical = 6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CodigoChip(item.objetivo.codigo, u.asignatura.colorTema)
                            Spacer(Modifier.width(10.dp))
                            Text(
                                item.objetivo.descripcion,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f),
                                maxLines = 2
                            )
                            Switch(
                                checked = item.asignado,
                                onCheckedChange = { onAlternar(item.objetivo.id, it) }
                            )
                        }
                    }
                }
            }
        }
    }
}

/** Contador en forma de pastilla: menos · valor · más, en vez de dos botones sueltos. */
@Composable
fun Stepper(etiqueta: String, valor: Int, modifier: Modifier = Modifier, min: Int = 1, max: Int = 5, onCambio: (Int) -> Unit) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(etiqueta, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(
            Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(10.dp)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PasoBoton("−", enabled = valor > min, modifier = Modifier.weight(1f)) { onCambio(valor - 1) }
            Text(
                "$valor",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            PasoBoton("+", enabled = valor < max, modifier = Modifier.weight(1f)) { onCambio(valor + 1) }
        }
    }
}

@Composable
private fun PasoBoton(simbolo: String, enabled: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier
            .clickable(enabled = enabled) { onClick() }
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            simbolo,
            style = MaterialTheme.typography.titleMedium,
            color = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        )
    }
}
