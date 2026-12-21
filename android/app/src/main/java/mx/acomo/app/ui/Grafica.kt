package mx.acomo.app.ui

import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Alignment
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import mx.acomo.app.data.PrecioSemana
import mx.acomo.app.data.Producto
import mx.acomo.app.data.etiquetaCorta
import mx.acomo.app.data.etiquetaSemana
import mx.acomo.app.data.lunesDeSemana
import mx.acomo.app.data.pesos
import mx.acomo.app.data.porcentaje
import mx.acomo.app.data.serieUltimas
import kotlin.math.roundToInt

/** Periodos de la gráfica, en semanas. */
enum class Periodo(val etiqueta: String, val semanas: Int, val texto: String) {
    MES("1 mes", 5, "el último mes"),
    TRIMESTRE("3 meses", 13, "los últimos 3 meses"),
    SEMESTRE("6 meses", 26, "los últimos 6 meses"),
    ANIO("1 año", 52, "el último año"),
}

/** Tarjeta con selector de periodo, resumen de la tendencia y la gráfica. */
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun TarjetaGrafica(producto: Producto, mercado: String) {
    var periodo by rememberSaveable(producto.id) { mutableStateOf(Periodo.TRIMESTRE) }
    val serie = remember(producto, periodo) { producto.serieUltimas(periodo.semanas) }
    Tarjeta {
        TituloTarjeta("Mayoreo: ¿cómo ha cambiado en $mercado?")
        // Chips con palomita (como en "¿Cuánto te cobran?"): con letra grande bajan de línea en vez de recortarse.
        FlowRow(
            Modifier.fillMaxWidth().padding(top = 8.dp).selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Periodo.entries.forEach { p ->
                FilterChip(
                    selected = p == periodo,
                    onClick = { periodo = p },
                    label = { Text(p.etiqueta) },
                    leadingIcon = if (p == periodo) ({ Icon(Icons.Filled.Check, null, Modifier.size(FilterChipDefaults.IconSize)) }) else null,
                    modifier = Modifier.semantics { role = Role.RadioButton },
                )
            }
        }
        if (serie.size >= 2) {
            val cambio = (serie.last().frec / serie.first().frec - 1) * 100
            val verbo = when {
                cambio.roundToInt() == 0 -> "se mantuvo"
                cambio > 0 -> "subió ${porcentaje(cambio).removePrefix("+")}"
                else -> "bajó ${porcentaje(cambio).removePrefix("-")}"
            }
            val inicio = serie.first().frec
            val fin = serie.last().frec
            val alto = serie.maxOf { it.frec }
            val bajo = serie.minOf { it.frec }
            // Si empieza y termina igual pero en medio se movió mucho, se dice (si no, "de $7 a $7" suena roto).
            val vaiven = when {
                alto > maxOf(inicio, fin) * 1.2 -> ", aunque llegó a ${pesos(alto)}"
                bajo < minOf(inicio, fin) * 0.8 -> ", aunque bajó hasta ${pesos(bajo)}"
                else -> ""
            }
            Text(
                if (cambio.roundToInt() == 0) "En ${periodo.texto} terminó igual que empezó: ${pesos(fin)}/kg$vaiven."
                else "En ${periodo.texto} $verbo: de ${pesos(inicio)} a ${pesos(fin)}/kg$vaiven.",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 12.dp).semantics { liveRegion = LiveRegionMode.Polite },
            )
            if (periodo == Periodo.ANIO) {
                Text(
                    "En un año, la inflación general sube los precios alrededor de 4 %.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        GraficaPrecios(serie, Modifier.padding(top = 8.dp))
    }
}

/**
 * Línea del precio frecuente semanal, con una banda sombreada del rango mínimo–máximo.
 * Tocar o deslizar sobre la gráfica muestra el precio de esa semana.
 */
@Composable
fun GraficaPrecios(serie: List<PrecioSemana>, modifier: Modifier = Modifier) {
    if (serie.size < 2) {
        Text(
            "Aún no hay suficientes semanas para graficar.",
            style = MaterialTheme.typography.bodySmall,
            modifier = modifier,
        )
        return
    }
    val bajos = serie.map { it.min ?: it.frec }
    val altos = serie.map { it.max ?: it.frec }
    val yMin = bajos.min()
    val yMax = altos.max().let { if (it - yMin < 1.0) yMin + 1.0 else it }
    var elegido by remember(serie) { mutableStateOf<Int?>(null) }

    val linea = MaterialTheme.colorScheme.primary
    val banda = linea.copy(alpha = 0.22f)
    val ejes = MaterialTheme.colorScheme.outlineVariant
    val guia = MaterialTheme.colorScheme.onSurfaceVariant
    val anillo = MaterialTheme.colorScheme.surfaceContainer

    Column(modifier) {
        // Lectura de la semana tocada (o de la última), con flechas para recorrer semana por semana.
        val i = elegido ?: serie.lastIndex
        val s = serie[i]
        val rango = if (s.min != null && s.max != null && s.min != s.max) " · rango ${pesos(s.min)}–${pesos(s.max)}" else ""
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { elegido = (i - 1).coerceAtLeast(0) }, enabled = i > 0) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Semana anterior")
            }
            Text(
                "Semana del ${etiquetaSemana(s.semana)}: ${pesos(s.frec)}/kg$rango",
                style = MaterialTheme.typography.labelLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f).semantics { liveRegion = LiveRegionMode.Polite },
            )
            IconButton(onClick = { elegido = (i + 1).coerceAtMost(serie.lastIndex) }, enabled = i < serie.lastIndex) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Semana siguiente")
            }
        }
        Text(pesos(yMax), style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(top = 4.dp))
        val resumen = "Gráfica de ${serie.size} semanas. Precio más bajo ${pesos(bajos.min())}, más alto ${pesos(altos.max())}. " +
            "Usa los botones de semana anterior y siguiente para recorrerla."
        Canvas(
            Modifier
                .fillMaxWidth()
                .height(160.dp)
                .clearAndSetSemantics { contentDescription = resumen }
                .pointerInput(serie) {
                    val margen = 8.dp.toPx()
                    fun indice(x: Float) = (((x - margen) / (size.width - 2 * margen)) * (serie.size - 1)).roundToInt().coerceIn(0, serie.lastIndex)
                    detectTapGestures { elegido = indice(it.x) }
                }
                .pointerInput(serie) {
                    val margen = 8.dp.toPx()
                    fun indice(x: Float) = (((x - margen) / (size.width - 2 * margen)) * (serie.size - 1)).roundToInt().coerceIn(0, serie.lastIndex)
                    detectDragGestures(onDragEnd = {}) { cambio, _ -> elegido = indice(cambio.position.x) }
                },
        ) {
            // Margen a los lados para que el punto de la primera y la última semana no se corte.
            val margen = 8.dp.toPx()
            val paso = (size.width - 2 * margen) / (serie.size - 1)
            fun x(i: Int) = margen + i * paso
            fun y(v: Double) = (margen + (size.height - 2 * margen) * (1 - (v - yMin) / (yMax - yMin))).toFloat()

            drawLine(ejes, Offset(0f, size.height), Offset(size.width, size.height))
            drawLine(ejes, Offset(0f, 0f), Offset(size.width, 0f))

            val rangoPath = Path().apply {
                moveTo(x(0), y(altos[0]))
                for (k in 1 until serie.size) lineTo(x(k), y(altos[k]))
                for (k in serie.indices.reversed()) lineTo(x(k), y(bajos[k]))
                close()
            }
            drawPath(rangoPath, banda)
            // Bordes de la franja con contraste suficiente (la franja sola es muy tenue al sol).
            val borde = Stroke(width = 1.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f)))
            drawPath(Path().apply { moveTo(x(0), y(altos[0])); for (k in 1 until serie.size) lineTo(x(k), y(altos[k])) }, guia, style = borde)
            drawPath(Path().apply { moveTo(x(0), y(bajos[0])); for (k in 1 until serie.size) lineTo(x(k), y(bajos[k])) }, guia, style = borde)

            val frec = Path().apply {
                moveTo(x(0), y(serie[0].frec))
                for (k in 1 until serie.size) lineTo(x(k), y(serie[k].frec))
            }
            val grosor = if (serie.size > 30) 2.dp else 3.dp
            drawPath(frec, linea, style = Stroke(width = grosor.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))

            val punto = Offset(x(i), y(serie[i].frec))
            if (elegido != null) drawLine(guia, Offset(punto.x, 0f), Offset(punto.x, size.height), strokeWidth = 1.dp.toPx())
            drawCircle(anillo, radius = 7.dp.toPx(), center = punto)
            drawCircle(linea, radius = 5.dp.toPx(), center = punto)
        }
        Text(pesos(yMin), style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(bottom = 4.dp))
        // Con el año si el periodo cruza de un año a otro ("17 nov 2025" … "9 nov 2026").
        val anio = { s: String -> lunesDeSemana(s).year }
        val conAnio = anio(serie.first().semana) != anio(serie.last().semana)
        fun etiqueta(s: String) = etiquetaCorta(s) + if (conAnio) " ${anio(s)}" else ""
        Row(Modifier.fillMaxWidth()) {
            Text(etiqueta(serie.first().semana), style = MaterialTheme.typography.labelSmall)
            Spacer(Modifier.weight(1f))
            Text(etiqueta(serie.last().semana), style = MaterialTheme.typography.labelSmall)
        }
        Text(
            "Toca o desliza sobre la gráfica para ver cada semana. La línea es el precio más común; " +
                "la franja sombreada va del mínimo al máximo.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}
