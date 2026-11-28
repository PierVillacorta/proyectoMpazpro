package cl.duoc.mpazpro.ui.docente

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.mpazpro.data.model.*
import cl.duoc.mpazpro.ui.components.AppScaffold

@Composable
fun CrearObjetivoScreen(onBack: () -> Unit) {
    val vm: CrearObjetivoViewModel = viewModel()

    AppScaffold(titulo = "Nuevo objetivo", onBack = onBack) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Seccion("Objetivo de aprendizaje")
            Text("Asignatura", style = MaterialTheme.typography.labelLarge)
            Asignatura.entries.forEach { a ->
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = vm.asignatura == a, onClick = { vm.asignatura = a })
                    Text(a.nombre)
                }
            }
            Campo("Unidad", vm.unidad, 50) { vm.unidad = it }
            Campo("Código (ej. OA 4)", vm.codigo, 30) { vm.codigo = it }
            Campo("Descripción", vm.descripcion, 1000, lineas = 3) { vm.descripcion = it }
            Campo("Eje", vm.eje, 100) { vm.eje = it }
            Campo("Texto escolar (opcional)", vm.textoEscolar, 200) { vm.textoEscolar = it }

            Seccion("Contenido")
            Campo("Título", vm.cTitulo, 150) { vm.cTitulo = it }
            Campo("Explicación", vm.cExplicacion, 2000, lineas = 4) { vm.cExplicacion = it }
            Campo("Ejemplo", vm.cEjemplo, 500, lineas = 2) { vm.cEjemplo = it }
            Selector("Origen del material", OrigenMaterial.entries, vm.cOrigen, { it.etiqueta }) {
                vm.cOrigen = it
            }

            Seccion("Pregunta de la prueba")
            Campo("Enunciado", vm.pEnunciado, 500, lineas = 2) { vm.pEnunciado = it }
            Campo("Alternativa A", vm.pA, 200) { vm.pA = it }
            Campo("Alternativa B", vm.pB, 200) { vm.pB = it }
            Campo("Alternativa C", vm.pC, 200) { vm.pC = it }
            Campo("Alternativa D", vm.pD, 200) { vm.pD = it }
            Selector("Respuesta correcta", Opcion.entries, vm.pCorrecta, { it.name }) { vm.pCorrecta = it }
            Selector("Dificultad", Dificultad.entries, vm.pDificultad, { it.name.lowercase().replaceFirstChar(Char::uppercase) }) {
                vm.pDificultad = it
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Agregar actividad o desafío", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                Switch(checked = vm.conActividad, onCheckedChange = { vm.conActividad = it })
            }
            if (vm.conActividad) {
                Campo("Título", vm.aTitulo, 150) { vm.aTitulo = it }
                Selector("Tipo", TipoActividad.entries, vm.aTipo, { it.etiqueta }) { vm.aTipo = it }
                Campo("Enunciado", vm.aEnunciado, 500, lineas = 2) { vm.aEnunciado = it }
                Campo("Alternativa A", vm.aA, 200) { vm.aA = it }
                Campo("Alternativa B", vm.aB, 200) { vm.aB = it }
                Campo("Alternativa C", vm.aC, 200) { vm.aC = it }
                Campo("Alternativa D", vm.aD, 200) { vm.aD = it }
                Selector("Respuesta correcta", Opcion.entries, vm.aCorrecta, { it.name }) { vm.aCorrecta = it }
                Selector("Dificultad", Dificultad.entries, vm.aDificultad, { it.name.lowercase().replaceFirstChar(Char::uppercase) }) {
                    vm.aDificultad = it
                }
            }

            vm.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

            Button(
                onClick = { vm.guardar(onCreado = onBack) },
                enabled = !vm.guardando,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (vm.guardando) {
                    CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Text("Guardar como borrador")
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun Seccion(titulo: String) {
    Text(titulo, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
}

@Composable
private fun Campo(
    etiqueta: String,
    valor: String,
    max: Int,
    lineas: Int = 1,
    onCambio: (String) -> Unit
) {
    OutlinedTextField(
        value = valor,
        onValueChange = { onCambio(it.take(max)) },
        label = { Text(etiqueta) },
        minLines = lineas,
        supportingText = if (lineas > 1) ({ Text("${valor.length}/$max") }) else null,
        modifier = Modifier.fillMaxWidth()
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun <T> Selector(
    titulo: String,
    opciones: List<T>,
    seleccionada: T,
    etiqueta: (T) -> String,
    onSelect: (T) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(titulo, style = MaterialTheme.typography.labelLarge)
        Row(
            Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            opciones.forEach { o ->
                FilterChip(
                    selected = o == seleccionada,
                    onClick = { onSelect(o) },
                    label = { Text(etiqueta(o)) }
                )
            }
        }
    }
}
