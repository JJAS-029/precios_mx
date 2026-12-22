package mx.acomo.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.focus.focusRequester
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mx.acomo.app.data.DIAS_DESACTUALIZADO
import mx.acomo.app.data.Mercado
import mx.acomo.app.data.Producto
import mx.acomo.app.data.diasDesde
import mx.acomo.app.data.emoji
import mx.acomo.app.data.fechaCorta
import mx.acomo.app.data.normalizar
import mx.acomo.app.data.porcentaje
import mx.acomo.app.ui.theme.ColorBaja
import mx.acomo.app.ui.theme.ColorSube
import mx.acomo.app.ui.theme.fondoOscuro
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Buscador de toda la app (Precios y Elegir mercado): cápsula rellena con borde visible (contraste ≥ 3:1) que se
 * vuelve del color principal y más grueso al enfocarse, y botón para borrar.
 */
@Composable
fun CampoBusqueda(
    valor: String,
    onCambio: (String) -> Unit,
    texto: String,
    descripcion: String,
    modifier: Modifier = Modifier,
    foco: androidx.compose.ui.focus.FocusRequester? = null,
) {
    val teclado = LocalSoftwareKeyboardController.current
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        placeholder = { Text(texto, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
        trailingIcon = {
            if (valor.isNotEmpty()) {
                IconButton(onClick = { onCambio("") }) { Icon(Icons.Filled.Close, contentDescription = "Borrar búsqueda") }
            }
        },
        singleLine = true,
        shape = CircleShape,
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
        ),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { teclado?.hide() }),
        modifier = modifier.fillMaxWidth()
            .then(if (foco != null) Modifier.focusRequester(foco) else Modifier)
            .semantics { contentDescription = descripcion },
    )
}

/**
 * Elegir una opción entre pocas (combustible, tema, unidad, periodo): chips con palomita que pasan a otra línea con
 * letra grande en vez de recortarse. TalkBack los lee como botones de opción dentro de un grupo.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SelectorUnico(opciones: List<String>, elegido: Int, onElegir: (Int) -> Unit, modifier: Modifier = Modifier) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = modifier.selectableGroup()) {
        opciones.forEachIndexed { i, o ->
            FilterChip(
                selected = i == elegido,
                onClick = { onElegir(i) },
                modifier = Modifier.semantics { contentDescription = hablado(o); role = Role.RadioButton },
                border = bordeChip(i == elegido),
                label = { Text(o) },
                leadingIcon = if (i == elegido) ({ Icon(Icons.Filled.Check, null, Modifier.size(FilterChipDefaults.IconSize)) }) else null,
            )
        }
    }
}

/** Borde de chip con contraste 3:1 (el de Material, outlineVariant, se perdía a pleno sol). */
@Composable
fun bordeChip(elegido: Boolean) = FilterChipDefaults.filterChipBorder(
    enabled = true, selected = elegido, borderColor = MaterialTheme.colorScheme.outline,
)

/** Borde de botón con contorno, con el mismo contraste. */
@Composable
fun bordeBoton() = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)

/**
 * Cómo se dice un precio o cantidad en voz: "/kg" es "el kilo", "/L" "el litro", "½ kg" "medio kilo", "250 g"
 * "250 gramos". Para TalkBack (si no, lee "barra ka ge").
 */
fun hablado(texto: String): String = texto
    .replace("/½ kg", " el medio kilo").replace("/¼ kg", " el cuarto de kilo")
    .replace("½ kg", "medio kilo").replace("¼ kg", "un cuarto de kilo")
    .replace("/kg", " el kilo").replace("/L", " el litro").replace("/pza", " la pieza")
    .replace(Regex("""(?<![\d.])1 kg\b"""), "1 kilo").replace(Regex("""(\d) kg\b"""), "$1 kilos").replace(Regex("""(\d) g\b"""), "$1 gramos")
    .replace("≈", "unos")

