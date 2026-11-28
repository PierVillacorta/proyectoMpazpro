package cl.duoc.mpazpro.ui.docente

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** Muestra carga / error con reintento; si todo va bien dibuja [contenido]. */
@Composable
fun EstadoDeCarga(
    cargando: Boolean,
    error: String?,
    onReintentar: () -> Unit,
    contenido: @Composable () -> Unit
) {
    when {
        cargando -> Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }

        error != null -> Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(error, color = MaterialTheme.colorScheme.error)
            Spacer(Modifier.height(12.dp))
            Button(onClick = onReintentar) { Text("Reintentar") }
        }

        else -> contenido()
    }
}
