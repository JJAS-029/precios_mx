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
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Button
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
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
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.ui.semantics.text
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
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
    /** Deslizar hacia abajo: descarga de nuevo aunque la copia sea reciente. */
    onRecargar: () -> Unit = onCargar,
    /** Avisa si se está viendo el mapa (para no poner el anuncio debajo). */
    onVistaMapa: (Boolean) -> Unit = {},
    /** Combustible guardado: la pantalla abre con él y avisa cuando se elige otro. */
    combustible: Combustible = Combustible.MAGNA,
    onCombustible: (Combustible) -> Unit = {},
) {
    val contexto = LocalContext.current
    val alcance = rememberCoroutineScope()
    var tipo by rememberSaveable { mutableStateOf(combustible) }
    var radio by rememberSaveable { mutableStateOf(5.0) }
    var porCercania by rememberSaveable { mutableStateOf(false) }
    // Punto de búsqueda: la ubicación del teléfono si hay permiso; si no, la ciudad de la central elegida.
    var punto by rememberSaveable { mutableStateOf<Pair<Double, Double>?>(null) }
    var desdeUbicacion by rememberSaveable { mutableStateOf(false) }
    // Zona elegida moviendo el mapa ("Buscar en esta zona"): p. ej. para cargar en otra ciudad.
    var enZona by rememberSaveable { mutableStateOf(false) }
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

    fun referencia() = mercado?.let { "Medimos desde la central de abasto de ${it.ciudad}." } ?: "Elige una central o usa tu ubicación."
    val avisos = LocalAvisos.current
    // Quitar una favorita se puede deshacer (la estrella se roza fácil al desplazar).
    val cambiarFavorita = { e: Estacion ->
        val era = e.i.toString() in favoritas
        onFavorita(e)
        if (era) avisos.mostrar("Quitaste ${e.n} de tus gasolineras.", "Deshacer") { onFavorita(e) }
    }

    fun ubicar() {
        if (buscando) return
        buscando = true
        errorUbicacion = null
        alcance.launch {
            val loc = obtenerUbicacion(contexto)
            if (loc != null) { punto = loc.latitude to loc.longitude; desdeUbicacion = true; enZona = false }
            else errorUbicacion = "No pudimos saber dónde estás (revisa que la ubicación esté encendida). " + referencia()
            buscando = false
        }
    }
    // Si Android ya no vuelve a preguntar, el botón lleva a los ajustes de la app (si no, no pasaba nada).
    var bloqueada by remember { mutableStateOf(false) }
    val pedirPermiso = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        if (ok) { bloqueada = false; ubicar() } else {
            bloqueada = ubicacionBloqueada(contexto)
            errorUbicacion = "Sin permiso de ubicación. " + referencia()
        }
    }
    // Recarga pedida a mano: al terminar se confirma (o se dice el error) con un aviso abajo, visible aunque
    // la lista esté desplazada.
    var recargaManual by remember { mutableStateOf(false) }
    LaunchedEffect(cargando) {
        if (!cargando && recargaManual) {
            recargaManual = false
            if (error == null) avisos.mostrar("Precios de gasolina al día.", null, null)
            else avisos.mostrar(error, "Reintentar") { recargaManual = true; onRecargar() }
        }
    }
    val recargar = { recargaManual = true; onRecargar() }
    var filtrosAbiertos by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        onCargar()
        if (tienePermisoUbicacion(contexto)) ubicar()
    }
    val origen = punto ?: mercado?.let { it.lat to it.lon }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Gasolina", modifier = Modifier.semantics { heading() }) },
                actions = {
                    if (desdeUbicacion || buscando) IconButton(
                        enabled = !buscando,
                        onClick = {
                            if (tienePermisoUbicacion(contexto)) ubicar()
                            else pedirPermiso.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                        },
                    ) {
                        Icon(
                            Icons.Filled.MyLocation,
                            contentDescription = if (buscando) "Buscando tu ubicación" else "Actualizar mi ubicación",
                        )
                    }
                    // Alternativa a deslizar hacia abajo (también en el mapa).
                    IconButton(enabled = !cargando, onClick = recargar) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Actualizar precios")
                    }
                    if (mapaDisponible) TextButton(onClick = { verMapa = !verMapa }) {
                        Icon(if (verMapa) Icons.AutoMirrored.Filled.List else Icons.Outlined.Map, contentDescription = null, Modifier.size(ButtonDefaults.IconSize))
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

        val usarUbicacion = {
            when {
                tienePermisoUbicacion(contexto) -> ubicar()
                bloqueada -> abrirAjustesApp(contexto)
                else -> pedirPermiso.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
            }
        }
        val botonUbicacion: @Composable () -> Unit = {
            // Botón (no chip): es una acción, no otro filtro.
            if (!desdeUbicacion && !buscando) {
                FilledTonalButton(onClick = usarUbicacion, shapes = ButtonDefaults.shapes()) {
                    Icon(Icons.Filled.MyLocation, contentDescription = null, Modifier.size(ButtonDefaults.IconSize))
                    Spacer(Modifier.width(6.dp))
                    Text(if (bloqueada) "Permitir ubicación (ajustes)" else "Usar mi ubicación")
                }
            }
        }
        val volverAlOrigen = { punto = null; enZona = false; elegida = null }
        // En otra zona: volver a la central con un toque. Sin zona: cómo buscar en otra (desde la lista).
        val botonZona: @Composable () -> Unit = {
            if (enZona && mercado != null) {
                TextButton(onClick = volverAlOrigen) { Text("Volver a la central de ${mercado.ciudad}") }
            } else if (!enZona && !verMapa && mapaDisponible && datos != null) {
                TextButton(onClick = { verMapa = true }) { Text("Buscar en otra zona (en el mapa)") }
            }
        }
        val avisoUbicacion: @Composable () -> Unit = {
            errorUbicacion?.let {
                Text(
                    it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                )
            }
        }
        val filtros: @Composable () -> Unit = {
            Column {
                SelectorUnico(
                    Combustible.entries.map { it.nombre }, Combustible.entries.indexOf(tipo), { tipo = Combustible.entries[it]; onCombustible(tipo) },
                    Modifier.padding(top = 8.dp),
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 4.dp).selectableGroup()) {
                    RADIOS.forEach { r ->
                        FilterChip(
                            selected = r == radio,
                            onClick = { radio = r },
                            modifier = Modifier.semantics { role = Role.RadioButton },
                            border = bordeChip(r == radio),
                            label = { Text("${r.toInt()} km") },
                            leadingIcon = if (r == radio) ({ Icon(Icons.Filled.Check, null, Modifier.size(FilterChipDefaults.IconSize)) }) else null,
                        )
                    }
                }
            }
        }
        val lineaContexto: @Composable () -> Unit = {
            Column {
                // Una sola línea de contexto: desde dónde se busca y cuándo se revisaron los precios.
                val dondeTexto = when {
                    buscando -> "Buscando tu ubicación…"
                    desdeUbicacion -> "Cerca de tu ubicación"
                    enZona -> "En la zona que elegiste en el mapa"
                    // Sin ubicación se mide desde la central de abasto elegida; se dice tal cual.
                    mercado != null -> "Cerca de la central de abasto de ${mercado.ciudad}"
                    else -> "Usa tu ubicación (arriba)"
                }
                datos?.let { d ->
                    val cuando = revisadoGasolina(d.generado, h24 = h24)
                    val viejo = (horasDesdeRevision(d.generado) ?: 0.0) > 48
                    if (cuando.isNotBlank()) {
                        Text(
                            "$dondeTexto · precios oficiales (CNE) $cuando" +
                                if (viejo) ". Pueden estar desactualizados." else "",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (viejo) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                }
            }
        }
        val controles: @Composable () -> Unit = {
            Column(Modifier.padding(horizontal = 16.dp)) {
                avisoUbicacion()
                filtros()
                lineaContexto()
                // Sin la ubicación real, un botón con texto (el icono de arriba solo no se descubría).
                FlowRow(
                    Modifier.padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    itemVerticalAlignment = Alignment.CenterVertically,
                ) {
                    botonUbicacion()
                    botonZona()
                }
            }
        }
        // En el mapa, los filtros se pliegan en una sola fila: con todo abierto (y más con letra grande) el mapa
        // quedaba en una franja.
        val controlesMapa: @Composable () -> Unit = {
            Column(Modifier.padding(horizontal = 16.dp)) {
                avisoUbicacion()
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    itemVerticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedButton(
                        onClick = { filtrosAbiertos = !filtrosAbiertos },
                        shapes = ButtonDefaults.shapes(),
                        border = bordeBoton(),
                        modifier = Modifier.semantics {
                            stateDescription = if (filtrosAbiertos) "Filtros abiertos" else "Filtros cerrados"
                        },
                    ) {
                        Icon(Icons.Filled.Tune, contentDescription = null, Modifier.size(ButtonDefaults.IconSize))
                        Spacer(Modifier.width(6.dp))
                        Text("${tipo.nombre} · ${radio.toInt()} km")
                        Icon(
                            if (filtrosAbiertos) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                            contentDescription = null, Modifier.size(ButtonDefaults.IconSize),
                        )
                    }
                    botonUbicacion()
                }
                if (filtrosAbiertos) {
                    filtros()
                    lineaContexto()
                }
            }
        }
        val sinResultados: @Composable (Modifier) -> Unit = { mod ->
            Column(mod.semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite }) {
                Text("No hay gasolineras con precio de ${tipo.nombre} a menos de ${radio.toInt()} km.")
                if (radio < RADIOS.last()) TextButton(onClick = { radio = RADIOS.last() }) { Text("Ampliar a ${RADIOS.last().toInt()} km") }
            }
        }

        if (verMapa && mapaDisponible) {
            Column(Modifier.padding(padding).fillMaxSize()) {
                controlesMapa()
                // Recargando con datos ya guardados: una barra discreta (antes no se veía nada).
                if (cargando && datos != null) LinearProgressIndicator(Modifier.fillMaxWidth().padding(top = 4.dp))
                if (datos != null) error?.let { msg -> AvisoError(msg, onCargar) }
                when {
                    datos == null && cargando -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Cargando() }
                    datos == null -> SinPreciosGasolina(error, onCargar)
                    origen == null -> Text("Elige un mercado o usa tu ubicación.", modifier = Modifier.padding(16.dp))
                    else -> {
                        val visibles = remember(porPrecio, misGasolineras) { (porPrecio + misGasolineras).distinctBy { it.estacion.i } }
                        LeyendaGasolineras(Modifier.padding(horizontal = 16.dp, vertical = 6.dp))
                        Box(Modifier.weight(1f).fillMaxWidth()) {
                            val g = visibles.find { it.estacion.i == elegida }
                            var altoTarjeta by remember { mutableStateOf(0.dp) }
                            val densidad = LocalDensity.current
                            MapaGasolineras(
                                gasolineras = visibles,
                                centro = origen,
                                radioKm = radio,
                                yo = if (desdeUbicacion) punto else null,
                                favoritas = favoritas.keys,
                                elegida = elegida,
                                onElegir = { elegida = it },
                                // Con la tarjeta abierta, el logo, la atribución y la cámara libran su alto real.
                                altoTarjeta = if (g != null) altoTarjeta else 0.dp,
                                onVerLista = { verMapa = false },
                                onBuscarAqui = { p -> punto = p; desdeUbicacion = false; enZona = true; elegida = null },
                                volverA = if (enZona && mercado != null) ("Volver a la central de ${mercado.ciudad}" to volverAlOrigen) else null,
                                modifier = Modifier.fillMaxSize(),
                            )
                            if (g != null) {
                                TarjetaGasolineraMapa(
                                    g,
                                    favorita = g.estacion.i.toString() in favoritas,
                                    onFavorita = { cambiarFavorita(g.estacion) },
                                    esLaMasBarata = masBarata != null && g.km <= radio && g.precio <= masBarata.precio + 0.005,
                                    diferencia = masBarata?.let { g.precio - it.precio }?.takeIf { it > 0.005 },
                                    onIr = { abrirEnMaps(g) },
                                    onCerrar = { elegida = null },
                                    modifier = Modifier.align(Alignment.BottomCenter)
                                        .onSizeChanged { altoTarjeta = with(densidad) { it.height.toDp() } },
                                )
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
        PullToRefreshBox(isRefreshing = cargando && datos != null, onRefresh = recargar, modifier = Modifier.padding(padding).fillMaxSize()) {
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
            item { controles() }
            if (datos != null) error?.let { msg -> item { AvisoError(msg, onCargar) } }
            when {
                datos == null && cargando -> item {
                    Box(Modifier.fillMaxWidth().padding(48.dp), contentAlignment = Alignment.Center) { Cargando() }
                }
                datos == null -> item { SinPreciosGasolina(error, onCargar) }
                porPrecio.isEmpty() -> item { sinResultados(Modifier.padding(16.dp)) }
                else -> {
                    item {
                        TarjetaResumenGasolina(
                            porPrecio, tipo, radio,
                            desde = when {
                                desdeUbicacion -> null
                                enZona -> "del punto elegido en el mapa"
                                else -> mercado?.let { "de la central de ${it.ciudad}" }
                            },
                            onVer = masBarata?.let { m -> { verEnMapa(m) } },
                            onIr = masBarata?.let { m -> { abrirEnMaps(m) } },
                        )
                    }
                    if (misGasolineras.isNotEmpty()) {
                        item { EncabezadoSeccion("Mis gasolineras") }
                        items(misGasolineras, key = { "fav-" + it.estacion.i }) { g ->
                            FilaGasolinera(
                                g, esLaMasBarata = false, favorita = true,
                                diferencia = g.precio - porPrecio.first().precio,
                                onFavorita = { cambiarFavorita(g.estacion) },
                                onIr = { abrirEnMaps(g) },
                                onFila = { verEnMapa(g) },
                            )
                            HorizontalDivider(Modifier.padding(horizontal = 16.dp))
                        }
                    }
                    item {
                        // Con letra grande, el botón de orden baja a su propia línea (aplastaba el título).
                        FlowRow(itemVerticalAlignment = Alignment.CenterVertically) {
                            EncabezadoSeccion(
                                when { desdeUbicacion -> "Cerca de ti"; enZona -> "En la zona elegida"; else -> "Cerca de la central" },
                                Modifier.weight(1f),
                            )
                            TextButton(
                                onClick = { porCercania = !porCercania },
                                modifier = Modifier.padding(start = 8.dp, end = 8.dp, top = 12.dp).semantics { onClick(label = "cambiar orden") { porCercania = !porCercania; true } },
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Sort, contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    // Dice el orden actual, no el que se aplicará al tocar.
                                    if (porCercania) "Orden: más cercanas" else "Orden: más baratas",
                                    // Al cambiar, TalkBack lee el orden nuevo.
                                    Modifier.clearAndSetSemantics {
                                        liveRegion = LiveRegionMode.Polite
                                        contentDescription = "Ordenadas: " + (if (porCercania) "más cercanas primero" else "más baratas primero")
                                    },
                                )
                            }
                        }
                    }
                    if (mapaDisponible) {
                        item {
                            Text(
                                "Toca una gasolinera para verla en el mapa; \"Ir\" abre la ruta.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 4.dp),
                            )
                        }
                    }
                    items(lista.take(50), key = { it.estacion.i }) { g ->
                        FilaGasolinera(
                            g, esLaMasBarata = masBarata != null && g.precio <= masBarata.precio + 0.005,
                            favorita = g.estacion.i.toString() in favoritas,
                            onFavorita = { cambiarFavorita(g.estacion) },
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
                // Enlaces como filas de 56 dp (antes dos enlaces pequeños en una línea, difíciles de tocar).
                Column(Modifier.padding(16.dp)) {
                    Text(
                        "Fuente: Comisión Nacional de Energía (CNE, antes CRE), precios vigentes que reporta cada gasolinera. " +
                            "La CNE no publica cuándo cambió cada precio, así que en la bomba puede ser distinto. Tu ubicación " +
                            "solo se usa en tu teléfono. No es una app del gobierno.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    FilaEnlace("Comisión Nacional de Energía", "gob.mx/cne", Fuentes.CNE)
                    FilaEnlace("Datos abiertos de precios", "Publicación oficial de precios de la CNE", Fuentes.CNE_PRECIOS)
                }
            }
        }
        }
    }
}

@Composable
private fun TarjetaResumenGasolina(
    lista: List<GasolineraCercana>,
    tipo: Combustible,
    radio: Double,
    /** Sin ubicación: "de la central de Toluca", para no creer que "a 4 km" es desde donde uno está. */
    desde: String?,
    onVer: (() -> Unit)?,
    onIr: (() -> Unit)?,
) {
    val r = resumenGasolina(lista) ?: return
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
        modifier = Modifier.fillMaxWidth().padding(16.dp),
    ) {
        Column(
            Modifier
                .then(if (onVer != null) Modifier.clickable(onClickLabel = "Ver en el mapa", onClick = onVer) else Modifier)
                .padding(20.dp)
                // liveRegion en el mismo nodo que tiene el texto: al cambiar combustible o radio, TalkBack lo lee.
                .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
        ) {
            Text(
                (if (tipo == Combustible.DIESEL) "El diésel más barato" else "La ${tipo.nombre} más barata") + " a ${radio.toInt()} km",
                style = MaterialTheme.typography.labelLarge)
            PrecioLitro(r.masBarata.precio, MaterialTheme.typography.displaySmall, FontWeight.Black)
            Text("${r.masBarata.estacion.n} · a ${distancia(r.masBarata.km)}" + (desde?.let { " $it" } ?: ""), style = MaterialTheme.typography.bodyMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
            val promedio = "Promedio cerca: ${pesos(r.promedio)}/L · ${lista.size} gasolineras"
            Text(
                promedio,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 6.dp).leerComo(hablado(promedio)),
            )
            if (r.ahorroTanque >= 1) {
                Text(
                    "Ahorras unos ${pesosRedondo(r.ahorroTanque)} en un tanque de ${LITROS_TANQUE.toInt()} litros contra la más cara (${pesos(r.masCara.precio)}).",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
        FlowRow(
            Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            if (onIr != null) BotonIr(r.masBarata.estacion.n, onIr, destacado = true)
            if (onVer != null) {
                TextButton(
                    onClick = onVer,
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onPrimaryContainer),
                ) {
                    Text("Ver en el mapa", fontWeight = FontWeight.Bold)
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, Modifier.size(ButtonDefaults.IconSize))
                }
            }
        }
    }
}

/** "Ir": abre la ruta en la app de mapas. TalkBack lo lee una sola vez, con el nombre de la gasolinera. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun BotonIr(nombre: String, onIr: () -> Unit, modifier: Modifier = Modifier, destacado: Boolean = false) {
    val semantica = modifier.clearAndSetSemantics {
        contentDescription = "Cómo llegar a $nombre, abre la app de mapas"
        role = Role.Button
        onClick { onIr(); true }
    }
    val contenido: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit = {
        Icon(Icons.Filled.Directions, contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize))
        Spacer(Modifier.width(6.dp))
        Text("Ir")
    }
    // Sobre la tarjeta verde, botón relleno (el tonal casi no se distinguía de la tarjeta).
    if (destacado) {
        Button(onClick = onIr, shapes = ButtonDefaults.shapes(), contentPadding = PaddingValues(horizontal = 16.dp), modifier = semantica, content = contenido)
    } else {
        FilledTonalButton(onClick = onIr, shapes = ButtonDefaults.shapes(), contentPadding = PaddingValues(horizontal = 14.dp), modifier = semantica, content = contenido)
    }
}

/** "$22.89/L" a la vista; "22.89 pesos el litro" para TalkBack. */
@Composable
private fun PrecioLitro(precio: Double, estilo: androidx.compose.ui.text.TextStyle, peso: FontWeight, modifier: Modifier = Modifier, leer: Boolean = true) {
    Text(
        "${pesos(precio)}/L",
        style = estilo,
        fontWeight = peso,
        modifier = modifier.then(if (leer) Modifier.leerComo("${pesos(precio)} el litro") else Modifier.clearAndSetSemantics {}),
    )
}

/** Tarjeta de la gasolinera elegida en el mapa: el texto usa todo el ancho y se despega del mapa con sombra. */
@Composable
private fun TarjetaGasolineraMapa(
    g: GasolineraCercana,
    favorita: Boolean,
    onFavorita: () -> Unit,
    diferencia: Double?,
    esLaMasBarata: Boolean,
    onIr: () -> Unit,
    onCerrar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ElevatedCard(
        shape = MaterialTheme.shapes.large,
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 6.dp),
        modifier = modifier.fillMaxWidth().padding(12.dp),
    ) {
        Column(Modifier.padding(start = 4.dp, end = 4.dp, top = 4.dp, bottom = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                BotonFavorita(g.estacion.n, favorita, onFavorita)
                Text(
                    g.estacion.n,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    // Al abrirla (o elegir otra), TalkBack dice cuál es, a cuánto y su precio.
                    modifier = Modifier.weight(1f).clearAndSetSemantics {
                        liveRegion = LiveRegionMode.Polite
                        text = androidx.compose.ui.text.AnnotatedString(
                            "${g.estacion.n}. ${detalleGasolinera(g, esLaMasBarata, diferencia)}. ${pesos(g.precio)} el litro",
                        )
                    },
                )
                IconButton(onClick = onCerrar) { Icon(Icons.Filled.Close, contentDescription = "Cerrar detalle de ${g.estacion.n}") }
            }
            Text(
                detalleGasolinera(g, esLaMasBarata, diferencia),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                // Ya lo dice el nombre (arriba), junto con el precio.
                modifier = Modifier.padding(horizontal = 12.dp).clearAndSetSemantics {},
            )
            Row(Modifier.padding(start = 12.dp, end = 8.dp, top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                PrecioLitro(g.precio, MaterialTheme.typography.headlineSmall, FontWeight.Black, Modifier.weight(1f), leer = false)
                BotonIr(g.estacion.n, onIr)
            }
        }
    }
}

@Composable
private fun BotonFavorita(nombre: String, favorita: Boolean, onFavorita: () -> Unit) {
    IconToggleButton(
        checked = favorita,
        onCheckedChange = { onFavorita() },
        modifier = Modifier.semantics { stateDescription = if (favorita) "Es favorita" else "No es favorita" },
    ) {
        Icon(
            if (favorita) Icons.Filled.Star else Icons.Outlined.StarBorder,
            contentDescription = "Favorita: $nombre",
            tint = if (favorita) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** "a 1.1 km · $1.10 por litro más que la más barata (unos $44 por tanque)". */
private fun detalleGasolinera(g: GasolineraCercana, esLaMasBarata: Boolean, diferencia: Double?): String = buildList {
    if (!g.km.isNaN()) add("a ${distancia(g.km)}")
    if (esLaMasBarata) add("la más barata")
    diferencia?.let {
        // Una favorita fuera del radio puede costar menos que la más barata cercana: no se dice "cerca".
        add(
            when {
                esLaMasBarata -> return@let
                it < -0.005 -> "${pesos(-it)} por litro menos que la más barata cerca"
                it <= 0.005 -> "mismo precio que la más barata"
                else -> "${pesos(it)} por litro más que la más barata (unos ${pesosRedondo(it * LITROS_TANQUE)} por tanque)"
            },
        )
    }
}.joinToString(" · ")

/** Sin datos de gasolina (sin conexión la primera vez): un solo mensaje con un solo "Reintentar". */
@Composable
private fun SinPreciosGasolina(error: String?, onReintentar: () -> Unit) {
    EstadoVacio(
        icono = Icons.Outlined.CloudOff,
        titulo = "Sin precios de gasolina",
        texto = (error ?: "No se pudieron descargar.") + "\nSe necesita internet para descargarlos; después se guardan en el teléfono.",
        accion = "Reintentar",
        onAccion = onReintentar,
    )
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
        BotonFavorita(g.estacion.n, favorita, onFavorita)
        // Sin mergeDescendants propio cuando la fila se toca: así el nombre, la distancia y el precio se leen como
        // parte de la fila ("…, toca dos veces para ver en el mapa") y no como un elemento aparte.
        Column(Modifier.weight(1f).then(if (onFila == null) Modifier.semantics(mergeDescendants = true) {} else Modifier)) {
            Text(g.estacion.n, fontWeight = FontWeight.Medium, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(
                detalleGasolinera(g, esLaMasBarata, diferencia),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            PrecioLitro(g.precio, MaterialTheme.typography.titleMedium, FontWeight.Bold)
        }
        Spacer(Modifier.width(8.dp))
        BotonIr(g.estacion.n, onIr)
    }
}

/** Error de descarga con botón para reintentar (también cuando ya hay datos guardados). */
@Composable
private fun AvisoError(mensaje: String, onReintentar: () -> Unit) {
    // Mismo aviso que en Precios: recuadro de error con su botón.
    Surface(
        color = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth().padding(16.dp, 8.dp),
    ) {
        Row(Modifier.padding(start = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                mensaje, style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.weight(1f).padding(vertical = 12.dp).semantics { liveRegion = LiveRegionMode.Polite },
            )
            TextButton(
                onClick = onReintentar,
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onErrorContainer),
            ) { Text("Reintentar", fontWeight = FontWeight.Bold) }
        }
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