/**
 * Cómo lee TalkBack un texto (p. ej. "$106 el kilo" en vez de "$106/kg"). Usa la propiedad `text`, no
 * `contentDescription`: dentro de una fila fusionada, un contentDescription hace que TalkBack lea SOLO eso y se
 * salte el nombre del producto y lo demás; `text` se une en orden con los textos de alrededor.
 */
fun Modifier.leerComo(texto: String): Modifier = clearAndSetSemantics { text = androidx.compose.ui.text.AnnotatedString(texto) }

// ------------------------------------------------------------------ avisos (Snackbar)

/** Muestra un aviso abajo, con un botón opcional (por ejemplo "Deshacer"). Lo provee [MainActivity]. */
fun interface Avisos {
    /** [breve]: unos segundos aunque tenga "Deshacer" (con TalkBack, Android le da más tiempo por su cuenta). */
    fun mostrar(mensaje: String, accion: String?, onAccion: (() -> Unit)?, breve: Boolean)
}

fun Avisos.mostrar(mensaje: String, accion: String?, onAccion: (() -> Unit)?) = mostrar(mensaje, accion, onAccion, false)

val LocalAvisos = staticCompositionLocalOf { Avisos { _, _, _, _ -> } }

// ------------------------------------------------------------------ piezas comunes

/** Flecha para regresar, con nombre accesible. */
@Composable
fun BotonVolver(onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
    }
}

/** Título de sección de una pantalla (TalkBack lo anuncia como encabezado). */
@Composable
fun EncabezadoSeccion(texto: String, modifier: Modifier = Modifier) {
    Text(
        texto,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier.padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 8.dp).semantics { heading() },
    )
}

/** Título dentro de una tarjeta (también encabezado para TalkBack). */
@Composable
fun TituloTarjeta(texto: String, modifier: Modifier = Modifier, color: Color = Color.Unspecified) {
    Text(
        texto,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = color,
        modifier = modifier.semantics { heading() },
    )
}

