package mx.acomo.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.Alignment
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import mx.acomo.app.data.MESES_LARGOS
import mx.acomo.app.data.NivelPrecio
import mx.acomo.app.data.Producto
import mx.acomo.app.data.mesActual
import mx.acomo.app.data.mesesBaratos
import mx.acomo.app.data.nombreVisible
import mx.acomo.app.data.pesos
import mx.acomo.app.data.rangoMeses
import mx.acomo.app.data.resumen
import mx.acomo.app.ui.theme.fondoOscuro
import kotlin.math.abs
import kotlin.math.roundToInt

private val INICIALES = listOf("E", "F", "M", "A", "M", "J", "J", "A", "S", "O", "N", "D")

/** "18 % más barato" / "6 % más caro" / "su precio normal". */
private fun comparacionMes(indice: Double): String {
    val d = ((indice - 1) * 100).roundToInt()
    return when {
        d == 0 -> "a su precio normal"
        d < 0 -> "${abs(d)}% más barato que en el resto del año"
        else -> "$d% más caro que en el resto del año"
    }
}

/** Detalle: en qué meses suele estar barato y cómo está este mes. */
@Composable
fun TarjetaTemporada(indice: List<Double?>, aniosDeHistoria: String) {
    val mes = mesActual()
    val baratos = mesesBaratos(indice)
    Tarjeta {
        TituloTarjeta("Temporada")
        Text(
            if (baratos.isEmpty()) "Su precio cambia poco durante el año."
            else "Suele estar más barato en ${rangoMeses(baratos)}.",
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 4.dp),
        )
        indice[mes]?.let {
            Text(
                "En ${MESES_LARGOS[mes]} suele estar ${comparacionMes(it)}.",
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        BarrasMeses(indice, mes, Modifier.padding(top = 12.dp))
        Text(
            "Toca una barra o usa las flechas para ver cada mes. Hacia abajo: meses en que suele estar más barato. " +
                "Con $aniosDeHistoria de precios del SNIIM.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}

/** "enero: 12 % más barato", para TalkBack y para el mes tocado. */
private fun textoMes(i: Int, v: Double?): String {
    if (v == null) return "${MESES_LARGOS[i]}: sin datos"
    val d = ((v - 1) * 100).roundToInt()
    return when {
        d == 0 -> "${MESES_LARGOS[i]}: precio normal"
        d < 0 -> "${MESES_LARGOS[i]}: ${abs(d)}% más barato"
        else -> "${MESES_LARGOS[i]}: $d% más caro"
    }
}

/** 12 barras divergentes desde la línea del precio normal; el mes actual va resaltado. Al tocar una, se dice el mes. */
@Composable
private fun BarrasMeses(indice: List<Double?>, mes: Int, modifier: Modifier) {
    val oscuro = fondoOscuro()
    val linea = MaterialTheme.colorScheme.outline
    // outline (no outlineVariant): el punto de "sin datos" también tiene contraste ≥ 3:1.
    val sinDato = MaterialTheme.colorScheme.outline
    val borde = MaterialTheme.colorScheme.outline
    val resalte = MaterialTheme.colorScheme.onSurface
    var tocado by remember(indice) { mutableStateOf(mes) }
    val baratos = mesesBaratos(indice)
    val descripcion = "Barras del precio de cada mes comparado con el resto del año. " +
        (if (baratos.isEmpty()) "Cambia poco durante el año." else "Más barato en ${rangoMeses(baratos)}.") +
        " Usa los botones de mes anterior y siguiente para recorrerlas."
    Column(modifier) {
        Canvas(
            Modifier.fillMaxWidth().height(96.dp)
                .clearAndSetSemantics { contentDescription = descripcion }
                .pointerInput(indice) {
                    detectTapGestures { tocado = (it.x / (size.width / 12f)).toInt().coerceIn(0, 11) }
                },
        ) {
            val ancho = size.width / 12
            val barra = ancho * 0.6f
            val medio = size.height / 2
            val tope = 0.30 // ±30 % llena media altura
            // La línea base primero: así no atraviesa el marco del mes elegido.
            drawLine(linea, Offset(0f, medio), Offset(size.width, medio), strokeWidth = 1.dp.toPx())
            indice.forEachIndexed { i, v ->
                val x = i * ancho + (ancho - barra) / 2
                if (v == null) {
                    drawCircle(sinDato, radius = 3.dp.toPx(), center = Offset(x + barra / 2, medio))
                    return@forEachIndexed
                }
                val d = (v - 1).coerceIn(-tope, tope)
                val alto = maxOf((abs(d) / tope * (medio - 4.dp.toPx())).toFloat(), 2.dp.toPx())
                val y = if (d < 0) medio else medio - alto
                val color = ColoresMapa.de(NivelPrecio.de(d * 100), oscuro)
                drawRoundRect(color, Offset(x, y), Size(barra, alto), CornerRadius(3.dp.toPx()))
                // Borde fino: las barras claras no se pierden en el fondo.
                drawRoundRect(borde, Offset(x, y), Size(barra, alto), CornerRadius(3.dp.toPx()), style = Stroke(1.dp.toPx()))
                if (i == tocado) {
                    drawRoundRect(
                        resalte, Offset(x - 3.dp.toPx(), y - 3.dp.toPx()),
                        Size(barra + 6.dp.toPx(), alto + 6.dp.toPx()), CornerRadius(5.dp.toPx()),
                        style = Stroke(2.dp.toPx()),
                    )
                }
            }
        }
        // Iniciales del eje (decorativas, ocultas a TalkBack): crecen con la letra del sistema solo hasta 1.3,
        // para que las 12 quepan en su columna de ~24 dp.
        val densidad = LocalDensity.current
        val tamanoInicial = MaterialTheme.typography.labelMedium.fontSize * (minOf(densidad.fontScale, 1.3f) / densidad.fontScale)
        Row(Modifier.fillMaxWidth().clearAndSetSemantics {}) {
            INICIALES.forEachIndexed { i, letra ->
                Text(
                    letra,
                    Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelMedium,
                    fontSize = tamanoInicial,
                    fontWeight = if (i == tocado) FontWeight.Black else FontWeight.Normal,
                    color = if (i == tocado) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        // Botones de 48 dp para recorrer mes a mes (las barras miden ~24 dp y TalkBack no las puede enfocar una por una).
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
            IconButton(onClick = { tocado = (tocado + 11) % 12 }) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Mes anterior")
            }
            Text(
                textoMes(tocado, indice[tocado]).replaceFirstChar { it.uppercase() } + if (tocado == mes) " (este mes)" else "",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f).semantics { liveRegion = LiveRegionMode.Polite },
            )
            IconButton(onClick = { tocado = (tocado + 1) % 12 }) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Mes siguiente")
            }
        }
    }
}

/** Lista: "De temporada en noviembre", tarjetas horizontales. */
@Composable
fun SeccionTemporada(
    productos: List<Pair<Producto, Double>>,
    onAbrir: (String) -> Unit,
    enMandado: Set<String> = emptySet(),
    onAgregar: ((Producto) -> Unit)? = null,
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(productos, key = { "t-" + it.first.id }) { (p, indice) ->
            Card(
                onClick = { onAbrir(p.id) },
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                ),
                modifier = Modifier.widthIn(min = 160.dp * escalaTarjeta(), max = 200.dp * escalaTarjeta()),
            ) {
                Box {
                Column(Modifier.padding(14.dp)) {
                    InsigniaProducto(p, tamano = 48.dp, fondo = fondoInsignia())
                    Spacer(Modifier.height(10.dp))
                    Text(
                        p.nombreVisible,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 3,
                        minLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    p.resumen()?.let {
                        val justo = "hasta ${mx.acomo.app.data.pesosRedondo(it.actual.frec * mx.acomo.app.data.factorMenudeo(p.categoria))}${if (p.unidad == "pz") "/pza" else "/kg"}"
                        Text(
                            justo,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.leerComo(hablado(justo)),
                        )
                    }
                    Text(
                        "Suele bajar ${abs(((indice - 1) * 100).roundToInt())}% este mes",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                if (onAgregar != null) {
                    BotonCarritoTarjeta(p.nombreVisible, p.id in enMandado, { onAgregar(p) }, Modifier.align(Alignment.TopEnd).padding(6.dp))
                }
                }
            }
        }
    }
}
