package mx.acomo.app.ui

import android.Manifest
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import mx.acomo.app.data.Combustible
import mx.acomo.app.data.DatosGasolina
import mx.acomo.app.data.Estacion
import mx.acomo.app.data.GasolineraCercana
import mx.acomo.app.data.LITROS_TANQUE
import mx.acomo.app.data.Mercado
import mx.acomo.app.data.cercanas
import mx.acomo.app.data.distancia
import mx.acomo.app.data.favoritas
import mx.acomo.app.data.horasDesdeRevision
import mx.acomo.app.data.pesos
import mx.acomo.app.data.pesosRedondo
import mx.acomo.app.data.resumenGasolina
import mx.acomo.app.data.revisadoGasolina

private val RADIOS = listOf(3.0, 5.0, 10.0)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class, androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun PantallaGasolina(
    datos: DatosGasolina?,
    cargando: Boolean,
    error: String?,
    mercado: Mercado?,
    /** place_id -> nombre. */
    favoritas: Map<String, String>,
    onFavorita: (Estacion) -> Unit,
    onCargar: () -> Unit,
    /** Avisa si se está viendo el mapa (para no poner el anuncio debajo). */
    onVistaMapa: (Boolean) -> Unit = {},
) {
    val contexto = LocalContext.current
    val alcance = rememberCoroutineScope()
    var tipo by rememberSaveable { mutableStateOf(Combustible.MAGNA) }
    var radio by rememberSaveable { mutableStateOf(5.0) }
    var porCercania by rememberSaveable { mutableStateOf(false) }
    // Punto de búsqueda: la ubicación del teléfono si hay permiso; si no, la ciudad de la central elegida.
    var punto by remember { mutableStateOf<Pair<Double, Double>?>(null) }
    var desdeUbicacion by rememberSaveable { mutableStateOf(false) }
    var buscando by remember { mutableStateOf(false) }
    var errorUbicacion by remember { mutableStateOf<String?>(null) }
    // El mapa (MapLibre, OpenGL) necesita OpenGL ES 3.0; casi todos los teléfonos con Android 8+ lo tienen.
    val mapaDisponible = remember {
        (contexto.getSystemService(android.app.ActivityManager::class.java)
            ?.deviceConfigurationInfo?.reqGlEsVersion ?: 0) >= 0x30000
    }
    var verMapa by rememberSaveable { mutableStateOf(false) }
    var elegida by rememberSaveable { mutableStateOf<Int?>(null) }
    LaunchedEffect(verMapa) { onVistaMapa(verMapa && mapaDisponible) }
    // "Atrás" en el mapa: primero cierra la tarjeta, luego vuelve a la lista (no saca de la pestaña).
    androidx.activity.compose.BackHandler(enabled = verMapa) {
        if (elegida != null) elegida = null else verMapa = false
    }
    val h24 = remember { android.text.format.DateFormat.is24HourFormat(contexto) }

    fun ubicar() {
        if (buscando) return
        buscando = true
        errorUbicacion = null
        alcance.launch {
            val loc = obtenerUbicacion(contexto)
            if (loc != null) { punto = loc.latitude to loc.longitude; desdeUbicacion = true }
            else errorUbicacion = "No pudimos saber dónde estás (revisa que la ubicación esté encendida). Usamos el centro de tu ciudad."
            buscando = false
        }
    }
    val pedirPermiso = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        if (ok) ubicar() else errorUbicacion = "Sin permiso de ubicación: usamos el centro de tu ciudad."
    }

    LaunchedEffect(Unit) {
        onCargar()
        if (tienePermisoUbicacion(contexto)) ubicar()
    }
    val origen = punto ?: mercado?.let { it.lat to it.lon }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Gasolina") },
                actions = {
                    IconButton(
                        enabled = !buscando,
                        onClick = {
                            if (tienePermisoUbicacion(contexto)) ubicar()
                            else pedirPermiso.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                        },
                    ) {
                        Icon(
                            Icons.Filled.MyLocation,
                            contentDescription = if (buscando) "Buscando tu ubicación" else if (desdeUbicacion) "Actualizar mi ubicación" else "Usar mi ubicación",
                        )
                    }
                    if (mapaDisponible) TextButton(onClick = { verMapa = !verMapa }) {
                        Icon(if (verMapa) Icons.AutoMirrored.Filled.List else Icons.Outlined.Map, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(if (verMapa) "Lista" else "Mapa", fontWeight = FontWeight.Bold)
                    }
                },
            )
        },
    ) { padding ->
        val porPrecio = remember(datos, origen, radio, tipo) {
            if (datos == null || origen == null) emptyList() else datos.cercanas(origen.first, origen.second, radio, tipo)
        }
        val lista = remember(porPrecio, porCercania) { if (porCercania) porPrecio.sortedBy { it.km } else porPrecio }
        val masBarata = porPrecio.firstOrNull()
        val misGasolineras = remember(datos, origen, tipo, favoritas) {
            datos?.favoritas(favoritas.keys, origen?.first, origen?.second, tipo).orEmpty()
        }
        val abrirEnMaps = { g: GasolineraCercana ->
            val etiqueta = Uri.encode(g.estacion.n)
            val uri = Uri.parse("geo:${g.estacion.a},${g.estacion.o}?q=${g.estacion.a},${g.estacion.o}($etiqueta)")
            runCatching { contexto.startActivity(Intent(Intent.ACTION_VIEW, uri)) }.onFailure {
                // Sin app de mapas: abrir Google Maps en el navegador.
                runCatching {
                    contexto.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://maps.google.com/?q=${g.estacion.a},${g.estacion.o}")))
                }
            }
            Unit
        }
        // Tocar una fila la muestra en el mapa (sin salir de la app); "Ir" abre la ruta.
        val verEnMapa = { g: GasolineraCercana -> if (mapaDisponible) { elegida = g.estacion.i; verMapa = true } else abrirEnMaps(g) }

        val controles: @Composable () -> Unit = {
            Column(Modifier.padding(horizontal = 16.dp)) {
                errorUbicacion?.let {
                    Text(
                        it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    )
                }
                SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth().padding(top = 8.dp)) {
                    Combustible.entries.forEachIndexed { i, c ->
                        SegmentedButton(
                            selected = c == tipo,
                            onClick = { tipo = c },
                            shape = SegmentedButtonDefaults.itemShape(i, Combustible.entries.size),
                        ) { Text(c.nombre, maxLines = 1) }
                    }
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 4.dp)) {
                    RADIOS.forEach { r ->
                        FilterChip(
                            selected = r == radio,
                            onClick = { radio = r },
                            label = { Text("${r.toInt()} km") },
                            leadingIcon = if (r == radio) ({ Icon(Icons.Filled.Check, null, Modifier.size(FilterChipDefaults.IconSize)) }) else null,
                        )
                    }
                }
                // Una sola línea de contexto: desde dónde se busca y cuándo se revisaron los precios.
                val dondeTexto = when {
                    buscando -> "Buscando tu ubicación…"
                    desdeUbicacion -> "Cerca de tu ubicación"
                    mercado != null -> "Cerca de ${mercado.ciudad} (centro)"
                    else -> "Usa tu ubicación (arriba)"
                }
                datos?.let { d ->
                    val cuando = revisadoGasolina(d.generado, h24 = h24)
                    val viejo = (horasDesdeRevision(d.generado) ?: 0.0) > 48
                    if (cuando.isNotBlank()) {
                        Text(
                            "$dondeTexto · precios de la CNE $cuando" +
                                if (viejo) ". Pueden estar desactualizados." else "",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (viejo) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                }
            }
        }
        val sinResultados: @Composable (Modifier) -> Unit = { mod ->
            Column(mod) {
                Text("No hay gasolineras con precio de ${tipo.nombre} a menos de ${radio.toInt()} km.")
                if (radio < RADIOS.last()) TextButton(onClick = { radio = RADIOS.last() }) { Text("Ampliar a ${RADIOS.last().toInt()} km") }
            }
        }

        if (verMapa && mapaDisponible) {
            Column(Modifier.padding(padding).fillMaxSize()) {
                controles()
                error?.let { msg -> AvisoError(msg, onCargar) }
                when {
                    datos == null && cargando -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Cargando() }
                    datos == null -> TextButton(onClick = onCargar, modifier = Modifier.padding(16.dp)) { Text("Reintentar") }
                    origen == null -> Text("Elige un mercado o usa tu ubicación.", modifier = Modifier.padding(16.dp))
                    else -> {
                        val visibles = remember(porPrecio, misGasolineras) { (porPrecio + misGasolineras).distinctBy { it.estacion.i } }
                        LeyendaGasolineras(Modifier.padding(horizontal = 16.dp, vertical = 6.dp))
                        Box(Modifier.weight(1f).fillMaxWidth()) {
                            val g = visibles.find { it.estacion.i == elegida }
                            MapaGasolineras(
                                gasolineras = visibles,
                                centro = origen,
                                radioKm = radio,
                                yo = if (desdeUbicacion) punto else null,
                                favoritas = favoritas.keys,
                                elegida = elegida,
                                onElegir = { elegida = it },
                                // Con la tarjeta abierta, el logo y la atribución del mapa suben para no quedar tapados.
                                tarjetaAbierta = g != null,
                                modifier = Modifier.fillMaxSize(),
                            )
                            if (g != null) {
                                Card(
                                    shape = MaterialTheme.shapes.large,
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                                    modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(12.dp)
                                        .semantics { liveRegion = LiveRegionMode.Polite },
                                ) {
                                    Row(verticalAlignment = Alignment.Top) {
                                        Box(Modifier.weight(1f)) {
                                            FilaGasolinera(
                                                g,
                                                esLaMasBarata = g.estacion.i == masBarata?.estacion?.i,
                                                favorita = g.estacion.i.toString() in favoritas,
                                                onFavorita = { onFavorita(g.estacion) },
                                                diferencia = masBarata?.let { g.precio - it.precio }?.takeIf { g.estacion.i != masBarata.estacion.i },
                                                onIr = { abrirEnMaps(g) },
                                                onFila = null,
                                            )
                                        }
                                        IconButton(onClick = { elegida = null }) { Icon(Icons.Filled.Close, contentDescription = "Cerrar detalle de ${g.estacion.n}") }
                                    }
                                }
                            }
                            if (porPrecio.isEmpty()) {
                                sinResultados(
                                    Modifier.align(Alignment.TopCenter).padding(12.dp)
                                        .background(MaterialTheme.colorScheme.surfaceContainerHigh, MaterialTheme.shapes.medium)
                                        .padding(12.dp),
                                )
                            }
                        }
                    }
                }
            }
            return@Scaffold
        }
        LazyColumn(Modifier.padding(padding).fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
            item { controles() }
            error?.let { msg -> item { AvisoError(msg, onCargar) } }
            when {
                datos == null && cargando -> item {
                    Box(Modifier.fillMaxWidth().padding(48.dp), contentAlignment = Alignment.Center) { Cargando() }
                }
                datos == null -> item { TextButton(onClick = onCargar, modifier = Modifier.padding(16.dp)) { Text("Reintentar") } }
                porPrecio.isEmpty() -> item { sinResultados(Modifier.padding(16.dp)) }
                else -> {
                    item { TarjetaResumenGasolina(porPrecio, tipo, radio) }
                    if (misGasolineras.isNotEmpty()) {
                        item { EncabezadoSeccion("Mis gasolineras") }
                        items(misGasolineras, key = { "fav-" + it.estacion.i }) { g ->
                            FilaGasolinera(
                                g, esLaMasBarata = false, favorita = true,
                                diferencia = g.precio - porPrecio.first().precio,
                                onFavorita = { onFavorita(g.estacion) },
                                onIr = { abrirEnMaps(g) },
                                onFila = { verEnMapa(g) },
                            )
                            HorizontalDivider(Modifier.padding(horizontal = 16.dp))
                        }
                    }
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            EncabezadoSeccion("Cerca de aquí", Modifier.weight(1f))
                            TextButton(onClick = { porCercania = !porCercania }, modifier = Modifier.padding(end = 8.dp)) {
                                Icon(Icons.AutoMirrored.Filled.Sort, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    if (porCercania) "Más cercanas" else "Más baratas",
                                    Modifier.clearAndSetSemantics {
                                        contentDescription = "Ordenadas: " + (if (porCercania) "más cercanas primero" else "más baratas primero") +
                                            ". Tocar para cambiar"
                                    },
                                )
                            }
                        }
                    }
                    items(lista.take(50), key = { it.estacion.i }) { g ->
                        FilaGasolinera(
                            g, esLaMasBarata = g.estacion.i == masBarata?.estacion?.i,
                            favorita = g.estacion.i.toString() in favoritas,
                            onFavorita = { onFavorita(g.estacion) },
                            onIr = { abrirEnMaps(g) },
                            onFila = { verEnMapa(g) },
                        )
                        HorizontalDivider(Modifier.padding(horizontal = 16.dp))
                    }
                    if (lista.size > 50) {
                        item {
                            Text(
                                "Se muestran 50 de ${lista.size}.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp, 8.dp),
                            )
                        }
                    }
                }
            }
            item {
                TextoConEnlaces(
                    "Fuente: Comisión Nacional de Energía, antes CRE (",
                    "gob.mx/cne" to Fuentes.CNE,
                    " · ",
                    "datos de precios" to Fuentes.CNE_PRECIOS,
                    "), precios vigentes que reporta cada gasolinera. La CNE no publica cuándo cambió cada precio, " +
                        "así que en la bomba puede ser distinto. Tu ubicación solo se usa en tu teléfono. No es una app del gobierno.",
                    modifier = Modifier.padding(16.dp),
                )
            }
        }
    }
}