/** Estado vacío uniforme: icono, título, explicación y, si aplica, una acción. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun EstadoVacio(
    icono: ImageVector,
    titulo: String,
    texto: String,
    modifier: Modifier = Modifier,
    accion: String? = null,
    onAccion: (() -> Unit)? = null,
) {
    // Con letra grande el texto crece: se puede desplazar para llegar al botón (sin cortarlo). Dentro de una
    // lista (alto sin límite) no se agrega otro desplazamiento.
    androidx.compose.foundation.layout.BoxWithConstraints(modifier.fillMaxSize()) {
    val alto = maxHeight
    val desplazable = constraints.hasBoundedHeight
    Column(
        Modifier.fillMaxWidth()
            .then(if (desplazable) Modifier.verticalScroll(rememberScrollState()).heightIn(min = alto) else Modifier)
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            Modifier.size(72.dp).clip(MaterialShapes.Cookie9Sided.toShape())
                .background(MaterialTheme.colorScheme.secondaryContainer),
            contentAlignment = Alignment.Center,
        ) { Icon(icono, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.size(36.dp)) }
        Text(
            titulo,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 16.dp).semantics { heading() },
        )
        Text(
            texto,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp),
        )
        if (accion != null && onAccion != null) {
            Button(onClick = onAccion, shapes = ButtonDefaults.shapes(), modifier = Modifier.padding(top = 20.dp)) { Text(accion) }
        }
    }
    }
}

/** Fila con título, descripción e interruptor; toda la fila se toca y TalkBack la lee completa. */
@Composable
fun FilaInterruptor(titulo: String, descripcion: String?, activo: Boolean, onCambiar: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth().heightIn(min = 48.dp)
            .toggleable(value = activo, role = Role.Switch, onValueChange = onCambiar),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(titulo, style = MaterialTheme.typography.bodyLarge)
            if (descripcion != null) {
                Text(descripcion, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Spacer(Modifier.width(12.dp))
        Switch(checked = activo, onCheckedChange = null, modifier = Modifier.clearAndSetSemantics {})
    }
}

/** Tarjeta con el mercado elegido; al tocarla se abre el selector. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun BotonMercado(mercado: Mercado?, onClick: () -> Unit, modifier: Modifier = Modifier, margen: Dp = 16.dp) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        shape = MaterialTheme.shapes.large,
        // Una sola lectura para TalkBack ("Tu central: Toluca…, botón, toca dos veces para cambiar de central").
        modifier = modifier.fillMaxWidth().padding(horizontal = margen).clearAndSetSemantics {
            contentDescription = if (mercado != null) "Tu central: ${mercado.ciudad}, ${mercado.nombre}, ${mercado.estado}" else "Elegir mercado"
            role = Role.Button
            onClick(label = "cambiar de central") { onClick(); true }
        },
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(44.dp).clip(MaterialShapes.Cookie9Sided.toShape())
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center,
            ) { Icon(Icons.Filled.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary) }
            Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
                Text(
                    mercado?.ciudad ?: "Elige tu mercado",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
                if (mercado != null) {
                    Text(
                        "${mercado.nombre} · ${mercado.estado}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                }
            }
            Text("Cambiar", color = MaterialTheme.colorScheme.onSecondaryContainer, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        }
    }
}

/**
 * "Precios oficiales (SNIIM) del jue 13 nov · revisado el lun 16 nov".
 * Si el mercado lleva más de [DIAS_DESACTUALIZADO] días sin datos, lo dice en color de error.
 */
@Composable
fun LineaActualizacion(ultimaFecha: String, revisado: String?, modifier: Modifier = Modifier) {
    val dias = diasDesde(ultimaFecha)
    val viejo = dias != null && dias > DIAS_DESACTUALIZADO
    val texto = buildString {
        if (ultimaFecha.isNotBlank()) {
            append(
                if (viejo) "Atención: este mercado no publica precios desde el ${fechaCorta(ultimaFecha)}"
                else "Precios oficiales de mayoreo (SNIIM) del ${fechaCorta(ultimaFecha)}",
            )
        }
        // Solo si la revisión fue otro día: "del mié 16 dic · revisado el mié 16 dic" repetía la fecha.
        if (!revisado.isNullOrBlank() && !viejo && fechaCorta(revisado) != fechaCorta(ultimaFecha)) {
            append(" · revisado el ${fechaCorta(revisado)}")
        }
    }
    if (texto.isBlank()) return
    Text(
        texto,
        style = MaterialTheme.typography.labelMedium,
        color = if (viejo) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier,
    )
}

/**
 * Fondo de las insignias: claro en modo claro; en modo oscuro un tono claro atenuado, para que los emoji oscuros
 * (pepino, uva) conserven su silueta sobre las tarjetas de color.
 */
@Composable
fun fondoInsignia(): Color =
    if (fondoOscuro()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.surfaceContainerLowest

/** Emoji del producto dentro de una forma expresiva. Es decorativo: TalkBack no lo lee. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun InsigniaProducto(
    producto: Producto,
    tamano: Dp = 44.dp,
    // En modo oscuro, siempre el fondo claro opaco: un emoji verde oscuro se perdía sobre el gris oscuro.
    fondo: Color = if (fondoOscuro()) fondoInsignia() else MaterialTheme.colorScheme.surfaceContainerHighest,
) {
    val forma = when (abs(producto.id.hashCode()) % 4) {
        0 -> MaterialShapes.Cookie6Sided
        1 -> MaterialShapes.Clover4Leaf
        2 -> MaterialShapes.Sunny
        else -> MaterialShapes.Cookie4Sided
    }
    Box(
        Modifier.size(tamano).clip(forma.toShape()).background(fondo).clearAndSetSemantics {},
        contentAlignment = Alignment.Center,
    ) {
        // Tamaño fijo en dp: el emoji es decorativo y no debe desbordar la forma con letra grande.
        val densidad = androidx.compose.ui.platform.LocalDensity.current
        Text(producto.emoji, fontSize = with(densidad) { (tamano * 0.48f).toSp() })
    }
}

/** "68% arriba de lo normal", "19% abajo de lo normal", "como lo normal". */
fun contraLoNormal(valor: Double): String {
    val r = valor.roundToInt()
    return when {
        r == 0 -> "como lo normal"
        r > 0 -> "$r% arriba de lo normal"
        else -> "${-r}% abajo de lo normal"
    }
}

/** "bajó 28 por ciento", "subió 5 por ciento", "sin cambio": para TalkBack. */
fun cambioHablado(valor: Double, contra: String): String {
    val r = valor.roundToInt()
    return when {
        r == 0 -> "sin cambio $contra"
        r > 0 -> "subió $r por ciento $contra"
        else -> "bajó ${-r} por ciento $contra"
    }
}

/**
 * Flecha y porcentaje de cambio; rojo si sube, verde si baja (además de ▲/▼ y el signo, para no depender del color).
 * [contra] dice contra qué se compara ("vs. semana pasada") y se lee en TalkBack.
 */
@Composable
fun Cambio(valor: Double?, modifier: Modifier = Modifier, contra: String = "contra la semana pasada", mostrarContra: Boolean = false) {
    if (valor == null) return
    val (flecha, color) = when {
        abs(valor) < 0.5 -> "=" to MaterialTheme.colorScheme.onSurfaceVariant
        valor > 0 -> "▲" to ColorSube
        else -> "▼" to ColorBaja
    }
    val sufijo = if (mostrarContra) " $contra" else ""
    Text(
        // Espacio irrompible: la flecha nunca queda sola en una línea.
        text = (if (flecha == "=") "= sin cambio" else "$flecha ${porcentaje(valor)}") + sufijo,
        color = color,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        modifier = modifier.leerComo(cambioHablado(valor, contra)),
    )
}

/** Categoría que se muestra en la fila: la misma que usa el filtro (un chile fresco dice "Chiles", no "Verduras"). */
fun categoriaVisible(p: Producto): String =
    if (Filtro.CHILES.incluye(p) && normalizar(p.categoria) != "chiles secos") "Chiles" else categoriaVisible(p.categoria)

/** Nombre de categoría como se dice: el SNIIM usa "Hortalizas" y "Chiles Secos". */
fun categoriaVisible(categoria: String): String = when (normalizar(categoria)) {
    "hortalizas" -> "Verduras"
    "chiles secos" -> "Chiles secos"
    "frutas de temporada" -> "Frutas de temporada"
    else -> categoria
}

/** Filtros por categoría de la lista. */
enum class Filtro(val nombre: String) {
    TODOS("Todos"), FRUTAS("Frutas"), VERDURAS("Verduras"), CHILES("Chiles"), HUEVO("Huevo"), POLLO("Pollo");

    fun incluye(p: Producto): Boolean {
        val c = normalizar(p.categoria)
        val chile = normalizar(p.nombre).startsWith("chile") || c == "chiles secos"
        return when (this) {
            TODOS -> true
            FRUTAS -> c.startsWith("frutas")
            VERDURAS -> c == "hortalizas" && !chile
            CHILES -> chile
            HUEVO -> c == "huevo"
            POLLO -> c == "pollo"
        }
    }
}

/**
 * Carrito de las tarjetas del carrusel (Barato, De temporada): agrega sin abrir el producto; con palomita si ya
 * está en el mandado. Va en la esquina, lejos del nombre, para no tocarlo al deslizar el carrusel.
 */
@Composable
fun BotonCarritoTarjeta(nombre: String, enMandado: Boolean, onAgregar: () -> Unit, modifier: Modifier = Modifier) {
    FilledTonalIconButton(
        onClick = onAgregar,
        colors = IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
            contentColor = MaterialTheme.colorScheme.primary,
        ),
        modifier = modifier,
    ) {
        if (enMandado) {
            Icon(Icons.Filled.CheckCircle, contentDescription = "Quitar $nombre del mandado")
        } else {
            Icon(Icons.Filled.AddShoppingCart, contentDescription = "Agregar $nombre al mandado")
        }
    }
}
