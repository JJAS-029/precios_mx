package mx.acomo.app.ui

import androidx.compose.foundation.layout.Row

import androidx.compose.material.icons.outlined.Email
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults

import androidx.compose.material3.ListItemDefaults

import androidx.compose.ui.semantics.contentDescription

import androidx.compose.ui.semantics.semantics

import androidx.compose.ui.semantics.heading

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
import mx.acomo.app.data.factorMenudeo
import mx.acomo.app.data.RegistroPrecio
import mx.acomo.app.data.Semaforo
import mx.acomo.app.data.fechaCorta
import mx.acomo.app.data.pesos
import mx.acomo.app.data.pesosRedondo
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
    /** id de la central elegida ahora: si un precio es de otra, la fila dice de cuál. */
    mercadoActual: String? = null,
    /** id -> ciudad, para decir "en Toluca" en las filas de otra central. */
    ciudades: Map<String, String> = emptyMap(),
    /** id de producto -> categoría, para el precio justo (el margen cambia en huevo, pollo y chiles secos). */
    categorias: Map<String, String> = emptyMap(),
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
                title = { Text("Mis precios", modifier = Modifier.semantics { heading() }) },
                navigationIcon = { BotonVolver(onVolver) },
                actions = {
                    if (registros.isNotEmpty()) {
                        // Con el sobre se entiende que abre el correo (antes solo decía "Enviar").
                        TextButton(onClick = { enviarTabla(contexto, registrosCsv(registros, mercados)) }) {
                            Icon(Icons.Outlined.Email, contentDescription = null, Modifier.size(ButtonDefaults.IconSize))
                            Spacer(Modifier.width(6.dp))
                            Text("Enviar", Modifier.clearAndSetSemantics { contentDescription = "Enviar mis precios por correo" })
                        }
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
            item { Resumen(registros, categorias) }
            items(registros.sortedByDescending { it.id }, key = { it.id }) { r ->
                ListItem(
                    leadingContent = { Punto(r.semaforo) },
                    headlineContent = { Text(r.producto, maxLines = 2) },
                    supportingContent = {
                        val lugar = if (r.lugar.isBlank()) "" else " · ${r.lugar}"
                        // Si el precio se comparó con otra central (la persona cambió de ciudad), se dice cuál.
                        val otra = if (mercadoActual != null && r.mercado != mercadoActual) ciudades[r.mercado]?.let { " en $it" }.orEmpty() else ""
                        Column {
                            // El precio a la izquierda, bajo el nombre (a la derecha partía las líneas de abajo).
                            Text(
                                "${pesos(r.precio)}${r.sufijo}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.leerComo("pagaste ${pesos(r.precio)} ${r.elUnidad}"),
                            )
                            Text("${veredicto(r.semaforo, r.factor)} · ${fechaCorta(r.fecha)}$lugar")
                            // Contra lo justo, como en el semáforo (contra el mayoreo, un precio justo sonaba a abuso).
                            val justo = r.mayoreo * factorMenudeo(categorias[r.productoId].orEmpty())
                            Text(
                                "Lo justo$otra era hasta ${pesosRedondo(justo)} ${r.elUnidad} · ${contraJusto(r.precio / justo)} · mayoreo ${pesos(r.mayoreo)}",
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    },
                    trailingContent = {
                        IconButton(onClick = { aBorrar = r }) { Icon(Icons.Outlined.Delete, contentDescription = "Borrar precio de ${r.producto}") }
                    },
                    colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surface),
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
            text = { Text("${r.producto}, ${pesos(r.precio)} ${r.elUnidad}, del ${fechaCorta(r.fecha)}") },
            confirmButton = {
                TextButton(onClick = { onBorrar(r.id); aBorrar = null }) { Text("Borrar") }
            },
            dismissButton = { TextButton(onClick = { aBorrar = null }) { Text("Cancelar") } },
        )
    }
}

@Composable
private fun Resumen(registros: List<RegistroPrecio>, categorias: Map<String, String>) {
    val promedio = registros.map { it.precio / (it.mayoreo * factorMenudeo(categorias[it.productoId].orEmpty())) }.average()
    val justos = registros.count { it.semaforo == Semaforo.VERDE }
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        modifier = Modifier.fillMaxWidth().padding(16.dp),
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                if (registros.size == 1) "1 precio guardado" else "${registros.size} precios guardados",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.semantics { heading() },
            )
            // Primero si fue justo; luego la comparación con el mayoreo (pagar más que el mayoreo es normal).
            Text(
                // Con un solo precio no se habla de "promedio".
                if (registros.size == 1) {
                    // "Fue un precio justo: dentro de lo justo" se repetía: si fue justo basta con decirlo.
                    if (justos == 1) "Fue un precio justo." else "No fue un precio justo: ${contraJusto(promedio)}."
                } else {
                    "$justos de ${registros.size} fueron precios justos. En promedio, ${contraJusto(promedio)}."
                },
            )
            Text(
                "Con \"Enviar\" (arriba) se abre tu correo para mandarnos estos precios (a ${CORREO_APP}). Nos ayudan a ajustar el " +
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

/** precio / lo justo -> "23% arriba de lo justo" o "dentro de lo justo". */
private fun contraJusto(factor: Double): String {
    val pct = ((factor - 1) * 100).roundToInt()
    return when {
        pct > 0 -> "$pct% arriba de lo justo"
        else -> "dentro de lo justo"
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
