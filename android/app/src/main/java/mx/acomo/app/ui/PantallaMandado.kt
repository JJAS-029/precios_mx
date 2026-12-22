package mx.acomo.app.ui

import androidx.compose.foundation.layout.size

import androidx.compose.ui.semantics.heading

import androidx.compose.foundation.verticalScroll

import androidx.compose.foundation.rememberScrollState

import androidx.compose.foundation.layout.BoxWithConstraints

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import mx.acomo.app.data.ArticuloMandado
import mx.acomo.app.data.LineaMandado
import mx.acomo.app.data.ListaGuardada
import mx.acomo.app.data.Producto
import mx.acomo.app.data.articuloPorPiezas
import mx.acomo.app.data.cantidad
import mx.acomo.app.data.mandadoTexto
import mx.acomo.app.data.masKg
import mx.acomo.app.data.menosKg
import mx.acomo.app.data.nombreVisible
import mx.acomo.app.data.pesoPieza
import mx.acomo.app.data.pesoPiezaAprox
import mx.acomo.app.data.porPieza
import mx.acomo.app.data.sufijo
import mx.acomo.app.data.elUnidad
import mx.acomo.app.data.pesosRedondo
import mx.acomo.app.data.presupuesto
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PantallaMandado(
    articulos: List<ArticuloMandado>,
    productos: List<Producto>,
    mercado: String,
    /** Fecha (AAAA-MM-DD) de los precios usados en el cálculo. */
    fechaDatos: String = "",
    listas: List<ListaGuardada>,
    onCambiar: (ArticuloMandado) -> Unit,
    /** Deshacer: vuelve a poner el artículo en su posición. */
    onRestaurar: (ArticuloMandado, Int) -> Unit,
    onAbrirProducto: (String) -> Unit,
    onVaciar: () -> Unit,
    onGuardarLista: (String) -> Unit,
    onCargarLista: (ListaGuardada) -> Unit,
    onBorrarLista: (String) -> Unit,
    onAgregarProductos: () -> Unit,
) {
    val contexto = LocalContext.current
    val avisos = LocalAvisos.current
    val p = remember(articulos, productos) { presupuesto(articulos, productos) }
    var confirmarVaciar by remember { mutableStateOf(false) }
    var guardando by remember { mutableStateOf(false) }
    var porCargar by remember { mutableStateOf<ListaGuardada?>(null) }
    var porBorrar by remember { mutableStateOf<String?>(null) }

    // Última lista usada: al guardar de nuevo se propone su nombre (para reemplazarla sin reescribirlo).
    var ultimaUsada by rememberSaveable { mutableStateOf<String?>(null) }
    val usar = { l: ListaGuardada -> onCargarLista(l); ultimaUsada = l.nombre }
    val cargar = { l: ListaGuardada -> if (articulos.isEmpty()) usar(l) else porCargar = l }
    // Cambiar cantidad; si el artículo se quita, se ofrece deshacer.
    val cambiar = { nuevo: ArticuloMandado ->
        val posicion = articulos.indexOfFirst { it.productoId == nuevo.productoId }
        val anterior = articulos.getOrNull(posicion)
        onCambiar(nuevo)
        if (nuevo.kg <= 0.0 && anterior != null) {
            avisos.mostrar("Quitaste ${anterior.nombre.lowercase()} del mandado.", "Deshacer") { onRestaurar(anterior, posicion) }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mi mandado", modifier = Modifier.semantics { heading() }) },
                actions = {
                    if (articulos.isNotEmpty()) TextButton(onClick = { confirmarVaciar = true }) { Text("Vaciar") }
                },
            )
        },
    ) { padding ->
        if (articulos.isEmpty()) {
            // Con desplazamiento: con varias listas guardadas o letra grande, ya no se aplasta ni se corta.
            BoxWithConstraints(Modifier.padding(padding).fillMaxSize()) {
            val alto = maxHeight
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                EstadoVacio(
                    icono = Icons.Outlined.ShoppingCart,
                    titulo = "Tu mandado está vacío",
                    texto = "Toca el carrito junto a un producto para agregarlo y calcular cuánto vas a gastar.",
                    accion = "Agregar productos",
                    onAccion = onAgregarProductos,
                    modifier = Modifier.heightIn(min = if (listas.isEmpty()) alto else alto * 0.6f),
                )
                if (listas.isNotEmpty()) {
                    EncabezadoSeccion("O usa una de tus listas")
                    FilasListas(listas, cargar) { porBorrar = it }
                    Spacer(Modifier.height(16.dp))
                }
            }
            }
        } else {
            LazyColumn(Modifier.padding(padding).fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
                item { TarjetaTotal(p, articulos.size, mercado, fechaDatos, onCompartir = {
                    val envio = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, mandadoTexto(p, mercado))
                    }
                    contexto.startActivity(Intent.createChooser(envio, "Compartir mandado"))
                }, onGuardar = { guardando = true }) }
                item {
                    Text(
                        "Toca un producto para revisar su precio en el puesto.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 4.dp),
                    )
                }
                items(p.lineas, key = { it.articulo.productoId }) { l ->
                    FilaMandado(l, cambiar, onAbrirProducto)
                    HorizontalDivider(Modifier.padding(horizontal = 16.dp))
                }
                item {
                    TextButton(onClick = onAgregarProductos, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize))
                        Spacer(Modifier.width(8.dp))
                        Text("Agregar productos")
                    }
                }
                if (listas.isNotEmpty()) {
                    item { EncabezadoSeccion("Mis listas") }
                    item { FilasListas(listas, cargar) { porBorrar = it } }
                }
                item {
                    Text(
                        "Estimado con el precio de mayoreo de esta semana más el margen típico de venta al menudeo. " +
                            "Las piezas se calculan con un peso promedio. El precio real puede variar según el puesto.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp),
                    )
                }
            }
        }
    }

    if (confirmarVaciar) {
        AlertDialog(
            onDismissRequest = { confirmarVaciar = false },
            title = { Text("¿Vaciar el mandado?") },
            text = { Text("Se quitarán todos los productos de la lista.") },
            confirmButton = { TextButton(onClick = { onVaciar(); confirmarVaciar = false }) { Text("Vaciar") } },
            dismissButton = { TextButton(onClick = { confirmarVaciar = false }) { Text("Cancelar") } },
        )
    }
    if (guardando) {
        var nombre by remember {
            mutableStateOf(
                ultimaUsada?.takeIf { u -> listas.any { it.nombre == u } }
                    ?: if (listas.isEmpty()) "Mandado de la semana" else "",
            )
        }
        val repetida = listas.any { it.nombre.equals(nombre.trim(), ignoreCase = true) }
        AlertDialog(
            onDismissRequest = { guardando = false },
            title = { Text("Guardar lista") },
            text = {
                Column {
                    Text("Para volver a usarla con un toque.")
                    OutlinedTextField(
                        value = nombre,
                        onValueChange = { nombre = it.take(40) },
                        singleLine = true,
                        label = { Text("Nombre de la lista") },
                        supportingText = if (repetida) ({ Text("Ya tienes una lista con ese nombre: se va a reemplazar.") }) else null,
                        modifier = Modifier.padding(top = 12.dp),
                    )
                }
            },
            confirmButton = {
                TextButton(enabled = nombre.isNotBlank(), onClick = {
                    onGuardarLista(nombre)
                    guardando = false
                    avisos.mostrar("Lista \"${nombre.trim()}\" guardada.", null, null)
                }) { Text(if (repetida) "Reemplazar" else "Guardar") }
            },
            dismissButton = { TextButton(onClick = { guardando = false }) { Text("Cancelar") } },
        )
    }
    porCargar?.let { l ->
        AlertDialog(
            onDismissRequest = { porCargar = null },
            title = { Text("¿Usar \"${l.nombre}\"?") },
            text = { Text("Se reemplaza el mandado actual por esta lista (${l.articulos.size} productos).") },
            confirmButton = { TextButton(onClick = { usar(l); porCargar = null }) { Text("Usar lista") } },
            dismissButton = { TextButton(onClick = { porCargar = null }) { Text("Cancelar") } },
        )
    }
    porBorrar?.let { nombre ->
        AlertDialog(
            onDismissRequest = { porBorrar = null },
            title = { Text("¿Borrar \"$nombre\"?") },
            text = { Text("La lista guardada se borra; tu mandado actual no cambia.") },
            confirmButton = { TextButton(onClick = { onBorrarLista(nombre); porBorrar = null }) { Text("Borrar") } },
            dismissButton = { TextButton(onClick = { porBorrar = null }) { Text("Cancelar") } },
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)
@Composable
private fun TarjetaTotal(p: mx.acomo.app.data.Presupuesto, n: Int, mercado: String, fechaDatos: String, onCompartir: () -> Unit, onGuardar: () -> Unit) {
    val sobre = MaterialTheme.colorScheme.onPrimaryContainer
    // Botones con el color de texto de la tarjeta: se ven bien en cualquier tema.
    val colores = ButtonDefaults.outlinedButtonColors(contentColor = sobre)
    val borde = BorderStroke(1.dp, sobre.copy(alpha = 0.85f))
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer, contentColor = sobre),
        modifier = Modifier.fillMaxWidth().padding(16.dp),
    ) {
        Column(Modifier.padding(20.dp)) {
            // La suma de lo que se ve en cada fila (ya redondeado): así el total siempre cuadra con la lista.
            val total = p.totalEstimado
            // Sin liveRegion: al tocar + o − ya se anuncia la nueva cantidad (dos anuncios se interrumpían).
            Column(Modifier.semantics(mergeDescendants = true) {}) {
                Text("Vas a gastar hasta", style = MaterialTheme.typography.labelLarge)
                Text(pesosRedondo(total), style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.Black)
                Text("en mercado o tianguis · $n producto${if (n == 1) "" else "s"}", style = MaterialTheme.typography.bodyMedium)
            }
            Text(
                "En la central de abasto (mayoreo): ${pesosRedondo(p.totalMayoreo)}",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 4.dp),
            )
            // De dónde y de cuándo son los precios del cálculo.
            if (mercado.isNotBlank() && fechaDatos.isNotBlank()) {
                Text(
                    "Con precios de $mercado del ${mx.acomo.app.data.fechaCorta(fechaDatos)}",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            if (p.sinPrecio > 0) {
                Text(
                    "Atención: ${p.sinPrecio} sin precio en $mercado (no se suman).",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
            Spacer(Modifier.height(12.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onCompartir, colors = colores, border = borde, shapes = ButtonDefaults.shapes()) {
                    Icon(Icons.Filled.Share, contentDescription = null, Modifier.size(ButtonDefaults.IconSize))
                    Spacer(Modifier.width(8.dp))
                    Text("Compartir")
                }
                OutlinedButton(onClick = onGuardar, colors = colores, border = borde, shapes = ButtonDefaults.shapes()) { Text("Guardar lista") }
            }
        }
    }
}

/** Listas guardadas: cada una con "Usar" y "Borrar" de buen tamaño. */
@Composable
private fun FilasListas(listas: List<ListaGuardada>, onCargar: (ListaGuardada) -> Unit, onBorrar: (String) -> Unit) {
    Column {
        listas.forEach { l ->
            ListItem(
                headlineContent = { Text(l.nombre, maxLines = 2, overflow = TextOverflow.Ellipsis) },
                supportingContent = { Text("${l.articulos.size} producto${if (l.articulos.size == 1) "" else "s"}") },
                trailingContent = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = { onCargar(l) }) { Text("Usar", Modifier.clearAndSetSemantics { contentDescription = "Usar la lista ${l.nombre}" }) }
                        IconButton(onClick = { onBorrar(l.nombre) }) {
                            Icon(Icons.Outlined.Delete, contentDescription = "Borrar la lista ${l.nombre}")
                        }
                    }
                },
                colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surface),
            )
        }
    }
}

