package mx.acomo.app.ui

import android.content.Context
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.material.icons.filled.Check
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import kotlin.math.hypot
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import mx.acomo.app.data.Indice
import mx.acomo.app.data.MapaEstados
import mx.acomo.app.data.Mercado
import mx.acomo.app.data.NivelPrecio
import mx.acomo.app.data.PrecioEstado
import mx.acomo.app.data.PreciosPais
import mx.acomo.app.data.estadoEn
import mx.acomo.app.data.pesos
import mx.acomo.app.data.porcentaje
import mx.acomo.app.data.preciosPorEstado
import mx.acomo.app.ui.theme.fondoOscuro
import kotlin.math.roundToInt

/**
 * Escala divergente (azul = más barato, rojo = más caro, gris = como en el país), de ColorBrewer RdBu:
 * se distingue con cualquier tipo de daltonismo, a diferencia de verde contra rojo.
 */
internal object ColoresMapa {
    private val claro = listOf(0xFF2166AC, 0xFF92C5DE, 0xFFC9C6BC, 0xFFF4A582, 0xFFB2182B)
    private val oscuro = listOf(0xFF4393C3, 0xFF92C5DE, 0xFF57564F, 0xFFF4A582, 0xFFD6604D)

    fun de(nivel: NivelPrecio, oscuro: Boolean): Color =
        Color((if (oscuro) this.oscuro else claro)[nivel.ordinal])
}

private var mapaEnMemoria: MapaEstados? = null

private suspend fun cargarMapa(contexto: Context): MapaEstados = mapaEnMemoria ?: withContext(Dispatchers.IO) {
    val texto = contexto.assets.open("estados.json").bufferedReader().use { it.readText() }
    Json { ignoreUnknownKeys = true }.decodeFromString<MapaEstados>(texto)
}.also { mapaEnMemoria = it }

