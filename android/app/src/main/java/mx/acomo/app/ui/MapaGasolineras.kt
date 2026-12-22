package mx.acomo.app.ui

import android.graphics.RectF
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import org.maplibre.android.camera.CameraUpdateFactory
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Button
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import mx.acomo.app.data.GasolineraCercana
import mx.acomo.app.data.NivelPrecio
import mx.acomo.app.ui.theme.fondoOscuro
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import org.maplibre.android.style.expressions.Expression
import org.maplibre.android.style.layers.CircleLayer
import org.maplibre.android.style.layers.PropertyFactory
import org.maplibre.android.style.layers.SymbolLayer
import org.maplibre.android.style.sources.GeoJsonSource
import org.maplibre.geojson.Feature
import org.maplibre.geojson.FeatureCollection
import org.maplibre.geojson.Point
import kotlin.math.ln

/** Mapas de OpenFreeMap (datos de OpenStreetMap): gratis, sin clave. Estilos sobrios para que resalten los puntos. */
private const val ESTILO_CLARO = "https://tiles.openfreemap.org/styles/positron"
private const val ESTILO_OSCURO = "https://tiles.openfreemap.org/styles/dark"
private const val FUENTE = "gasolineras"
private const val FUENTE_YO = "yo"
private const val CAPA_PUNTOS = "gas-puntos"
/** Dorado de las favoritas: más oscuro en modo claro para tener contraste (≥ 3:1) con el mapa claro. */
private fun dorado(oscuro: Boolean) = if (oscuro) 0xFFF2B705.toInt() else 0xFF9A6B00.toInt()

/**
 * Nivel de cada gasolinera según su precio entre los **precios distintos** que se ven: con muchas al mismo
 * precio (p. ej. $23.99), ordenar por posición las dejaba casi todas en el mismo nivel.
 */
fun nivelesPorRango(lista: List<GasolineraCercana>): Map<Int, NivelPrecio> {
    if (lista.isEmpty()) return emptyMap()
    val distintos = lista.map { it.precio }.distinct().sorted()
    if (distintos.size == 1) return lista.associate { it.estacion.i to NivelPrecio.NORMAL }
    return lista.associate { g ->
        val posicion = distintos.indexOf(g.precio)
        g.estacion.i to NivelPrecio.entries[(posicion * 5 / distintos.size).coerceIn(0, 4)]
    }
}

private fun Color.hex() = String.format("#%06X", toArgb() and 0xFFFFFF)

