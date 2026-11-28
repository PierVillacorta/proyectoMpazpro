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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.mpazpro.data.model.Clasificacion
import cl.duoc.mpazpro.data.model.EstadoInforme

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
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                OutlinedButton(
                    onClick = { lanzadorCsv.launch("informes_pedagogicos.csv") },
                    enabled = vm.informes.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("⬇ Descargar informes (CSV)")
                }
            }
            item {
                Text(
                    "Estos informes se generan por reglas según las respuestas correctas e incorrectas. " +
                            "No son un diagnóstico: requieren tu validación.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            vm.errorAccion?.let {
                item { Text(it, color = MaterialTheme.colorScheme.error) }
            }
            if (vm.informes.isEmpty()) {
                item { Text("Aún no hay informes generados") }
            }

            items(vm.informes, key = { it.id }) { i ->
                val colorClasificacion = when (i.clasificacion) {
                    Clasificacion.FORTALEZA -> Color(0xFF2E7D32)
                    Clasificacion.NECESITA_REFUERZO -> MaterialTheme.colorScheme.error
                    Clasificacion.EN_DESARROLLO -> MaterialTheme.colorScheme.onSurface
                }

                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("${i.alumno} · ${i.asignatura.nombre}", fontWeight = FontWeight.Bold)
                        Text(
                            "${i.unidad} · ${i.codigoOa} · intento ${i.intento}",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text("${i.correctas} correctas · ${i.incorrectas} incorrectas · ${i.porcentaje} %")
                        Text(i.clasificacion.etiqueta, color = colorClasificacion, fontWeight = FontWeight.Bold)
                        Text(
                            "Generado: ${i.fecha} · ${i.estado.etiqueta}",
                            style = MaterialTheme.typography.bodySmall
                        )

                        when (i.estado) {
                            EstadoInforme.VALIDADO -> Text(
                                "Validado por ${i.docenteResponsable}",
                                style = MaterialTheme.typography.bodySmall
                            )
                            EstadoInforme.PENDIENTE_VALIDACION -> Button(onClick = { vm.validar(i.id) }) {
                                Text("Validar informe")
                            }
                            EstadoInforme.GENERADO -> Unit
                        }

                        TextButton(
                            onClick = { vm.descargarPdf(i.id) },
                            enabled = vm.descargando == null
                        ) {
                            Text(if (vm.descargando == i.id) "Descargando…" else "⬇ PDF")
                        }
                    }
                }
            }
        }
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
