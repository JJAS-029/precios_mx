package mx.acomo.app.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import kotlinx.coroutines.launch
import mx.acomo.app.data.elUnidad
import mx.acomo.app.data.sufijo
import mx.acomo.app.data.ArticuloMandado
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextField
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material.icons.filled.Check
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.background
import mx.acomo.app.data.factorMenudeo
import mx.acomo.app.data.pesosRedondo
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.width
import androidx.compose.ui.graphics.Brush
import mx.acomo.app.data.cantidad
import mx.acomo.app.data.DIAS_DESACTUALIZADO
import mx.acomo.app.data.diasDesde
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import mx.acomo.app.R
import mx.acomo.app.data.MESES_LARGOS
import mx.acomo.app.data.Producto
import mx.acomo.app.data.Resumen
import mx.acomo.app.data.coincide
import mx.acomo.app.data.deTemporada
import mx.acomo.app.data.fechaDatos
import mx.acomo.app.data.mesActual
import mx.acomo.app.data.nombreVisible
import mx.acomo.app.data.pesos
import mx.acomo.app.data.porcentaje
import mx.acomo.app.data.resumen
import mx.acomo.app.data.sugerenciasCambio
import kotlin.math.abs
import kotlin.math.roundToInt

/** Un producto "está barato" si su precio está al menos 8 % abajo de su promedio de 8 semanas. */
private const val UMBRAL_BARATO = -8.0

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PantallaLista(
    estado: EstadoUi,
    onCambiarMercado: () -> Unit,
    onActualizar: () -> Unit,
    onAbrirProducto: (String) -> Unit,
    onAbrirMisPrecios: () -> Unit,
    onAbrirAjustes: () -> Unit,
    onAgregarMandado: (Producto) -> Unit,
    onQuitarMandado: (Producto) -> Unit,
    onRestaurarMandado: (ArticuloMandado, Int) -> Unit,
    /** Al llegar desde "Agregar productos" del mandado. */
    enfocarBusqueda: Boolean = false,
    onBusquedaEnfocada: () -> Unit = {},
) {
    var busqueda by rememberSaveable { mutableStateOf("") }
    var filtro by rememberSaveable { mutableStateOf(Filtro.TODOS) }
    // Desde Mandado ("Agregar productos"): búsqueda limpia y el teclado listo para escribir.
    val focoBusqueda = remember { androidx.compose.ui.focus.FocusRequester() }
    val tecladoLista = LocalSoftwareKeyboardController.current
    LaunchedEffect(enfocarBusqueda) {
        if (enfocarBusqueda) {
            busqueda = ""
            filtro = Filtro.TODOS
            kotlinx.coroutines.delay(250)
            runCatching { focoBusqueda.requestFocus() }
            tecladoLista?.show()
            onBusquedaEnfocada()
        }
    }
    var menu by remember { mutableStateOf(false) }
    val teclado = LocalSoftwareKeyboardController.current
    val avisos = LocalAvisos.current
    val datos = estado.datosActuales
    val enMandado = remember(estado.mandado) { estado.mandado.map { it.productoId }.toSet() }
    val listaEstado = rememberLazyListState()
    val alcance = rememberCoroutineScope()
    // Al cambiar la búsqueda o el filtro, la lista vuelve arriba para ver el conteo y los primeros resultados.
    fun alInicio() { alcance.launch { listaEstado.scrollToItem(0) } }
    // "Actualizar precios" del menú: al terminar sin error se confirma (si no, parecía que no pasaba nada).
    var pidioActualizar by remember { mutableStateOf(false) }
    LaunchedEffect(estado.cargando) {
        if (!estado.cargando && pidioActualizar) {
            pidioActualizar = false
            // Con error, también abajo: el recuadro de arriba no se ve si la lista está desplazada.
            if (estado.error == null) avisos.mostrar("Precios al día.", null, null)
            else avisos.mostrar(estado.error, "Reintentar") { pidioActualizar = true; onActualizar() }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    Image(
                        painter = painterResource(R.drawable.logo_koala),
                        contentDescription = null,
                        modifier = Modifier.padding(start = 12.dp, end = 8.dp).size(40.dp),
                    )
                },
                title = { Text("¿A cómo?", fontWeight = FontWeight.Bold, maxLines = 1, modifier = Modifier.semantics { heading() }) },
                actions = {
                    IconButton(onClick = onAbrirAjustes) { Icon(Icons.Outlined.Settings, contentDescription = "Ajustes") }
                    Box {
                        IconButton(onClick = { menu = true }) { Icon(Icons.Filled.MoreVert, contentDescription = "Más opciones") }
                        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                            DropdownMenuItem(
                                text = { Text("Mis precios") },
                                leadingIcon = { Icon(Icons.AutoMirrored.Outlined.ReceiptLong, contentDescription = null) },
                                onClick = { menu = false; onAbrirMisPrecios() },
                            )
                            DropdownMenuItem(
                                text = { Text("Actualizar precios") },
                                leadingIcon = { Icon(Icons.Filled.Refresh, contentDescription = null) },
                                onClick = { menu = false; pidioActualizar = true; onActualizar() },
                            )
                        }
                    }
                },
            )
        },
    ) { padding ->
        if (datos == null) {
            Column(Modifier.padding(padding)) {
                BotonMercado(estado.mercadoActual, onCambiarMercado, Modifier.padding(top = 8.dp))
                SinDatos(estado, onActualizar)
            }
            return@Scaffold
        }

        // Productos con datos en el mercado elegido, con su resumen.
        val conResumen: List<Pair<Producto, Resumen>> = remember(datos) {
            datos.productos
                .mapNotNull { p -> p.resumen()?.let { p to it } }
                .sortedBy { it.first.nombreVisible }
        }
        val filtrados = remember(conResumen, busqueda, filtro) {
            conResumen.filter { it.first.coincide(busqueda) && filtro.incluye(it.first) }
        }
        val portada = busqueda.isBlank() && filtro == Filtro.TODOS
        val cambios = remember(datos) { sugerenciasCambio(datos.productos) }
        val favoritos = remember(conResumen, estado.favoritos) { conResumen.filter { it.first.id in estado.favoritos } }
        val deTemporada = remember(datos, estado.temporada) { estado.temporada?.deTemporada(datos.productos).orEmpty() }
        val baratos = remember(conResumen) {
            conResumen.filter { it.second.vsPromedio <= UMBRAL_BARATO && !it.first.dudoso }.sortedBy { it.second.vsPromedio }.take(8)
        }
        // Tocar el carrito agrega; tocar la palomita lo quita. Las dos con "Deshacer" por si fue sin querer.
        val agregar = { p: Producto ->
            if (p.id in enMandado) {
                // Deshacer devuelve la misma cantidad y lugar que tenía (p. ej. 2.5 kg), no la cantidad inicial.
                val i = estado.mandado.indexOfFirst { it.productoId == p.id }
                val antes = estado.mandado.getOrNull(i)
                onQuitarMandado(p)
                avisos.mostrar("Quitaste ${p.nombreVisible.lowercase()} del mandado.", "Deshacer", {
                    if (antes != null) onRestaurarMandado(antes, i) else onAgregarMandado(p)
                }, breve = true)
            } else {
                onAgregarMandado(p)
                // Dice cuánto se agregó (1 kg, 250 g o 1 pieza): se ajusta en Mandado si hace falta.
                avisos.mostrar("Agregaste ${cantidad(articuloNuevo(p))} de ${p.nombreVisible.lowercase()} al mandado.", "Deshacer", { onQuitarMandado(p) }, breve = true)
            }
        }
        val fila: @Composable (Pair<Producto, Resumen>) -> Unit = { (p, r) ->
            FilaProducto(p, r, p.id in enMandado, onAbrirProducto) { agregar(p) }
        }

        PullToRefreshBox(
            isRefreshing = estado.cargando,
            onRefresh = onActualizar,
            modifier = Modifier.padding(padding).fillMaxSize(),
        ) {
          // Buscador y filtros fijos arriba: al bajar por la lista siguen a la mano (uso con una sola mano en el mercado).
          // imePadding: con el teclado abierto se puede llegar al último resultado.
          Column(Modifier.fillMaxSize().imePadding()) {
            Column(Modifier.background(MaterialTheme.colorScheme.surface)) {
                CampoBusqueda(
                    valor = busqueda,
                    onCambio = {
                        // Al empezar a escribir se busca en todas las categorías: con "Frutas" activo, "jitomate" no salía.
                        if (busqueda.isBlank() && it.isNotBlank()) filtro = Filtro.TODOS
                        busqueda = it
                        alInicio()
                    },
                    texto = "Buscar: jitomate, limón…",
                    descripcion = "Buscar producto",
                    foco = focoBusqueda,
                    modifier = Modifier.padding(16.dp, 4.dp, 16.dp, 4.dp),
                )
                // Si hay más filtros a la derecha (Huevo, Pollo), el borde se desvanece: se nota que hay más.
                val filtrosEstado = rememberLazyListState()
                Box {
                LazyRow(
                    state = filtrosEstado,
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.selectableGroup(),
                ) {
                    items(Filtro.entries.toList()) { f ->
                        FilterChip(
                            selected = f == filtro,
                            onClick = { filtro = f; alInicio() },
                            modifier = Modifier.semantics { role = Role.RadioButton },
                            border = bordeChip(f == filtro),
                            label = { Text(f.nombre) },
                            leadingIcon = if (f == filtro) ({ Icon(Icons.Filled.Check, contentDescription = null, Modifier.size(FilterChipDefaults.IconSize)) }) else null,
                        )
                    }
                }
                if (filtrosEstado.canScrollForward) {
                    val fondo = MaterialTheme.colorScheme.surface
                    Box(
                        Modifier.align(Alignment.CenterEnd).width(48.dp).height(48.dp)
                            .background(Brush.horizontalGradient(listOf(fondo.copy(alpha = 0f), fondo))),
                    )
                }
                }
                HorizontalDivider(Modifier.padding(top = 4.dp), color = MaterialTheme.colorScheme.outlineVariant)
            }
            LazyColumn(Modifier.weight(1f).fillMaxWidth(), state = listaEstado, contentPadding = PaddingValues(bottom = 24.dp)) {
                // Al buscar, los resultados van primero (con el teclado abierto solo cabía uno). Al filtrar por
                // categoría (sin teclado) se mantienen la central y la fecha: se sigue sabiendo qué se consulta.
                if (busqueda.isBlank()) {
                    item {
                        BotonMercado(estado.mercadoActual, onCambiarMercado, Modifier.padding(top = 4.dp))
                        LineaActualizacion(
                            ultimaFecha = datos.fechaDatos,
                            revisado = estado.indice?.generado,
                            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 6.dp),
                        )
                        // Qué es "hasta", desde arriba: las tarjetas de abajo ya lo usan.
                        if (portada) Text(
                            "\"Hasta\" es lo justo por kilo (o por pieza) en mercado o tianguis; el mayoreo es lo que se paga en la central.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 2.dp),
                        )
                    }
                } else {
                    // Al buscar o filtrar: el aviso de datos viejos también se ve.
                    val dias = diasDesde(datos.fechaDatos)
                    if (dias != null && dias > DIAS_DESACTUALIZADO) item {
                        LineaActualizacion(datos.fechaDatos, null, Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp))
                    }
                }
                estado.error?.let { msg -> item { Aviso(msg, onActualizar) } }

                if (portada && favoritos.isNotEmpty()) {
                    item { EncabezadoSeccion("Mis favoritos") }
                    items(favoritos, key = { "f-" + it.first.id }) { fila(it) }
                }
                if (portada && baratos.isNotEmpty()) {
                    item { EncabezadoSeccion("Barato esta semana") }
                    item {
                        LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(baratos, key = { "b-" + it.first.id }) { (p, r) -> TarjetaBarato(p, r, p.id in enMandado, { agregar(p) }) { onAbrirProducto(p.id) } }
                        }
                    }
                }
                if (portada && deTemporada.isNotEmpty()) {
                    item { EncabezadoSeccion("De temporada en ${MESES_LARGOS[mesActual()]}") }
                    item { SeccionTemporada(deTemporada, onAbrirProducto, enMandado) { agregar(it) } }
                }
                if (portada && cambios.isNotEmpty()) {
                    item { EncabezadoSeccion("Está caro, mejor cambia") }
                    item { SeccionCambios(cambios, onAbrirProducto) }
                }
                item {
                    EncabezadoSeccion(
                        when {
                            busqueda.isNotBlank() -> "Resultados (${filtrados.size})"
                            filtro != Filtro.TODOS -> "${filtro.nombre} (${filtrados.size})"
                            else -> "Todos los productos"
                        },
                        Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    )
                    // Pista breve al ver una categoría: en la portada ya está la explicación arriba, y al buscar
                    // con el teclado abierto se deja el espacio a los resultados.
                    if (!portada && busqueda.isBlank()) Text(
                        "\"Hasta\": lo justo en el puesto. Abajo, el mayoreo y su cambio en la semana (sem.).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 4.dp)
                            .leerComo("\"Hasta\" es lo justo en el puesto. Abajo, el mayoreo y su cambio en la semana."),
                    )
                }
                items(filtrados, key = { it.first.id }) { fila(it) }

                if (filtrados.isEmpty()) {
                    item {
                        val ciudad = estado.mercadoActual?.ciudad.orEmpty()
                        val conFiltro = busqueda.isNotBlank() && filtro != Filtro.TODOS
                        Column(Modifier.padding(16.dp)) {
                            Text(
                                when {
                                    conFiltro -> "No encontramos \"$busqueda\" en ${filtro.nombre.lowercase()}."
                                    busqueda.isNotBlank() -> "No encontramos \"$busqueda\" en $ciudad."
                                    else -> "No hay productos de ${filtro.nombre.lowercase()} en $ciudad esta semana."
                                },
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            if (conFiltro) {
                                TextButton(onClick = { filtro = Filtro.TODOS }) { Text("Buscar \"$busqueda\" en todos") }
                                TextButton(onClick = { busqueda = "" }) { Text("Borrar la búsqueda y ver ${filtro.nombre.lowercase()}") }
                            } else {
                                TextButton(onClick = { busqueda = ""; filtro = Filtro.TODOS }) { Text("Ver todos los productos") }
                            }
                        }
                    }
                }
                item { FuenteSniim("Precios de mayoreo por kilo (o por pieza, si así los reporta la central).", Modifier.padding(16.dp)) }
            }
          }
        }
    }
}