@Composable
private fun FilaMandado(l: LineaMandado, onCambiar: (ArticuloMandado) -> Unit, onAbrir: (String) -> Unit) {
    val id = l.articulo.productoId
    // Con letra grande la cantidad va abajo, a todo el ancho: a la derecha dejaba sin lugar al nombre.
    val grande = LocalDensity.current.fontScale >= 1.3f
    Column(Modifier.fillMaxWidth()) {
    // Arriba (no al centro): el selector es más alto por "Cambiar a kilos" y el nombre quedaba desalineado.
    Row(verticalAlignment = Alignment.Top) {
    // Solo el producto abre el detalle; la cantidad queda aparte (TalkBack la anuncia sola al cambiarla).
    Row(
        Modifier.weight(1f)
            .clickable(enabled = l.producto != null, onClickLabel = "Ver precio") { onAbrir(id) }
            .padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (l.producto != null) InsigniaProducto(l.producto, tamano = 40.dp) else Text("❔", Modifier.width(40.dp).clearAndSetSemantics {})
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(l.producto?.nombreVisible ?: l.articulo.nombre, fontWeight = FontWeight.Medium, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(
                l.subtotalEstimado?.let { "hasta ${pesosRedondo(it)}" } ?: "Sin precio aquí",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (l.subtotalEstimado == null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
            )
            // Si no es 1 kg (o 1 pieza), también el precio unitario: los letreros del tianguis están por kilo o pieza.
            val unidades = l.unidadesPrecio
            val porUnidad = l.justo?.takeIf {
                l.subtotalEstimado != null && unidades != null && (unidades != 1.0 || (!l.porPieza && l.articulo.piezas != null))
            }
            if (porUnidad != null && l.producto != null) {
                Text(
                    "${pesosRedondo(porUnidad)}${l.producto.sufijo}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.leerComo("${pesosRedondo(porUnidad)} ${l.producto.elUnidad}"),
                )
            }
        }
    }
    if (!grande) Box(Modifier.padding(end = 12.dp)) { SelectorCantidad(l.articulo, onCambiar) }
    }
    if (grande) Box(Modifier.padding(start = 68.dp, bottom = 8.dp)) { SelectorCantidad(l.articulo, onCambiar) }
    }
}

/**
 * − cantidad + (botones de 48 dp). Bajar de lo mínimo quita el producto. Si se suele comprar por pieza,
 * abajo se puede cambiar entre piezas y kilos.
 */
@Composable
fun SelectorCantidad(a: ArticuloMandado, onCambiar: (ArticuloMandado) -> Unit) {
    val peso = pesoPieza(a.nombre)
    val piezas = a.piezas
    val nombre = a.nombre.lowercase()
    val cantidadTexto = if (piezas != null) "$piezas pza${if (piezas == 1) "" else "s"}" else cantidad(a.kg)
    val cantidadHablada = if (piezas != null) "$piezas ${if (piezas == 1) "pieza" else "piezas"}" else hablado(cantidad(a.kg))
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            val minimo = if (piezas != null) piezas <= 1 else a.kg <= 0.25
            FilledTonalIconButton(onClick = {
                onCambiar(
                    if (piezas != null && peso != null) articuloPorPiezas(a.productoId, a.nombre, piezas - 1, peso)
                    else a.copy(kg = menosKg(a.kg).let { if (it < 0.25) 0.0 else it }),
                )
            }) {
                if (minimo) Icon(Icons.Outlined.Delete, contentDescription = "Quitar $nombre del mandado")
                else Icon(Icons.Filled.Remove, contentDescription = "Menos $nombre")
            }
            Text(
                cantidadTexto,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(min = 64.dp).padding(horizontal = 4.dp)
                    .clearAndSetSemantics { liveRegion = LiveRegionMode.Polite; text = androidx.compose.ui.text.AnnotatedString("$cantidadHablada de $nombre") },
            )
            FilledTonalIconButton(onClick = {
                onCambiar(
                    if (piezas != null && peso != null) articuloPorPiezas(a.productoId, a.nombre, piezas + 1, peso)
                    else a.copy(kg = masKg(a.kg)),
                )
            }) { Icon(Icons.Filled.Add, contentDescription = "Más $nombre") }
        }
        if (peso != null) {
            TextButton(
                onClick = {
                    onCambiar(
                        if (piezas != null) a.copy(piezas = null, kg = maxOf(0.25, (a.kg * 4).roundToInt() / 4.0))
                        else articuloPorPiezas(a.productoId, a.nombre, maxOf(1, (a.kg / peso).roundToInt()), peso),
                    )
                },
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                // Subrayado: se ve que se toca (parecía texto informativo).
                Text(
                    if (piezas != null) "Cambiar a kilos (unos ${cantidad(a.kg)})" else "Cambiar a piezas",
                    style = MaterialTheme.typography.labelMedium,
                    textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline,
                    modifier = Modifier.clearAndSetSemantics {
                        contentDescription = if (piezas != null) "Unos ${hablado(cantidad(a.kg))}. Cambiar a kilos" else "Cambiar a piezas"
                    },
                )
            }
        }
    }
}

/** Artículo nuevo para el mandado: por pieza si el producto se suele comprar así, si no 1 kg. */
fun articuloNuevo(producto: Producto): ArticuloMandado =
    // Si el SNIIM lo da por pieza, se agrega por pieza aunque no se sepa bien cuánto pesa.
    (pesoPieza(producto.nombre) ?: (pesoPiezaAprox(producto.nombre) ?: 0.25).takeIf { producto.porPieza })
        ?.let { articuloPorPiezas(producto.id, producto.nombreVisible, 1, it) }
        ?: ArticuloMandado(producto.id, producto.nombreVisible, if (seCompraPoco(producto)) 0.25 else 1.0)

/** Ajo, chiles y chiles secos se compran por gramos: empiezan en un cuarto de kilo. */
private fun seCompraPoco(p: Producto): Boolean {
    val n = mx.acomo.app.data.normalizar(p.nombre)
    return n.startsWith("ajo") || Filtro.CHILES.incluye(p)
}
