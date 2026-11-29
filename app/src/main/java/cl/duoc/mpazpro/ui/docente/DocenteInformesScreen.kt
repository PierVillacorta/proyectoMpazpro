package cl.duoc.mpazpro.ui.docente

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.mpazpro.data.model.EstadoInforme
import cl.duoc.mpazpro.ui.components.AvisoError
import cl.duoc.mpazpro.ui.components.ClasificacionChip
import cl.duoc.mpazpro.ui.components.CodigoChip
import cl.duoc.mpazpro.ui.components.EstadoChip
import cl.duoc.mpazpro.ui.theme.colorTema

@Composable
fun DocenteInformesScreen() {
    val vm: DocenteInformesViewModel = viewModel()
    val context = LocalContext.current
    LaunchedEffect(Unit) { vm.cargar() }

    val lanzadorCsv = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            context.contentResolver.openOutputStream(uri)?.use { salida ->
                salida.write(vm.comoCsv().toByteArray(Charsets.UTF_8))
            }
            Toast.makeText(context, "Informes guardados", Toast.LENGTH_SHORT).show()
        }
    }

    // Android 10+ guarda directo en Descargas; antes de eso se pide dónde guardar.
    val lanzadorPdf = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        val listo = vm.pdf
        if (uri != null && listo != null) {
            context.contentResolver.openOutputStream(uri)?.use { it.write(listo.bytes) }
            Toast.makeText(context, "Informe guardado", Toast.LENGTH_SHORT).show()
        }
        vm.pdfEntregado()
    }
    val pdf = vm.pdf
    LaunchedEffect(pdf) {
        if (pdf == null) return@LaunchedEffect
        val nombre = "informe-${pdf.informeId}.pdf"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val ok = guardarEnDescargas(context, nombre, pdf.bytes)
            Toast.makeText(
                context,
                if (ok) "Informe guardado en Descargas" else "No se pudo guardar el informe",
                Toast.LENGTH_SHORT
            ).show()
            vm.pdfEntregado()
        } else {
            lanzadorPdf.launch(nombre)
        }
    }

    EstadoDeCarga(vm.cargando, vm.error, onReintentar = { vm.cargar() }) {
        val pendientes = vm.informes.count { it.estado == EstadoInforme.PENDIENTE_VALIDACION }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("Informes", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                    Text(
                        "Se generan por reglas según las respuestas; no son un diagnóstico" +
                                (if (pendientes > 0) " · $pendientes por validar" else ""),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            item {
                OutlinedButton(
                    onClick = { lanzadorCsv.launch("informes_pedagogicos.csv") },
                    enabled = vm.informes.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Descargar todos (CSV)")
                }
            }
            vm.errorAccion?.let {
                item { AvisoError(it) }
            }
            if (vm.informes.isEmpty()) {
                item {
                    Text(
                        "Aún no hay informes generados",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            items(vm.informes, key = { it.id }) { i ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.Top) {
                            Column(Modifier.weight(1f)) {
                                Text(i.alumno, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyLarge)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    CodigoChip(i.codigoOa, i.asignatura.colorTema)
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        "${i.asignatura.nombre} · ${i.unidad} · intento ${i.intento}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            EstadoChip(i.estado)
                        }

                        HorizontalDivider()

                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Metrica("Correctas", "${i.correctas}")
                            Metrica("Incorrectas", "${i.incorrectas}")
                            Metrica("Logro", "${i.porcentaje}%")
                        }

                        ClasificacionChip(i.clasificacion)

                        Text(
                            when (i.estado) {
                                EstadoInforme.VALIDADO -> "Generado el ${i.fecha} · validado por ${i.docenteResponsable}"
                                else -> "Generado el ${i.fecha}"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (i.estado == EstadoInforme.PENDIENTE_VALIDACION) {
                                Button(onClick = { vm.validar(i.id) }, modifier = Modifier.weight(1f)) {
                                    Text("Validar informe")
                                }
                            }
                            OutlinedButton(
                                onClick = { vm.descargarPdf(i.id) },
                                enabled = vm.descargando == null,
                                modifier = if (i.estado == EstadoInforme.PENDIENTE_VALIDACION) Modifier else Modifier.weight(1f)
                            ) {
                                Text(if (vm.descargando == i.id) "Descargando…" else "Descargar PDF")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Metrica(etiqueta: String, valor: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(valor, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
        Text(etiqueta, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@RequiresApi(Build.VERSION_CODES.Q)
private fun guardarEnDescargas(context: Context, nombre: String, bytes: ByteArray): Boolean {
    val resolver = context.contentResolver
    val valores = ContentValues().apply {
        put(MediaStore.Downloads.DISPLAY_NAME, nombre)
        put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
        put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
        put(MediaStore.Downloads.IS_PENDING, 1)
    }
    val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, valores) ?: return false
    return try {
        resolver.openOutputStream(uri)?.use { it.write(bytes) } ?: error("sin salida")
        resolver.update(uri, ContentValues().apply { put(MediaStore.Downloads.IS_PENDING, 0) }, null, null)
        true
    } catch (e: Exception) {
        resolver.delete(uri, null, null)
        false
    }
}