/** Mapa de México con el precio del producto por estado o por central. No se muestra si hay muy pocos mercados. */
@Composable
fun TarjetaMapa(indice: Indice, productoId: String, mercado: Mercado, unidad: String = "kg") {
    val pais = remember(indice, productoId, unidad) { indice.preciosPorEstado(productoId, unidad) } ?: return
    val contexto = LocalContext.current
    val mapa by produceState(mapaEnMemoria, contexto) { if (value == null) value = runCatching { cargarMapa(contexto) }.getOrNull() }
    val m = mapa ?: return
    var porCentral by rememberSaveable { mutableStateOf(false) }
    var estadoElegido by rememberSaveable(productoId) { mutableStateOf(mercado.estado) }
    var centralElegida by rememberSaveable(productoId) { mutableStateOf(mercado.id) }
    var verLista by rememberSaveable(productoId) { mutableStateOf(false) }
    val oscuro = fondoOscuro()

    Tarjeta {
        TituloTarjeta("Mayoreo en el país")
        Text(
            "Precio típico: ${pesos(pais.tipico)} ${pais.elUnidad} (la mitad de las centrales de abasto vende más barato y la otra mitad, más caro). " +
                if (porCentral) "Toca una central en el mapa o abre la lista abajo." else "Toca un estado en el mapa o abre la lista abajo.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        SelectorUnico(listOf("Por estado", "Por central"), if (porCentral) 1 else 0, { porCentral = it == 1 }, Modifier.padding(top = 8.dp))
        if (porCentral) {
            MapaCentrales(m, pais, centralElegida, oscuro, Modifier.padding(top = 12.dp)) { centralElegida = it }
            DetalleCentral(pais, centralElegida)
        } else {
            MapaMexico(m, pais, estadoElegido, oscuro, Modifier.padding(top = 12.dp)) { estadoElegido = it }
            val conCentral = remember(indice) { indice.mercados.map { it.estado }.toSet() }
            DetalleEstado(pais, estadoElegido, estadoElegido in conCentral)
        }
        Leyenda(oscuro, sinDatos = !porCentral)
        TextButton(
            onClick = { verLista = !verLista },
            modifier = Modifier.semantics { stateDescription = if (verLista) "Abierta" else "Cerrada" },
            contentPadding = PaddingValues(horizontal = 0.dp, vertical = 8.dp)) {
            Text(if (verLista) "Ocultar lista" else if (porCentral) "Ver todas las centrales" else "Ver todos los estados")
            Spacer(Modifier.width(4.dp))
            Icon(if (verLista) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, contentDescription = null)
        }
        if (verLista) {
            Column(Modifier.selectableGroup()) {
                if (porCentral) ListaCentrales(pais, mercado.id, centralElegida) { centralElegida = it }
                else ListaEstados(pais, mercado.estado, estadoElegido) { estadoElegido = it }
            }
        }
    }
}

@Composable
private fun rememberTrazos(mapa: MapaEstados) = remember(mapa) {
    mapa.estados.associate { e ->
        e.nombre to Path().apply {
            e.anillos.forEach { a ->
                moveTo(a[0], a[1])
                for (i in 2 until a.size step 2) lineTo(a[i], a[i + 1])
                close()
            }
        }
    }
}

@Composable
private fun MapaMexico(
    mapa: MapaEstados,
    pais: PreciosPais,
    elegido: String?,
    oscuro: Boolean,
    modifier: Modifier,
    onElegir: (String) -> Unit,
) {
    val trazos = rememberTrazos(mapa)
    val separador = MaterialTheme.colorScheme.outline
    val sinDatos = MaterialTheme.colorScheme.onSurfaceVariant
    val vacio = MaterialTheme.colorScheme.surfaceContainerLowest
    val resalte = MaterialTheme.colorScheme.onSurface
    val descripcion = "Mapa de México por estado. " + (elegido?.let { e ->
        pais.estados[e]?.let { "$e: ${pesos(it.precio)} ${pais.elUnidad}, ${comparacion(pais.diferencia(it))}." } ?: "$e: sin datos."
    } ?: "") + " La lista de todos los estados está abajo."
    Canvas(
        modifier
            .fillMaxWidth()
            .aspectRatio(1f / mapa.alto)
            .clearAndSetSemantics { contentDescription = descripcion }
            .pointerInput(mapa) {
                detectTapGestures { p ->
                    mapa.estadoEn(p.x / size.width, p.y / size.width)?.let(onElegir)
                }
            },
    ) {
        val w = size.width
        scale(w, w, pivot = Offset.Zero) {
            val linea = 1.dp.toPx() / w
            trazos.forEach { (nombre, trazo) ->
                val dato = pais.estados[nombre]
                if (dato != null) {
                    drawPath(trazo, ColoresMapa.de(pais.nivel(dato), oscuro), style = Fill)
                    drawPath(trazo, separador, style = Stroke(linea))
                } else {
                    // Sin datos: sin relleno (el fondo), solo contorno, para no confundirlo con el gris de "como en el país".
                    drawPath(trazo, vacio, style = Fill)
                    drawPath(trazo, sinDatos, style = Stroke(linea))
                }
            }
            trazos[elegido]?.let { trazo ->
                drawPath(trazo, resalte, style = Stroke(linea * 2.5f))
                // Estados chicos (Tlaxcala, CDMX…): un anillo alrededor para que se note cuál está elegido.
                val caja = trazo.getBounds()
                if (caja.width < 0.04f && caja.height < 0.04f) {
                    drawCircle(resalte, radius = 0.035f, center = caja.center, style = Stroke(linea * 2f))
                }
            }
        }
    }
}

/** Un punto por central, en su ciudad, sobre los estados en gris. */
@Composable
private fun MapaCentrales(
    mapa: MapaEstados,
    pais: PreciosPais,
    elegida: String?,
    oscuro: Boolean,
    modifier: Modifier,
    onElegir: (String) -> Unit,
) {
    val trazos = rememberTrazos(mapa)
    val fondo = MaterialTheme.colorScheme.surfaceContainerHighest
    val bordes = MaterialTheme.colorScheme.outline
    val anillo = MaterialTheme.colorScheme.onSurface
    val resalte = MaterialTheme.colorScheme.onSurface
    val descripcion = "Mapa de México con un punto por central de abasto. " +
        (pais.mercados.find { it.first.id == elegida }?.let { (m, p) -> "${m.ciudad}: ${pesos(p)} ${pais.elUnidad}, ${comparacion(pais.diferencia(p))}." } ?: "") +
        " La lista de todas las centrales está abajo."
    // Las más caras se dibujan al final para que queden encima donde se enciman.
    val puntos = remember(mapa, pais) {
        pais.mercados.sortedBy { it.second }.map { (m, precio) -> Triple(m, precio, mapa.punto(m.lat, m.lon)) }
    }
    Canvas(
        modifier
            .fillMaxWidth()
            .aspectRatio(1f / mapa.alto)
            .clearAndSetSemantics { contentDescription = descripcion }
            .pointerInput(puntos) {
                detectTapGestures { p ->
                    val w = size.width
                    fun distancia(xy: Pair<Float, Float>) = hypot(xy.first * w - p.x, xy.second * w - p.y)
                    puntos.minByOrNull { distancia(it.third) }
                        ?.takeIf { distancia(it.third) < 32.dp.toPx() }
                        ?.let { onElegir(it.first.id) }
                }
            },
    ) {
        val w = size.width
        scale(w, w, pivot = Offset.Zero) {
            val linea = 1.dp.toPx() / w
            trazos.values.forEach { trazo ->
                drawPath(trazo, fondo, style = Fill)
                drawPath(trazo, bordes, style = Stroke(linea))
            }
        }
        val radio = 6.dp.toPx()
        puntos.forEach { (m, precio, xy) ->
            val c = Offset(xy.first * w, xy.second * w)
            drawCircle(anillo, radius = radio + 1.dp.toPx(), center = c)
            drawCircle(ColoresMapa.de(pais.nivel(precio), oscuro), radius = radio, center = c)
            if (m.id == elegida) drawCircle(resalte, radius = radio + 3.dp.toPx(), center = c, style = Stroke(2.dp.toPx()))
        }
    }
}

@Composable
private fun DetalleCentral(pais: PreciosPais, id: String?) {
    val dato = pais.mercados.find { it.first.id == id }
    Column(Modifier.fillMaxWidth().padding(top = 8.dp).semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite }) {
        if (dato == null) {
            Text(
                "Tu central no ha reportado este producto en las últimas semanas. Toca otra en el mapa.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            return@Column
        }
        val (m, precio) = dato
        Text("${m.ciudad}, ${m.estado}", fontWeight = FontWeight.Bold)
        Text("${pesos(precio)} ${pais.elUnidad} · ${comparacion(pais.diferencia(precio))}", style = MaterialTheme.typography.bodyMedium)
        Text(m.nombre, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

private fun comparacion(d: Double): String =
    if (d.roundToInt() == 0) "igual que lo típico"
    else "${porcentaje(d).removePrefix("+").removePrefix("-")} ${if (d < 0) "más barato" else "más caro"} que lo típico"

@Composable
private fun ListaCentrales(pais: PreciosPais, propia: String, elegida: String?, onElegir: (String) -> Unit) {
    pais.mercados.sortedBy { it.second }.forEach { (m, precio) ->
        val esPropia = m.id == propia
        // En la fila elegida (fondo secondaryContainer) el texto secundario usa su color "on" para no perder contraste.
        val secundario = if (m.id == elegida) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
        Row(
            Modifier.fillMaxWidth().heightIn(min = 48.dp)
                .background(if (m.id == elegida) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent, RoundedCornerShape(8.dp))
                // La elegida no se marca solo con el fondo: lleva borde y palomita.
                .then(if (m.id == elegida) Modifier.border(2.dp, MaterialTheme.colorScheme.onSecondaryContainer, RoundedCornerShape(8.dp)) else Modifier)
                .selectable(selected = m.id == elegida, role = Role.RadioButton) { onElegir(m.id) }
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MarcaElegida(m.id == elegida)
            // El nivel va bajo el nombre: a la derecha, con letra grande, aplastaba el nombre de la central.
            Column(Modifier.weight(1f).padding(vertical = 4.dp)) {
                Text(m.ciudad + if (esPropia) " (tu central)" else "", fontWeight = if (esPropia) FontWeight.Bold else FontWeight.Normal, style = MaterialTheme.typography.bodyMedium)
                Text("${m.estado} · ${pais.nivel(precio).texto}", style = MaterialTheme.typography.labelMedium, color = secundario)
            }
            Spacer(Modifier.width(8.dp))
            Text("${pesos(precio)}${pais.sufijo}", fontWeight = if (esPropia) FontWeight.Bold else FontWeight.Normal, modifier = Modifier.leerComo("${pesos(precio)} ${pais.elUnidad}"))
        }
    }
}

@Composable
private fun DetalleEstado(pais: PreciosPais, estado: String?, tieneCentral: Boolean) {
    val dato = estado?.let { pais.estados[it] }
    Column(Modifier.fillMaxWidth().padding(top = 8.dp).semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite }) {
        if (estado == null) return@Column
        Text(estado, fontWeight = FontWeight.Bold)
        if (dato == null) {
            Text(
                if (tieneCentral) "Su central de abasto no ha reportado este producto en las últimas semanas."
                else "No tiene central de abasto en el SNIIM.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            Text("${pesos(dato.precio)} ${pais.elUnidad} · ${comparacion(pais.diferencia(dato))}", style = MaterialTheme.typography.bodyMedium)
            val ciudades = dato.mercados.map { it.ciudad }.distinct()
            val n = dato.mercados.size
            Text(
                ciudades.joinToString(" · ") + when {
                    n == 1 -> ""
                    ciudades.size == 1 -> " ($n centrales, promedio)"
                    else -> " (promedio)"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Leyenda(oscuro: Boolean, sinDatos: Boolean) {
    val borde = MaterialTheme.colorScheme.outline
    FlowRow(
        Modifier.fillMaxWidth().padding(top = 12.dp).clearAndSetSemantics {
            contentDescription = "Leyenda: azul, más barato que lo típico; gris, como lo típico; rojo, más caro." +
                if (sinDatos) " Sin relleno, solo contorno: sin datos." else ""
        },
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Más barato ", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            NivelPrecio.entries.forEach { n ->
                Box(
                    Modifier.padding(horizontal = 1.dp).size(width = 22.dp, height = 12.dp)
                        .background(ColoresMapa.de(n, oscuro), RoundedCornerShape(3.dp))
                        .border(0.5.dp, borde, RoundedCornerShape(3.dp)),
                )
            }
            Text(" Más caro", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (sinDatos) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(width = 22.dp, height = 12.dp)
                        .background(MaterialTheme.colorScheme.surfaceContainerLowest, RoundedCornerShape(3.dp))
                        .border(1.dp, MaterialTheme.colorScheme.onSurfaceVariant, RoundedCornerShape(3.dp)),
                )
                Text(" Sin datos", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

/** La misma información en texto: no depende de distinguir colores. */
@Composable
private fun ListaEstados(pais: PreciosPais, propio: String, elegido: String?, onElegir: (String) -> Unit) {
    pais.estados.values.sortedBy { it.precio }.forEach { e: PrecioEstado ->
        val esPropio = e.estado == propio
        val secundario = if (e.estado == elegido) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
        Row(
            Modifier.fillMaxWidth().heightIn(min = 48.dp)
                .background(if (e.estado == elegido) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent, RoundedCornerShape(8.dp))
                // La elegida no se marca solo con el fondo: lleva borde y palomita.
                .then(if (e.estado == elegido) Modifier.border(2.dp, MaterialTheme.colorScheme.onSecondaryContainer, RoundedCornerShape(8.dp)) else Modifier)
                .selectable(selected = e.estado == elegido, role = Role.RadioButton) { onElegir(e.estado) }
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MarcaElegida(e.estado == elegido)
            Column(Modifier.weight(1f).padding(vertical = 4.dp)) {
                Text(
                    e.estado + if (esPropio) " (tu estado)" else "",
                    fontWeight = if (esPropio) FontWeight.Bold else FontWeight.Normal,
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(pais.nivel(e).texto, style = MaterialTheme.typography.labelMedium, color = secundario)
            }
            Spacer(Modifier.width(8.dp))
            Text("${pesos(e.precio)}${pais.sufijo}", fontWeight = if (esPropio) FontWeight.Bold else FontWeight.Normal, modifier = Modifier.leerComo("${pesos(e.precio)} ${pais.elUnidad}"))
        }
    }
}

/** Palomita de la fila elegida, a la izquierda y con su lugar reservado: los precios quedan alineados en columna. */
@Composable
private fun MarcaElegida(elegida: Boolean) {
    Box(Modifier.width(24.dp)) {
        if (elegida) Icon(Icons.Filled.Check, contentDescription = null, Modifier.size(18.dp))
    }
}
