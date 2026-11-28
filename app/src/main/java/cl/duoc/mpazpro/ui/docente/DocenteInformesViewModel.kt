package cl.duoc.mpazpro.ui.docente

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.mpazpro.data.remote.ApiResult
import cl.duoc.mpazpro.data.remote.dto.InformeDto
import cl.duoc.mpazpro.data.repository.DocenteRepository
import kotlinx.coroutines.launch

/** PDF ya descargado, a la espera de que el docente elija dónde guardarlo. */
class PdfListo(val informeId: Int, val bytes: ByteArray)

class DocenteInformesViewModel(
    private val repo: DocenteRepository = DocenteRepository()
) : ViewModel() {

    var informes by mutableStateOf<List<InformeDto>>(emptyList())
        private set
    var cargando by mutableStateOf(true)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var errorAccion by mutableStateOf<String?>(null)
        private set
    var pdf by mutableStateOf<PdfListo?>(null)
        private set
    var descargando by mutableStateOf<Int?>(null)
        private set

    fun cargar() {
        viewModelScope.launch {
            if (informes.isEmpty()) cargando = true
            error = null
            when (val r = repo.informes()) {
                is ApiResult.Exito -> informes = r.datos
                is ApiResult.Fallo -> {
                    informes = emptyList()
                    error = r.mensaje
                }
            }
            cargando = false
        }
    }

    fun validar(informeId: Int) {
        viewModelScope.launch {
            errorAccion = null
            when (val r = repo.validarInforme(informeId)) {
                is ApiResult.Exito -> informes = informes.map { if (it.id == informeId) r.datos else it }
                is ApiResult.Fallo -> errorAccion = r.mensaje
            }
        }
    }

    fun descargarPdf(informeId: Int) {
        if (descargando != null) return
        viewModelScope.launch {
            errorAccion = null
            descargando = informeId
            when (val r = repo.informePdf(informeId)) {
                is ApiResult.Exito -> pdf = PdfListo(informeId, r.datos)
                is ApiResult.Fallo -> errorAccion = r.mensaje
            }
            descargando = null
        }
    }

    fun pdfEntregado() {
        pdf = null
    }

    fun comoCsv(): String {
        val encabezado = "Estudiante,Asignatura,Unidad,OA,Intento,Correctas,Incorrectas,Porcentaje," +
                "Clasificacion,Fecha,Estado,Docente responsable"
        val filas = informes.joinToString("\n") { i ->
            listOf(
                i.alumno, i.asignatura.nombre, i.unidad, i.codigoOa, i.intento.toString(),
                i.correctas.toString(), i.incorrectas.toString(), i.porcentaje.toString(),
                i.clasificacion.etiqueta, i.fecha, i.estado.etiqueta, i.docenteResponsable ?: ""
            ).joinToString(",") { "\"${it.replace("\"", "\"\"")}\"" }
        }
        return "﻿$encabezado\n$filas"   // el BOM hace que Excel lea bien las tildes
    }
}
