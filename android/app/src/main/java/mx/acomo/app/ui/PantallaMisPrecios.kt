package mx.acomo.app.ui

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import mx.acomo.app.data.RegistroPrecio
import mx.acomo.app.data.Semaforo
import mx.acomo.app.data.fechaCorta
import mx.acomo.app.data.pesos
import mx.acomo.app.data.registrosCsv
import mx.acomo.app.ui.theme.ColoresSemaforo
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.Icon
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.ui.semantics.clearAndSetSemantics
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaMisPrecios(
    registros: List<RegistroPrecio>,
    mercados: Map<String, String>,
    onBorrar: (Long) -> Unit,
    onAbrirProducto: (String) -> Unit,
    onVerProductos: () -> Unit,
    onVolver: () -> Unit,
) {
    val contexto = LocalContext.current
    var aBorrar by remember { mutableStateOf<RegistroPrecio?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mis precios") },
                navigationIcon = { BotonVolver(onVolver) },
                actions = {
                    if (registros.isNotEmpty()) {
                        TextButton(onClick = { enviarTabla(contexto, registrosCsv(registros, mercados)) }) { Text("Enviar tabla") }
                    }
                },
            )
        },
    ) { padding ->
        if (registros.isEmpty()) {
            EstadoVacio(
                icono = Icons.AutoMirrored.Outlined.ReceiptLong,
                titulo = "Aún no guardas precios",
                texto = "Cuando te cobren algo, escribe el precio en el semáforo de ese producto y toca " +
                    "\"Guardar en Mis precios\". Aquí verás lo que pagaste y si fue justo.",
                accion = "Ver productos",
                onAccion = onVerProductos,
                modifier = Modifier.padding(padding),
            )
            return@Scaffold
        }

        LazyColumn(Modifier.padding(padding).fillMaxSize()) {
            item { Resumen(registros) }
            items(registros.sortedByDescending { it.id }, key = { it.id }) { r ->
                ListItem(
                    leadingContent = { Punto(r.semaforo) },
                    headlineContent = { Text(r.producto, maxLines = 2) },
                    supportingContent = {
                        val lugar = if (r.lugar.isBlank()) "" else " · ${r.lugar}"
                        Text("${veredicto(r.semaforo, r.factor)} · ${fechaCorta(r.fecha)}$lugar\nMayoreo ${pesos(r.mayoreo)} · ${sobreMayoreo(r.factor)}")
                    },
                    trailingContent = {
                        Column(horizontalAlignment = Alignment.End) {
                            Text("${pesos(r.precio)}/kg", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            IconButton(onClick = { aBorrar = r }) { Icon(Icons.Outlined.Delete, contentDescription = "Borrar precio de ${r.producto}") }
                        }
                    },
                    modifier = Modifier.clickable(onClickLabel = "Ver precio de hoy") { onAbrirProducto(r.productoId) },
                )
                HorizontalDivider(Modifier.padding(horizontal = 16.dp))
            }
        }
    }

    aBorrar?.let { r ->
        AlertDialog(
            onDismissRequest = { aBorrar = null },
            title = { Text("¿Borrar este precio?") },
            text = { Text("${r.producto}, ${pesos(r.precio)}/kg del ${fechaCorta(r.fecha)}") },
            confirmButton = {
                TextButton(onClick = { onBorrar(r.id); aBorrar = null }) { Text("Borrar") }
            },
            dismissButton = { TextButton(onClick = { aBorrar = null }) { Text("Cancelar") } },
        )
    }
}

@Composable
private fun Resumen(registros: List<RegistroPrecio>) {
    val promedio = registros.map { it.factor }.average()
    Card(Modifier.fillMaxWidth().padding(16.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                if (registros.size == 1) "1 precio guardado" else "${registros.size} precios guardados",
                style = MaterialTheme.typography.titleMedium,
            )
            Text("En promedio pagas ${sobreMayoreo(promedio)}.")
            Text(
                "Con \"Enviar tabla\" nos mandas estos precios por correo (a ${CORREO_APP}). Nos ayudan a ajustar el " +
                    "semáforo con precios reales. No se envía nada más.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** Punto de color decorativo: el veredicto va también en texto. */
@Composable
private fun Punto(semaforo: Semaforo) {
    val color = when (semaforo) {
        Semaforo.VERDE -> ColoresSemaforo.verde
        Semaforo.AMARILLO -> ColoresSemaforo.amarillo
        Semaforo.ROJO -> ColoresSemaforo.rojo
    }
    Box(Modifier.size(14.dp).background(color, CircleShape).clearAndSetSemantics {})
}

private fun veredicto(s: Semaforo, factor: Double) = when (s) {
    Semaforo.VERDE -> if (factor < 1.0) "Muy barato" else "Buen precio"
    Semaforo.AMARILLO -> "Un poco caro"
    Semaforo.ROJO -> "Caro"
}

/** "60 % más que el mayoreo". */
private fun sobreMayoreo(factor: Double): String {
    val pct = ((factor - 1) * 100).roundToInt()
    return when {
        pct > 0 -> "$pct % más que el mayoreo"
        pct < 0 -> "${-pct} % menos que el mayoreo"
        else -> "lo mismo que el mayoreo"
    }
}

private const val CORREO_APP = "ciencia.koala@gmail.com"

/** Abre la app de correo con la tabla dirigida al equipo; si no hay app de correo, el menú de compartir. */
private fun enviarTabla(contexto: android.content.Context, csv: String) {
    val asunto = "Mis precios - ¿A cómo?"
    val correo = Intent(Intent.ACTION_SENDTO, android.net.Uri.parse("mailto:")).apply {
        putExtra(Intent.EXTRA_EMAIL, arrayOf(CORREO_APP))
        putExtra(Intent.EXTRA_SUBJECT, asunto)
        putExtra(Intent.EXTRA_TEXT, csv)
    }
    runCatching { contexto.startActivity(correo) }.onFailure {
        val envio = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_EMAIL, arrayOf(CORREO_APP))
            putExtra(Intent.EXTRA_SUBJECT, asunto)
            putExtra(Intent.EXTRA_TEXT, csv)
        }
        contexto.startActivity(Intent.createChooser(envio, "Enviar mis precios"))
    }
}