/** "Tomate verde, 12 pesos el kilo, 50 por ciento abajo de su promedio". */
/** Precio justo en el puesto (lo que la persona necesita en el mercado): mayoreo más el margen de menudeo. */
private fun precioJusto(p: Producto, mayoreo: Double): Double = mayoreo * factorMenudeo(p.categoria)

/** Factor de ancho de las tarjetas de carrusel según la letra del sistema (1 a 1.4). */
@Composable
internal fun escalaTarjeta(): Float = LocalDensity.current.fontScale.coerceIn(1f, 1.6f)

private fun descripcionPrecio(p: Producto, precio: Double, vsPromedio: Double?): String = buildString {
    append(p.nombreVisible).append(", precio justo hasta ").append(pesosRedondo(precioJusto(p, precio))).append(" ").append(p.elUnidad)
    append(", mayoreo ").append(pesos(precio))
    vsPromedio?.let {
        val r = it.roundToInt()
        if (r != 0) append(", ${abs(r)} por ciento ${if (r < 0) "abajo" else "arriba"} de lo normal")
    }
}

@Composable
private fun TarjetaBarato(p: Producto, r: Resumen, enMandado: Boolean, onAgregar: () -> Unit, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
        ),
        // Con letra grande la tarjeta crece (hasta 280 dp) para que "hasta $106/kg" no se parta.
        modifier = Modifier.widthIn(min = 160.dp * escalaTarjeta(), max = 200.dp * escalaTarjeta())
            .semantics { onClick(label = "Ver precio") { onClick(); true } },
    ) {
        Box {
        // La descripción completa en el contenido; el carrito queda como botón aparte para TalkBack.
        Column(Modifier.padding(14.dp).clearAndSetSemantics { contentDescription = descripcionPrecio(p, r.actual.frec, r.vsPromedio) }) {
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
            Text("hasta ${pesosRedondo(precioJusto(p, r.actual.frec))}${p.sufijo}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
            Text("mayoreo ${pesos(r.actual.frec)}", style = MaterialTheme.typography.labelMedium)
            Text("${abs(r.vsPromedio).roundToInt()}% abajo de lo normal", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        }
        BotonCarritoTarjeta(p.nombreVisible, enMandado, onAgregar, Modifier.align(Alignment.TopEnd).padding(6.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FilaProducto(
    p: Producto,
    r: Resumen,
    enMandado: Boolean,
    onAbrir: (String) -> Unit,
    onAgregar: () -> Unit,
) {
    val grande = LocalDensity.current.fontScale >= 1.3f
    val precioHablado = (if (p.dudoso) "dato dudoso del SNIIM, " else "precio justo ") +
        "hasta ${pesosRedondo(precioJusto(p, r.actual.frec))} ${p.elUnidad}, mayoreo ${pesos(r.actual.frec)}" +
        (r.cambioSemanal?.let { ", " + cambioHablado(it, "contra la semana pasada") } ?: "")
    ListItem(
        leadingContent = { InsigniaProducto(p) },
        headlineContent = { Text(p.nombreVisible, fontWeight = FontWeight.Medium, maxLines = 2, overflow = TextOverflow.Ellipsis) },
        supportingContent = {
            val calidad = if (p.calidad.isBlank() || p.calidad == "Primera") "" else " · ${p.calidad}"
            Column {
                Text("${categoriaVisible(p)}$calidad")
                // Con letra grande, el precio va aquí (a la derecha aplastaba el nombre).
                if (grande) Text(
                    (if (p.dudoso) "dato dudoso · " else "") + "hasta ${pesosRedondo(precioJusto(p, r.actual.frec))}${p.sufijo}",
                    style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.leerComo(precioHablado),
                )
                // Mayoreo y su cambio: dato secundario (TalkBack lo lee junto al precio, a la derecha).
                // FlowRow: con letra grande "▲ +13%" baja completo en vez de partirse.
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    itemVerticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clearAndSetSemantics {},
                ) {
                    Text("mayoreo ${pesos(r.actual.frec)}", style = MaterialTheme.typography.labelMedium)
                    Cambio(r.cambioSemanal)
                    // "sem.": el cambio es contra la semana pasada (no contra lo normal, como en las tarjetas de arriba).
                    if (r.cambioSemanal != null && abs(r.cambioSemanal) >= 0.5) Text("sem.", style = MaterialTheme.typography.labelMedium)
                }
            }
        },
        trailingContent = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (!grande) Column(
                    horizontalAlignment = Alignment.End,
                    modifier = Modifier.leerComo(precioHablado),
                ) {
                    // Un precio dudoso no se presenta como "precio justo".
                    if (p.dudoso) Text("dato dudoso", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.error)
                    else Text("hasta", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    // La cifra con el color del nombre (en el lado derecho de ListItem salía gris).
                    Text("${pesosRedondo(precioJusto(p, r.actual.frec))}${p.sufijo}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                }
                IconButton(onClick = onAgregar) {
                    if (enMandado) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = "Quitar ${p.nombreVisible} del mandado", tint = MaterialTheme.colorScheme.primary)
                    } else {
                        Icon(Icons.Filled.AddShoppingCart, contentDescription = "Agregar ${p.nombreVisible} al mandado")
                    }
                }
            }
        },
        colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.clickable(onClickLabel = "Ver precio") { onAbrir(p.id) },
    )
}

/** Aviso de error (p. ej. sin conexión) con botón para reintentar. */
@Composable
private fun Aviso(texto: String, onReintentar: () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth().padding(16.dp, 8.dp),
    ) {
        Row(Modifier.padding(start = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(texto, Modifier.weight(1f).padding(vertical = 12.dp).semantics { liveRegion = LiveRegionMode.Polite }, style = MaterialTheme.typography.bodySmall)
            TextButton(
                onClick = onReintentar,
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onErrorContainer),
            ) { Text("Reintentar", fontWeight = FontWeight.Bold) }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SinDatos(estado: EstadoUi, onReintentar: () -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        if (estado.cargando) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                LoadingIndicator(Modifier.size(56.dp))
                Text(
                    "Descargando los precios de esta semana…",
                    modifier = Modifier.padding(top = 12.dp).semantics { liveRegion = LiveRegionMode.Polite },
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            EstadoVacio(
                icono = Icons.Outlined.CloudOff,
                titulo = "Sin precios",
                texto = (estado.error ?: "No se pudieron descargar los precios.") +
                    "\nLa primera vez se necesita internet; después funciona sin conexión.",
                accion = "Reintentar",
                onAccion = onReintentar,
            )
        }
    }
}