@Composable
private fun TarjetaResumenGasolina(lista: List<GasolineraCercana>, tipo: Combustible, radio: Double) {
    val r = resumenGasolina(lista) ?: return
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
        modifier = Modifier.fillMaxWidth().padding(16.dp).semantics(mergeDescendants = true) {},
    ) {
        Column(Modifier.padding(20.dp)) {
            Text(
                (if (tipo == Combustible.DIESEL) "El diésel más barato" else "La ${tipo.nombre} más barata") + " a ${radio.toInt()} km",
                style = MaterialTheme.typography.labelLarge)
            Text("${pesos(r.masBarata.precio)}/L", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Black)
            Text("${r.masBarata.estacion.n} · a ${distancia(r.masBarata.km)}", style = MaterialTheme.typography.bodyMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(
                "Promedio cerca: ${pesos(r.promedio)}/L · ${lista.size} gasolineras",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 6.dp),
            )
            if (r.ahorroTanque >= 1) {
                Text(
                    "Ahorras unos ${pesosRedondo(r.ahorroTanque)} en un tanque de ${LITROS_TANQUE.toInt()} L contra la más cara (${pesos(r.masCara.precio)}).",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun FilaGasolinera(
    g: GasolineraCercana,
    esLaMasBarata: Boolean,
    favorita: Boolean,
    onFavorita: () -> Unit,
    /** Para las favoritas: cuánto más cuesta que la más barata cercana (por litro). */
    diferencia: Double? = null,
    onIr: () -> Unit,
    /** Tocar la fila (fuera de los botones); null = la fila no se toca. */
    onFila: (() -> Unit)?,
) {
    Row(
        Modifier.fillMaxWidth()
            .then(if (onFila != null) Modifier.clickable(onClickLabel = "Ver en el mapa", onClick = onFila) else Modifier)
            .padding(start = 4.dp, end = 12.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconToggleButton(
            checked = favorita,
            onCheckedChange = { onFavorita() },
            modifier = Modifier.semantics { stateDescription = if (favorita) "Es favorita" else "No es favorita" },
        ) {
            Icon(
                if (favorita) Icons.Filled.Star else Icons.Outlined.StarBorder,
                contentDescription = "Favorita: ${g.estacion.n}",
                tint = if (favorita) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Column(Modifier.weight(1f).semantics(mergeDescendants = true) {}) {
            Text(g.estacion.n, fontWeight = FontWeight.Medium, maxLines = 2, overflow = TextOverflow.Ellipsis)
            val detalle = buildList {
                if (!g.km.isNaN()) add("a ${distancia(g.km)}")
                if (esLaMasBarata) add("la más barata")
                diferencia?.let {
                    add(if (it <= 0.005) "la más barata cerca" else "${pesos(it)} por litro más que la más barata (unos ${pesosRedondo(it * LITROS_TANQUE)} por tanque)")
                }
            }
            Text(detalle.joinToString(" · "), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("${pesos(g.precio)} el litro", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(8.dp))
        FilledTonalButton(
            onClick = onIr,
            shapes = ButtonDefaults.shapes(),
            contentPadding = PaddingValues(horizontal = 14.dp),
            modifier = Modifier.semantics { contentDescription = "Cómo llegar a ${g.estacion.n}, abre la app de mapas" },
        ) {
            Icon(Icons.Filled.Directions, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Ir")
        }
    }
}

/** Error de descarga con botón para reintentar (también cuando ya hay datos guardados). */
@Composable
private fun AvisoError(mensaje: String, onReintentar: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp).semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(mensaje, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        TextButton(onClick = onReintentar) { Text("Reintentar") }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun Cargando() {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite }) {
        LoadingIndicator(Modifier.size(56.dp))
        Text("Cargando precios de gasolina…", color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp))
    }
}
