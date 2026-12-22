package mx.acomo.app.ui

import androidx.compose.material3.Icon
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.Icons
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.onClick
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import mx.acomo.app.data.elUnidad
import mx.acomo.app.data.sufijo
import mx.acomo.app.data.Alternativa
import mx.acomo.app.data.Producto
import mx.acomo.app.data.Resumen
import mx.acomo.app.data.SugerenciaCambio
import mx.acomo.app.data.UMBRAL_ALTERNATIVA
import mx.acomo.app.data.UMBRAL_CARO
import mx.acomo.app.data.nombreVisible
import mx.acomo.app.data.pesos
import mx.acomo.app.data.porcentaje

/** ¿Está caro y hay un sustituto que de verdad conviene? (Entonces la tarjeta dice "Está caro, mejor cambia".) */
fun convieneCambiar(resumen: Resumen, alternativas: List<Alternativa>): Boolean =
    alternativas.isNotEmpty() && resumen.vsPromedio >= UMBRAL_CARO && alternativas.first().resumen.vsPromedio <= UMBRAL_ALTERNATIVA

/** En el detalle: otros productos que sirven para lo mismo, del más barato al más caro. */
@Composable
fun TarjetaAlternativas(
    producto: Producto,
    resumen: Resumen,
    alternativas: List<Alternativa>,
    onAbrir: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (alternativas.isEmpty()) return
    val mejor = alternativas.first()
    val conviene = convieneCambiar(resumen, alternativas)
    // Bajo "Está caro, mejor cambia" solo van sustitutos que de verdad convienen (más baratos que este, contra
    // su promedio y en pesos); los demás se quedan para "También te sirve".
    val mostradas = if (conviene) {
        alternativas.filter { it.resumen.vsPromedio <= UMBRAL_ALTERNATIVA && it.resumen.actual.frec <= resumen.actual.frec * 1.2 }
            .ifEmpty { listOf(mejor) }
    } else alternativas
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp),
    ) {
        Column(Modifier.padding(vertical = 16.dp)) {
            TituloTarjeta(
                if (conviene) "Está caro, mejor cambia" else "También te sirve",
                color = if (conviene) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
            if (conviene) {
                Text(
                    "${producto.nombreVisible} está ${contraLoNormal(resumen.vsPromedio)}; " +
                        "${mejor.producto.nombreVisible.lowercase()} está ${contraLoNormal(mejor.resumen.vsPromedio)}.",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 4.dp),
                )
            }
            Spacer(Modifier.height(8.dp))
            mostradas.forEach { a ->
                FilaAlternativa(a.producto, a.resumen, a.motivo) { onAbrir(a.producto.id) }
            }
            Text(
                "Comparado contra el promedio de 8 semanas de cada producto.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 8.dp),
            )
        }
    }
}

@Composable
private fun FilaAlternativa(p: Producto, r: Resumen, motivo: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClickLabel = "Ver precio", onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
    ) {
        InsigniaProducto(p, tamano = 40.dp)
        Spacer(Modifier.width(12.dp))
        // El cambio va bajo el nombre (no a la derecha): con letra grande el nombre quedaba en una palabra por línea.
        // Con letra grande el precio va bajo el nombre: a la derecha lo partía en una palabra por línea.
        val grande = androidx.compose.ui.platform.LocalDensity.current.fontScale >= 1.3f
        val precio: @Composable () -> Unit = {
            Text(
                "hasta ${precioJustoTexto(p, r.actual.frec)}${p.sufijo}",
                fontWeight = FontWeight.Bold,
                modifier = Modifier.leerComo("precio justo hasta ${precioJustoTexto(p, r.actual.frec)} ${p.elUnidad}"),
            )
        }
        Column(Modifier.weight(1f)) {
            Text(p.nombreVisible, fontWeight = FontWeight.Medium, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(motivo, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            VsPromedio(r.vsPromedio)
            if (grande) precio()
        }
        Spacer(Modifier.width(8.dp))
        if (!grande) precio()
        // Flecha: se ve que la fila abre el producto (como en "Está caro, mejor cambia" de Precios).
        Icon(
            Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/**
 * En la lista: "Jitomate bola $115 (+33 %) → mejor tomate verde $12 (-50 %)". Al tocar se abre el sustituto,
 * que es lo que se recomienda.
 */
@Composable
fun SeccionCambios(sugerencias: List<SugerenciaCambio>, onAbrir: (String) -> Unit) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
    ) {
        Column(Modifier.padding(vertical = 8.dp)) {
            sugerencias.forEach { s ->
                val alt = s.alternativa
                Row(
                    Modifier.fillMaxWidth()
                        .clickable(onClickLabel = "Ver ${alt.producto.nombreVisible}") { onAbrir(alt.producto.id) }
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                        .clearAndSetSemantics {
                            contentDescription = "${s.caro.nombreVisible} está caro, hasta ${precioJustoTexto(s.caro, s.resumenCaro.actual.frec)} ${s.caro.elUnidad}. " +
                                "Mejor ${alt.producto.nombreVisible}, hasta ${precioJustoTexto(alt.producto, alt.resumen.actual.frec)} ${alt.producto.elUnidad}."
                            role = Role.Button
                            onClick(label = "ver ${alt.producto.nombreVisible}") { onAbrir(alt.producto.id); true }
                        },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    InsigniaProducto(alt.producto, tamano = 40.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            // Mismo precio que el resto de la pantalla (justo en el puesto), no el de mayoreo.
                            "${s.caro.nombreVisible} hasta ${precioJustoTexto(s.caro, s.resumenCaro.actual.frec)}${s.caro.sufijo}",
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        VsPromedio(s.resumenCaro.vsPromedio)
                        Text(
                            "Mejor: ${alt.producto.nombreVisible} hasta ${precioJustoTexto(alt.producto, alt.resumen.actual.frec)}${alt.producto.sufijo}",
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                        VsPromedio(alt.resumen.vsPromedio)
                    }
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

/** "▲ +25 % contra su promedio" en rojo o "▼ -30 % contra su promedio" en verde. */
@Composable
private fun VsPromedio(valor: Double) {
    val texto = when {
        valor >= 0.5 -> "▲ ${porcentaje(valor)} contra su promedio"
        valor <= -0.5 -> "▼ ${porcentaje(valor)} contra su promedio"
        else -> "= en su promedio"
    }
    val color = when {
        valor >= 0.5 -> mx.acomo.app.ui.theme.ColorSube
        valor <= -0.5 -> mx.acomo.app.ui.theme.ColorBaja
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val hablado = when {
        valor >= 0.5 -> "${porcentaje(valor).removePrefix("+")} arriba de su promedio"
        valor <= -0.5 -> "${porcentaje(valor).removePrefix("-")} abajo de su promedio"
        else -> "en su promedio"
    }.replace("%", " por ciento")
    Text(
        texto, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = color,
        modifier = Modifier.leerComo(hablado),
    )
}

/** "$106": precio justo en el puesto (mayoreo más el margen de menudeo), redondeado. */
internal fun precioJustoTexto(p: Producto, mayoreo: Double): String =
    mx.acomo.app.data.pesosRedondo(mayoreo * mx.acomo.app.data.factorMenudeo(p.categoria))