@Composable
fun MapaGasolineras(
    gasolineras: List<GasolineraCercana>,
    centro: Pair<Double, Double>,
    radioKm: Double,
    /** Ubicación del teléfono (si se usó), para el punto azul. */
    yo: Pair<Double, Double>?,
    favoritas: Set<String>,
    elegida: Int?,
    onElegir: (Int?) -> Unit,
    /** Alto de la tarjeta abierta abajo (0 = sin tarjeta): el logo, la atribución y la cámara la libran. */
    altoTarjeta: Dp = 0.dp,
    /** Sin conexión el estilo del mapa no carga: se ofrece volver a la lista (los precios sí están guardados). */
    onVerLista: (() -> Unit)? = null,
    /** Al mover el mapa lejos del centro: buscar gasolineras alrededor del nuevo punto. */
    onBuscarAqui: ((Pair<Double, Double>) -> Unit)? = null,
    /** En otra zona: texto y acción para volver al origen (central o ubicación), sobre el mapa. */
    volverA: Pair<String, () -> Unit>? = null,
    modifier: Modifier = Modifier,
) {
    val contexto = LocalContext.current
    val oscuro = fondoOscuro()
    val ciclo = LocalLifecycleOwner.current.lifecycle
    val vista = remember {
        MapLibre.getInstance(contexto)
        MapView(contexto).apply { onCreate(null) }
    }
    var mapa by remember { mutableStateOf<MapLibreMap?>(null) }
    var centroVista by remember { mutableStateOf<Pair<Double, Double>?>(null) }
    var estilo by remember { mutableStateOf<Style?>(null) }
    var sinMapa by remember { mutableStateOf(false) }
    val alElegir by rememberUpdatedState(onElegir)
    val colorTexto = if (oscuro) "#FFFFFF" else "#1A1C16"
    val colorHalo = if (oscuro) "#12140E" else "#FFFFFF"
    // Borde de cada punto: oscuro en mapa claro (y al revés) para que hasta los tonos claros se distingan.
    val colorBorde = if (oscuro) "#E2E3D8" else "#44483D"
    val densidad = contexto.resources.displayMetrics.density

    DisposableEffect(ciclo) {
        val observador = LifecycleEventObserver { _, e ->
            when (e) {
                Lifecycle.Event.ON_START -> vista.onStart()
                Lifecycle.Event.ON_RESUME -> vista.onResume()
                Lifecycle.Event.ON_PAUSE -> vista.onPause()
                Lifecycle.Event.ON_STOP -> vista.onStop()
                else -> Unit
            }
        }
        ciclo.addObserver(observador)
        onDispose {
            ciclo.removeObserver(observador)
            vista.onPause()
            vista.onStop()
            vista.onDestroy()
        }
    }

    // Estilo (claro u oscuro) y capas.
    LaunchedEffect(oscuro) {
        estilo = null
        sinMapa = false
        vista.addOnDidFailLoadingMapListener { sinMapa = true }
        vista.getMapAsync { m ->
            m.uiSettings.isRotateGesturesEnabled = false
            m.uiSettings.isTiltGesturesEnabled = false
            m.setStyle(Style.Builder().fromUri(if (oscuro) ESTILO_OSCURO else ESTILO_CLARO)) { s ->
                s.addSource(GeoJsonSource(FUENTE))
                s.addSource(GeoJsonSource(FUENTE_YO))
                s.addLayer(
                    CircleLayer("yo-halo", FUENTE_YO).withProperties(
                        PropertyFactory.circleRadius(14f),
                        PropertyFactory.circleColor("#1A73E8"),
                        PropertyFactory.circleOpacity(0.18f),
                    ),
                )
                s.addLayer(
                    CircleLayer("yo", FUENTE_YO).withProperties(
                        PropertyFactory.circleRadius(6f),
                        PropertyFactory.circleColor("#1A73E8"),
                        PropertyFactory.circleStrokeWidth(2f),
                        PropertyFactory.circleStrokeColor("#FFFFFF"),
                    ),
                )
                s.addLayer(
                    CircleLayer(CAPA_PUNTOS, FUENTE).withProperties(
                        PropertyFactory.circleColor(Expression.get("color")),
                        PropertyFactory.circleRadius(
                            // Las favoritas son más grandes (no solo de otro color de borde): se distinguen sin ver colores.
                            Expression.switchCase(
                                Expression.get("sel"), Expression.literal(11f),
                                Expression.get("fav"), Expression.literal(9.5f),
                                Expression.literal(7f),
                            ),
                        ),
                        PropertyFactory.circleStrokeWidth(
                            Expression.switchCase(
                                Expression.any(Expression.get("sel"), Expression.get("fav")), Expression.literal(3f), Expression.literal(1.5f),
                            ),
                        ),
                        PropertyFactory.circleStrokeColor(
                            Expression.switchCase(
                                // La elegida primero: si también es favorita, se nota que está seleccionada.
                                Expression.get("sel"), Expression.color(android.graphics.Color.parseColor(colorTexto)),
                                Expression.get("fav"), Expression.color(dorado(oscuro)),
                                Expression.color(android.graphics.Color.parseColor(colorBorde)),
                            ),
                        ),
                    ),
                )
                // Precio junto a cada punto, solo de cerca para no amontonar.
                s.addLayer(
                    SymbolLayer("gas-precios", FUENTE).withProperties(
                        PropertyFactory.textField(Expression.get("precio")),
                        PropertyFactory.textFont(arrayOf("Noto Sans Bold")),
                        PropertyFactory.textSize(11f),
                        PropertyFactory.textOffset(arrayOf(0f, 1.25f)),
                        PropertyFactory.textAnchor("top"),
                        PropertyFactory.textColor(colorTexto),
                        PropertyFactory.textHaloColor(colorHalo),
                        PropertyFactory.textHaloWidth(1.5f),
                    // 10: con el radio de 10 km (zoom ≈ 10.5) también se ven los precios.
                    ).also { it.minZoom = 10f },
                )
                m.addOnMapClickListener { p ->
                    val pt = m.projection.toScreenLocation(p)
                    val r = 24f * contexto.resources.displayMetrics.density
                    val toque = m.queryRenderedFeatures(RectF(pt.x - r, pt.y - r, pt.x + r, pt.y + r), CAPA_PUNTOS)
                        .minByOrNull {
                            val g = it.geometry() as? Point ?: return@minByOrNull Float.MAX_VALUE
                            val q = m.projection.toScreenLocation(LatLng(g.latitude(), g.longitude()))
                            (q.x - pt.x) * (q.x - pt.x) + (q.y - pt.y) * (q.y - pt.y)
                        }
                    alElegir(toque?.getNumberProperty("id")?.toInt())
                    true
                }
                // Centro de lo que se ve, al terminar de mover el mapa (para "Buscar en esta zona").
                m.addOnCameraIdleListener { m.cameraPosition.target?.let { t -> centroVista = t.latitude to t.longitude } }
                mapa = m
                estilo = s
                sinMapa = false
            }
        }
    }

    // Cámara: centrada en el punto, con el radio elegido a la vista.
    LaunchedEffect(mapa, centro, radioKm) {
        val m = mapa ?: return@LaunchedEffect
        // Que el diámetro del radio quepa a lo ancho (teléfono de ~400 dp, latitudes de México): zoom ≈ 13.8 − log2(radio).
        val zoom = 13.8 - ln(radioKm) / ln(2.0)
        m.cameraPosition = CameraPosition.Builder().target(LatLng(centro.first, centro.second)).zoom(zoom).build()
    }

    // Al elegir una gasolinera (p. ej. desde la lista o "Mis gasolineras"), si queda fuera de la vista o bajo la
    // tarjeta, la cámara se mueve para dejarla arriba de la tarjeta.
    LaunchedEffect(mapa, elegida, altoTarjeta) {
        val m = mapa ?: return@LaunchedEffect
        val g = gasolineras.find { it.estacion.i == elegida } ?: return@LaunchedEffect
        val destino = LatLng(g.estacion.a, g.estacion.o)
        val pt = m.projection.toScreenLocation(destino)
        val tarjeta = (altoTarjeta.value + 20) * densidad
        val margen = 24 * densidad
        val visible = vista.width > 0 && pt.x in margen..(vista.width - margen) && pt.y in margen..(vista.height - tarjeta)
        if (!visible) {
            val centroPantalla = android.graphics.PointF(pt.x, pt.y + tarjeta / 2)
            m.animateCamera(CameraUpdateFactory.newLatLng(m.projection.fromScreenLocation(centroPantalla)))
        }
    }

    // Logo y atribución: arriba de la tarjeta cuando está abierta.
    LaunchedEffect(mapa, altoTarjeta) {
        val m = mapa ?: return@LaunchedEffect
        val abajo = ((altoTarjeta.value + 8) * densidad).toInt()
        val izq = (8 * densidad).toInt()
        m.uiSettings.setLogoMargins(izq, 0, 0, abajo)
        m.uiSettings.setAttributionMargins((92 * densidad).toInt(), 0, 0, abajo)
    }

    // Puntos.
    LaunchedEffect(estilo, gasolineras, favoritas, elegida, oscuro) {
        val s = estilo ?: return@LaunchedEffect
        val niveles = nivelesPorRango(gasolineras)
        val puntos = gasolineras.map { g ->
            Feature.fromGeometry(Point.fromLngLat(g.estacion.o, g.estacion.a)).apply {
                addNumberProperty("id", g.estacion.i)
                addStringProperty("precio", "$" + "%.2f".format(g.precio))
                addStringProperty("color", ColoresMapa.de(niveles[g.estacion.i] ?: NivelPrecio.NORMAL, oscuro).hex())
                addBooleanProperty("fav", g.estacion.i.toString() in favoritas)
                addBooleanProperty("sel", g.estacion.i == elegida)
            }
        }
        // La elegida y las favoritas al final, para que queden encima.
        val orden = puntos.sortedBy { (if (it.getBooleanProperty("sel")) 2 else 0) + (if (it.getBooleanProperty("fav")) 1 else 0) }
        s.getSourceAs<GeoJsonSource>(FUENTE)?.setGeoJson(FeatureCollection.fromFeatures(orden))
        s.getSourceAs<GeoJsonSource>(FUENTE_YO)?.setGeoJson(
            FeatureCollection.fromFeatures(yo?.let { listOf(Feature.fromGeometry(Point.fromLngLat(it.second, it.first))) } ?: emptyList()),
        )
    }

    Box(modifier) {
        AndroidView(
            factory = { vista },
            modifier = Modifier.fillMaxSize().semantics {
                contentDescription = "Mapa de gasolineras. Para escuchar los precios usa la vista de lista."
            },
        )
        // Movió el mapa a otra zona (más de un tercio del radio): se ofrece buscar ahí.
        // "Volver a la central" va aquí y no bajo los filtros: ahí bajaba a otra línea y achicaba el mapa.
        val aqui = centroVista
        Column(
            Modifier.align(Alignment.TopCenter).padding(top = 8.dp, start = 64.dp, end = 64.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (onBuscarAqui != null && aqui != null &&
                mx.acomo.app.data.distanciaKm(centro.first, centro.second, aqui.first, aqui.second) > maxOf(1.0, radioKm / 3)
            ) {
                Button(onClick = { onBuscarAqui(aqui) }, shapes = ButtonDefaults.shapes()) {
                    Icon(Icons.Filled.Search, contentDescription = null, Modifier.size(ButtonDefaults.IconSize))
                    Spacer(Modifier.width(6.dp))
                    Text("Buscar en esta zona")
                }
            }
            volverA?.let { (texto, accion) ->
                FilledTonalButton(onClick = accion, shapes = ButtonDefaults.shapes()) {
                    Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = null, Modifier.size(ButtonDefaults.IconSize))
                    Spacer(Modifier.width(6.dp))
                    Text(texto, textAlign = TextAlign.Center)
                }
            }
        }
        // Acercar, alejar y volver al centro, sin depender de pellizcar.
        Column(
            Modifier.align(Alignment.TopEnd).padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SmallFloatingActionButton(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh, contentColor = MaterialTheme.colorScheme.onSurface, onClick = { mapa?.animateCamera(CameraUpdateFactory.zoomIn()) }) {
                Icon(Icons.Filled.Add, contentDescription = "Acercar mapa")
            }
            SmallFloatingActionButton(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh, contentColor = MaterialTheme.colorScheme.onSurface, onClick = { mapa?.animateCamera(CameraUpdateFactory.zoomOut()) }) {
                Icon(Icons.Filled.Remove, contentDescription = "Alejar mapa")
            }
            SmallFloatingActionButton(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh, contentColor = MaterialTheme.colorScheme.onSurface, onClick = {
                val zoom = 13.8 - ln(radioKm) / ln(2.0)
                mapa?.animateCamera(CameraUpdateFactory.newLatLngZoom(LatLng(centro.first, centro.second), zoom))
            }) { Icon(Icons.Filled.CenterFocusStrong, contentDescription = "Volver al centro") }
        }
        if (sinMapa && estilo == null) {
            Column(
                Modifier.align(Alignment.Center).padding(24.dp)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh, MaterialTheme.shapes.large)
                    .padding(20.dp)
                    .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    "El mapa necesita internet. Los precios guardados sí se pueden ver en la lista.",
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                )
                if (onVerLista != null) {
                    Button(onClick = onVerLista, modifier = Modifier.padding(top = 12.dp)) { Text("Ver en lista") }
                }
            }
        }
    }
}

/** Leyenda: los cinco colores y qué significan, más el borde dorado de las favoritas. */
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun LeyendaGasolineras(modifier: Modifier = Modifier) {
    val oscuro = fondoOscuro()
    val borde = MaterialTheme.colorScheme.outline
    FlowRow(
        modifier.clearAndSetSemantics { contentDescription = "Leyenda: azul, más barata; rojo, más cara; borde dorado, favorita." },
        verticalArrangement = Arrangement.Center,
        itemVerticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text("Más barata", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        NivelPrecio.entries.forEach { n ->
            Box(Modifier.size(12.dp).background(ColoresMapa.de(n, oscuro), CircleShape).border(1.dp, borde, CircleShape))
        }
        Text("Más cara", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(8.dp))
        Box(Modifier.size(16.dp).border(3.dp, Color(dorado(oscuro)), CircleShape))
        Text("Favorita", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
