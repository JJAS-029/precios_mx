package mx.acomo.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.LocalGasStation
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import mx.acomo.app.data.alternativas
import mx.acomo.app.data.fechaDatos
import mx.acomo.app.data.indice
import mx.acomo.app.ui.Avisos
import mx.acomo.app.ui.BotonVolver
import mx.acomo.app.ui.EstadoVacio
import androidx.compose.ui.unit.dp
import mx.acomo.app.ui.BannerAnuncio
import mx.acomo.app.ui.LocalAvisos
import mx.acomo.app.ui.PantallaAjustes
import mx.acomo.app.ui.PantallaDetalle
import mx.acomo.app.ui.PantallaGasolina
import mx.acomo.app.ui.PantallaLista
import mx.acomo.app.ui.PantallaMandado
import mx.acomo.app.ui.PantallaMercados
import mx.acomo.app.ui.PantallaMisPrecios
import mx.acomo.app.ui.PreciosViewModel
import mx.acomo.app.ui.articuloNuevo
import mx.acomo.app.ui.theme.ModoTema
import mx.acomo.app.ui.theme.TemaAcomo

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Producto a abrir desde una notificación; se consume una sola vez (no en recreaciones).
        val productoInicial = if (savedInstanceState == null) intent.getStringExtra(AvisosPrecios.EXTRA_PRODUCTO) else null
        val pestanaInicial = if (savedInstanceState == null) intent.getStringExtra(AvisosPrecios.EXTRA_PESTANA) else null
        setContent {
            val vm: PreciosViewModel = viewModel()
            val estado by vm.estado.collectAsStateWithLifecycle()
            val oscuro = when (estado.modo) {
                ModoTema.SISTEMA -> isSystemInDarkTheme()
                ModoTema.CLARO -> false
                ModoTema.OSCURO -> true
            }
            // Íconos de la barra de estado claros u oscuros según el modo elegido en la app.
            LaunchedEffect(oscuro) {
                val estilo = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { oscuro }
                enableEdgeToEdge(statusBarStyle = estilo, navigationBarStyle = estilo)
            }
            TemaAcomo(estilo = estado.estilo, modo = estado.modo, plus = estado.plus) {
                App(vm, productoInicial, pestanaInicial)
            }
        }
    }
}

/** Destinos de la barra inferior. */
private enum class Pestana(val nombre: String, val icono: ImageVector, val iconoElegido: ImageVector) {
    PRECIOS("Precios", Icons.Outlined.Storefront, Icons.Filled.Storefront),
    MANDADO("Mandado", Icons.Outlined.ShoppingCart, Icons.Filled.ShoppingCart),
    GASOLINA("Gasolina", Icons.Outlined.LocalGasStation, Icons.Filled.LocalGasStation),
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class, androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun DetalleNoDisponible(cargando: Boolean, onVolver: () -> Unit, onCambiarMercado: () -> Unit) {
    Scaffold(topBar = { androidx.compose.material3.TopAppBar(title = { Text("Producto") }, navigationIcon = { BotonVolver(onVolver) }) }) { p ->
        if (cargando) {
            Column(
                Modifier.padding(p).fillMaxSize().padding(32.dp),
                horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
            ) {
                androidx.compose.material3.LoadingIndicator(Modifier.size(56.dp))
                Text("Cargando precios…", modifier = Modifier.padding(top = 16.dp))
            }
        } else {
            EstadoVacio(
                icono = Icons.Outlined.Storefront,
                titulo = "Sin precio en tu central",
                texto = "Este producto no se ha reportado en la central que elegiste. Puedes volver o cambiar de central.",
                modifier = Modifier.padding(p),
                accion = "Cambiar de central",
                onAccion = onCambiarMercado,
            )
        }
    }
}

/** Pantallas que se abren encima de las pestañas: "detalle/<id>", "ajustes", "misprecios", "mercados". */
private const val DETALLE = "detalle/"

@Composable
private fun App(vm: PreciosViewModel, productoInicial: String?, pestanaInicial: String? = null) {
    val estado by vm.estado.collectAsStateWithLifecycle()
    // Desde el aviso de gasolina se abre directo en Gasolina.
    var pestana by rememberSaveable { mutableStateOf(Pestana.entries.find { it.name.equals(pestanaInicial, true) } ?: Pestana.PRECIOS) }
    // Pila de pantallas encima de la pestaña; "atrás" quita la de arriba (p. ej. vuelve al producto anterior).
    val pila = rememberSaveable(saver = listSaver(save = { it.toList() }, restore = { it.toMutableStateList() })) {
        mutableStateListOf<String>()
    }
    // "Agregar productos" del mandado: Precios abre con el buscador listo.
    var enfocarBusqueda by remember { mutableStateOf(false) }
    // Conserva búsqueda y posición de cada pestaña mientras hay pantallas encima.
    val guardado = rememberSaveableStateHolder()
    val avisosHost = remember { SnackbarHostState() }
    val alcance = rememberCoroutineScope()
    val avisos = remember {
        Avisos { mensaje, accion, onAccion, breve ->
            alcance.launch {
                avisosHost.currentSnackbarData?.dismiss()
                val r = avisosHost.showSnackbar(
                    mensaje, actionLabel = accion, withDismissAction = accion == null,
                    duration = if (accion != null && !breve) SnackbarDuration.Long else SnackbarDuration.Short,
                )
                if (r == SnackbarResult.ActionPerformed) onAccion?.invoke()
            }
        }
    }
    LaunchedEffect(Unit) { productoInicial?.let { pila.add(DETALLE + it) } }

    // Si la pantalla ya está en la pila, se regresa a ella en vez de repetirla (detalle → mis precios → detalle…).
    fun abrir(ruta: String) {
        val i = pila.indexOf(ruta)
        if (i >= 0) { while (pila.size > i + 1) pila.removeAt(pila.lastIndex) } else pila.add(ruta)
    }
    fun irA(p: Pestana) { pila.clear(); pestana = p }
    val arriba = pila.lastOrNull()
    var gasEnMapa by remember { mutableStateOf(false) }
    var altoBarra by remember { mutableStateOf(0) }
    // Un "Deshacer" pertenece a la pantalla donde se hizo la acción: al cambiar de pantalla se descarta.
    LaunchedEffect(arriba, pestana) { avisosHost.currentSnackbarData?.dismiss() }

    BackHandler(enabled = pila.isNotEmpty() || pestana != Pestana.PRECIOS) {
        if (pila.isNotEmpty()) pila.removeAt(pila.lastIndex) else pestana = Pestana.PRECIOS
    }

    val indice = estado.indice
    val mercado = estado.mercadoActual

    CompositionLocalProvider(LocalAvisos provides avisos) {
        // Primera vez: tutorial de bienvenida (se puede repetir desde Ajustes).
        if (estado.tutorialPendiente || arriba == "tutorial") {
            val desdeAjustes = arriba == "tutorial"
            mx.acomo.app.ui.PantallaTutorial(desdeAjustes) {
                if (desdeAjustes) pila.removeAt(pila.lastIndex) else vm.terminarTutorial()
            }
            return@CompositionLocalProvider
        }
        // Primera vez: elegir mercado antes que nada.
        if (estado.mercado == null || arriba == "mercados") {
            PantallaMercados(
                indice = indice,
                seleccionado = estado.mercado,
                error = estado.error,
                // Si se llegó desde un producto sin precio en la central, se vuelve a ese producto con la central nueva.
                // La misma central: solo se cierra (antes la volvía a descargar).
                onElegir = { id -> if (id != estado.mercado) vm.elegirMercado(id); if (pila.size > 1) pila.removeAt(pila.lastIndex) else pila.clear() },
                onVolver = if (estado.mercado == null) null else ({ pila.removeAt(pila.lastIndex) }),
                onReintentar = vm::actualizar,
            )
            return@CompositionLocalProvider
        }

        Scaffold(
            // Con el teclado abierto (buscando) el "Deshacer" quedaba tapado: sube lo que el teclado sobrepasa a la
            // barra inferior (que queda detrás del teclado), ni más ni menos.
            snackbarHost = {
                val densidad = androidx.compose.ui.platform.LocalDensity.current
                val teclado = WindowInsets.ime.getBottom(densidad)
                val extra = with(densidad) { (teclado - altoBarra).coerceAtLeast(0).toDp() }
                SnackbarHost(avisosHost, Modifier.padding(bottom = extra))
            },
            bottomBar = {
                if (arriba == null) {
                    Column(Modifier.onSizeChanged { altoBarra = it.height }) {
                        // Sin anuncio bajo el mapa de gasolina: quedaba pegado a la tarjeta y a sus botones.
                        if (!(pestana == Pestana.GASOLINA && gasEnMapa)) BannerAnuncio(estado.plus)
                        NavigationBar {
                            Pestana.entries.forEach { p ->
                                val elegida = p == pestana
                                NavigationBarItem(
                                    selected = elegida,
                                    onClick = { irA(p) },
                                    label = { Text(p.nombre) },
                                    icon = {
                                        val n = estado.mandado.size
                                        if (p == Pestana.MANDADO && n > 0) {
                                            BadgedBox(badge = { Badge { Text("$n", Modifier.clearAndSetSemantics {}) } }) {
                                                Icon(
                                                    if (elegida) p.iconoElegido else p.icono,
                                                    contentDescription = if (n == 1) "1 producto en el mandado" else "$n productos en el mandado",
                                                )
                                            }
                                        } else {
                                            Icon(if (elegida) p.iconoElegido else p.icono, contentDescription = null)
                                        }
                                    },
                                )
                            }
                        }
                    }
                }
            },
        ) { relleno ->
            Box(Modifier.fillMaxSize().padding(relleno).consumeWindowInsets(relleno)) {
                when {
                    arriba != null && arriba.startsWith(DETALLE) -> {
                        val id = arriba.removePrefix(DETALLE)
                        val producto = estado.datosActuales?.productos?.find { it.id == id }
                        if (producto != null && indice != null && mercado != null) {
                            PantallaDetalle(
                                indice = indice,
                                producto = producto,
                                mercado = mercado,
                                ultimoLugar = estado.ultimoLugar,
                                fechaDatos = estado.datosActuales?.fechaDatos.orEmpty(),
                                onGuardarPrecio = { precio, mayoreo, lugar -> vm.guardarPrecio(producto, precio, mayoreo, lugar) },
                                onDeshacerGuardado = vm::borrarRegistro,
                                onCambiarLugar = vm::cambiarLugar,
                                onVerMisPrecios = { abrir("misprecios") },
                                hayMisPrecios = estado.registros.isNotEmpty(),
                                ultimoAnotado = estado.registros.filter { it.productoId == producto.id }.maxByOrNull { it.id }?.let { u ->
                                    "La última vez anotaste ${mx.acomo.app.data.pesos(u.precio)}${u.sufijo}, el ${mx.acomo.app.data.fechaCorta(u.fecha)}" +
                                        (if (u.lugar.isBlank()) "." else ", en ${u.lugar}.")
                                },
                                alternativas = remember(producto, estado.datosActuales) {
                                    alternativas(producto, estado.datosActuales?.productos.orEmpty())
                                },
                                onAbrirProducto = { abrir(DETALLE + it) },
                                enMandado = estado.mandado.find { it.productoId == producto.id },
                                onPonerEnMandado = { vm.ponerEnMandado(producto, it) },
                                onAbrirMandado = { irA(Pestana.MANDADO) },
                                seguido = producto.id in estado.seguidos,
                                onSeguir = { vm.seguir(producto, it) },
                                avisosActivos = estado.avisos,
                                onActivarAvisos = { vm.cambiarAvisos(true) },
                                favorito = producto.id in estado.favoritos,
                                onFavorito = { vm.cambiarFavorito(producto) },
                                temporada = estado.temporada?.indice(producto.id),
                                aniosTemporada = estado.temporada?.desde?.take(4)?.toIntOrNull()
                                    ?.let { "${java.time.LocalDate.now().year - it} años" } ?: "varios años",
                                onVolver = { pila.removeAt(pila.lastIndex) },
                            )
                        } else {
                            // Los datos aún cargan (p. ej. al abrir desde una notificación) o el producto no está en esta central.
                            DetalleNoDisponible(
                                cargando = estado.cargando,
                                onVolver = { pila.removeAt(pila.lastIndex) },
                                onCambiarMercado = { abrir("mercados") },
                            )
                        }
                    }
                    arriba == "ajustes" -> {
                        val compra by vm.compra.collectAsStateWithLifecycle()
                        LaunchedEffect(Unit) { vm.refrescarCompras() }
                        PantallaAjustes(
                            estilo = estado.estilo,
                            modo = estado.modo,
                            plus = estado.plus,
                            compra = compra,
                            onComprar = vm::comprarPlus,
                            onLimpiarMensajeCompra = vm::limpiarMensajeCompra,
                            avisos = estado.avisos,
                            seguidos = estado.seguidos,
                            onAvisos = vm::cambiarAvisos,
                            onDejarDeSeguir = vm::dejarDeSeguir,
                            onAbrirProducto = { abrir(DETALLE + it) },
                            onVolverASeguir = vm::volverASeguir,
                            avisosTemporada = estado.avisosTemporada,
                            onAvisosTemporada = vm::cambiarAvisosTemporada,
                            avisosGasolina = estado.avisosGasolina,
                            onAvisosGasolina = vm::cambiarAvisosGasolina,
                            gasolineras = estado.gasolinerasFavoritas.size,
                            combustible = estado.combustible.nombre,
                            onPermiso = vm::permisoNotificacionesCambio,
                            onEstilo = vm::elegirEstilo,
                            onModo = vm::elegirModo,
                            onCambiarPlus = vm::cambiarPlus,
                            onVolver = { pila.removeAt(pila.lastIndex) },
                            mercado = estado.mercadoActual,
                            onCambiarMercado = { abrir("mercados") },
                            onVerTutorial = { abrir("tutorial") },
                        )
                    }
                    arriba == "misprecios" -> PantallaMisPrecios(
                        registros = estado.registros,
                        mercados = indice?.mercados.orEmpty().associate { it.id to "${it.nombre}, ${it.ciudad}" },
                        mercadoActual = estado.mercado,
                        ciudades = indice?.mercados.orEmpty().associate { it.id to it.ciudad },
                        categorias = estado.datos?.productos.orEmpty().associate { it.id to it.categoria },
                        onBorrar = vm::borrarRegistro,
                        onAbrirProducto = { abrir(DETALLE + it) },
                        onVerProductos = { irA(Pestana.PRECIOS) },
                        onVolver = { pila.removeAt(pila.lastIndex) },
                    )
                    else -> guardado.SaveableStateProvider(pestana.name) {
                        when (pestana) {
                            Pestana.PRECIOS -> PantallaLista(
                                estado = estado,
                                enfocarBusqueda = enfocarBusqueda,
                                onBusquedaEnfocada = { enfocarBusqueda = false },
                                onCambiarMercado = { abrir("mercados") },
                                onActualizar = vm::actualizar,
                                onAbrirProducto = { abrir(DETALLE + it) },
                                onAbrirMisPrecios = { abrir("misprecios") },
                                onAbrirAjustes = { abrir("ajustes") },
                                onAgregarMandado = { p -> vm.ponerEnMandado(p, articuloNuevo(p)) },
                                onQuitarMandado = { p -> vm.ponerEnMandado(p, null) },
                                onRestaurarMandado = vm::restaurarArticulo,
                            )
                            Pestana.MANDADO -> PantallaMandado(
                                articulos = estado.mandado,
                                productos = estado.datosActuales?.productos.orEmpty(),
                                mercado = mercado?.ciudad.orEmpty(),
                                fechaDatos = estado.datosActuales?.fechaDatos.orEmpty(),
                                listas = estado.listas,
                                onCambiar = vm::cambiarArticulo,
                                onRestaurar = vm::restaurarArticulo,
                                onAbrirProducto = { abrir(DETALLE + it) },
                                onVaciar = vm::vaciarMandado,
                                onGuardarLista = vm::guardarLista,
                                onCargarLista = vm::cargarLista,
                                onBorrarLista = vm::borrarLista,
                                onAgregarProductos = { enfocarBusqueda = true; irA(Pestana.PRECIOS) },
                            )
                            Pestana.GASOLINA -> PantallaGasolina(
                                datos = estado.gasolina,
                                cargando = estado.cargandoGasolina,
                                error = estado.errorGasolina,
                                mercado = mercado,
                                favoritas = estado.gasolinerasFavoritas,
                                onFavorita = vm::cambiarGasolineraFavorita,
                                onCargar = { vm.cargarGasolina(forzar = estado.errorGasolina != null) },
                                onRecargar = { vm.cargarGasolina(forzar = true) },
                                onVistaMapa = { gasEnMapa = it },
                                combustible = estado.combustible,
                                onCombustible = vm::elegirCombustible,
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun <T> List<T>.toMutableStateList() = mutableStateListOf<T>().also { it.addAll(this) }
