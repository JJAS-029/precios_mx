package mx.acomo.app.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.filled.Check
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.ui.semantics.role
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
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
import mx.acomo.app.ui.theme.ColorBaja
import androidx.compose.ui.platform.LocalDensity
import mx.acomo.app.data.DIAS_DESACTUALIZADO
import mx.acomo.app.data.diasDesde
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import mx.acomo.app.AvisosPrecios
import mx.acomo.app.data.Alternativa
import mx.acomo.app.data.ArticuloMandado
import mx.acomo.app.data.Indice
import mx.acomo.app.data.Mercado
import mx.acomo.app.data.Producto
import mx.acomo.app.data.Semaforo
import mx.acomo.app.data.cercanos
import mx.acomo.app.data.etiquetaSemana
import mx.acomo.app.data.evaluarPrecio
import mx.acomo.app.data.factorMenudeo
import mx.acomo.app.data.fechaCorta
import mx.acomo.app.data.nombreVisible
import mx.acomo.app.data.pesoPieza
import mx.acomo.app.data.pesoPiezaAprox
import mx.acomo.app.data.porPieza
import mx.acomo.app.data.sufijo
import mx.acomo.app.data.elUnidad
import mx.acomo.app.data.porUnidad
import mx.acomo.app.data.preciosComparables
import mx.acomo.app.data.pesos
import mx.acomo.app.data.pesosRedondo
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import mx.acomo.app.data.porcentaje
import mx.acomo.app.data.regionReferencia
import mx.acomo.app.data.resumen
import mx.acomo.app.ui.theme.ColoresSemaforo
import kotlin.math.roundToInt

private const val MERCADOS_COMPARACION = 4

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PantallaDetalle(
    indice: Indice,
    producto: Producto,
    mercado: Mercado,
    ultimoLugar: String,
    /** Fecha (AAAA-MM-DD) del dato más reciente del mercado. */
    fechaDatos: String,
    onGuardarPrecio: (precio: Double, mayoreo: Double, lugar: String) -> Long,
    onDeshacerGuardado: (id: Long) -> Unit,
    onCambiarLugar: (id: Long, lugar: String) -> Boolean,
    onVerMisPrecios: () -> Unit,
    /** ¿Hay precios guardados? Muestra "Ver mis precios" sin tener que guardar uno nuevo. */
    hayMisPrecios: Boolean,
    /** "La última vez anotaste $130 el kilo, el lun 21 dic, en Tianguis": se ve al decidir si cobran de más. */
    ultimoAnotado: String? = null,
    /** Sustitutos en el mismo mercado (ver [mx.acomo.app.data.alternativas]). */
    alternativas: List<Alternativa>,
    onAbrirProducto: (String) -> Unit,
    /** Este producto en el mandado (null si no está). */
    enMandado: ArticuloMandado?,
    /** null o kg <= 0 lo quita. */
    onPonerEnMandado: (ArticuloMandado?) -> Unit,
    onAbrirMandado: () -> Unit,
    /** ¿Tiene aviso de bajada? */
    seguido: Boolean,
    onSeguir: (Boolean) -> Unit,
    /** "Avisarme cuando bajen" de Ajustes: si está apagado, ningún producto avisa. */
    avisosActivos: Boolean = true,
    onActivarAvisos: () -> Unit = {},
    favorito: Boolean,
    onFavorito: () -> Unit,
    /** Índice de temporada (12 meses) o null si no hay suficiente historia. */
    temporada: List<Double?>?,
    aniosTemporada: String,
    onVolver: () -> Unit,
) {
    val avisos = LocalAvisos.current
    var masDatos by rememberSaveable(producto.id) { mutableStateOf(false) }
    val desplazamiento = rememberScrollState()
    val alcance = rememberCoroutineScope()
    val inicioMasDatos = remember { BringIntoViewRequester() }
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(producto.nombreVisible, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.semantics { heading() })
                        // Con letra grande no caben dos líneas en la barra (se recortaban): solo el producto.
                        if (LocalDensity.current.fontScale < 1.3f) Text(
                            "${mercado.nombre}, ${mercado.ciudad}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                },
                navigationIcon = { BotonVolver(onVolver) },
                actions = {
                    IconToggleButton(
                        checked = favorito,
                        onCheckedChange = {
                            onFavorito()
                            if (it) avisos.mostrar("${producto.nombreVisible} está en tus favoritos, arriba en Precios.", null, null)
                            else avisos.mostrar("Quitaste ${producto.nombreVisible} de tus favoritos.", "Deshacer") { onFavorito() }
                        },
                        modifier = Modifier.semantics { stateDescription = if (favorito) "Es favorito" else "No es favorito" },
                    ) {
                        Icon(
                            if (favorito) Icons.Filled.Star else Icons.Outlined.StarBorder,
                            contentDescription = "Favorito",
                            tint = if (favorito) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
            )
        },
    ) { padding ->
        Column(
            // imePadding: con el teclado abierto se puede desplazar hasta el resultado del semáforo.
            Modifier.padding(padding).fillMaxSize().imePadding().verticalScroll(desplazamiento),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            val r = producto.resumen()
            if (r == null) {
                Text("No hay datos de este producto en ${mercado.ciudad}.", modifier = Modifier.padding(16.dp))
                return@Column
            }

            // ----- lo que se necesita en el puesto: precio, referencia y semáforo
            TarjetaPrecio(producto, r.actual.frec, r.actual.min, r.actual.max, r.cambioSemanal, r.promedio8, r.vsPromedio,
                r.actual.semana, fechaDatos)
            if (producto.dudoso) TarjetaDudoso(producto, mercado)
            else TarjetaSemaforo(producto, r.actual.frec, ultimoLugar, onDeshacerGuardado, onCambiarLugar, onVerMisPrecios, hayMisPrecios, ultimoAnotado) { precio, lugar ->
                onGuardarPrecio(precio, r.actual.frec, lugar)
            }
            // Si está caro y hay algo mejor, eso va antes que el mandado: es lo que cambia la compra.
            val caro = convieneCambiar(r, alternativas)
            if (caro) TarjetaAlternativas(producto, r, alternativas, onAbrirProducto)
            TarjetaCompra(producto, enMandado, onPonerEnMandado, onAbrirMandado, seguido, onSeguir, avisosActivos, onActivarAvisos)
            if (!caro) TarjetaAlternativas(producto, r, alternativas, onAbrirProducto)

            // ----- análisis, plegado para no estorbar
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            ) {
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 56.dp)
                        .clickable(role = Role.Button, onClickLabel = if (masDatos) "Ocultar" else "Mostrar") {
                            masDatos = !masDatos
                            // Al abrir, se desplaza al inicio del análisis (si no, apenas se notaba que se abrió).
                            if (masDatos) alcance.launch { delay(320); inicioMasDatos.bringIntoView() }
                        }
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                        .semantics(mergeDescendants = true) { stateDescription = if (masDatos) "Abierto" else "Cerrado" },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Más datos", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.semantics { heading() })
                        Text(
                            listOfNotNull(
                                "entre cuánto se vendió y lo normal",
                                "cómo ha cambiado",
                                if (temporada != null) "temporada" else null,
                                if (producto.regionReferencia == null) "precios en el país" else null,
                            ).joinToString(", ").replaceFirstChar { it.uppercase() },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Icon(if (masDatos) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, contentDescription = null)
                }
            }
            AnimatedVisibility(masDatos) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.bringIntoViewRequester(inicioMasDatos)) {
                    // Detalle del mayoreo que antes saturaba la tarjeta principal.
                    Tarjeta {
                        TituloTarjeta("Mayoreo esta semana")
                        if (r.actual.min != null && r.actual.max != null && r.actual.min != r.actual.max) {
                            Text("Se vendió entre ${pesos(r.actual.min)} y ${pesos(r.actual.max)} ${producto.elUnidad}.", modifier = Modifier.padding(top = 4.dp))
                        }
                        Text("Lo normal (promedio de 8 semanas) es ${pesos(r.promedio8)} ${producto.elUnidad}; hoy está ${contraLoNormal(r.vsPromedio)}.")
                    }
                    TarjetaGrafica(producto, producto.regionReferencia ?: mercado.ciudad)
                    temporada?.let { TarjetaTemporada(it, aniosTemporada) }
                    // El pollo es un precio regional de referencia: un mapa o una comparación entre centrales
                    // repetiría el mismo precio en varias y se vería engañoso.
                    if (producto.regionReferencia != null) {
                        Text(
                            "Esta central de abasto no reporta ${producto.nombreVisible.lowercase()}. El SNIIM solo publica precios de pollo " +
                                "de algunos centros de distribución; aquí se muestra el de ${producto.regionReferencia}, el más cercano.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 16.dp),
                        )
                    } else {
                        TarjetaMapa(indice, producto.id, mercado, producto.unidad)
                        TarjetaCercanos(indice, producto, mercado)
                    }
                }
            }

            FuenteSniim(
                "Precio de mayoreo en " +
                    (if (producto.regionReferencia != null) "centros de distribución, " else "central de abasto, ") +
                    (if (producto.porPieza) "por pieza (así lo reporta esta central). " else "calculado por kilogramo. ") + "En mercados y tianguis es normal pagar más por el transporte y la venta al menudeo.",
                Modifier.padding(16.dp),
            )
        }
    }
}

/** Precio de mayoreo de la semana y, siempre visible, el precio justo esperado en mercado o tianguis. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TarjetaPrecio(
    producto: Producto,
    mayoreo: Double,
    min: Double?,
    max: Double?,
    cambioSemanal: Double?,
    promedio8: Double,
    vsPromedio: Double,
    semana: String,
    fechaDatos: String,
) {
    var explicar by remember { mutableStateOf(false) }
    val referencia = mayoreo * factorMenudeo(producto.categoria)
    Tarjeta(destacada = true) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            InsigniaProducto(producto, tamano = 56.dp, fondo = fondoInsignia())
            Spacer(Modifier.width(12.dp))
            Column {
                Text(categoriaVisible(producto), style = MaterialTheme.typography.labelLarge)
                producto.regionReferencia?.let {
                    Text("Referencia: centros de distribución de $it", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
        // Datos viejos: se avisa aquí también (se puede llegar desde la búsqueda, una notificación o el mandado).
        val dias = diasDesde(fechaDatos)
        if (dias != null && dias > DIAS_DESACTUALIZADO) {
            Surface(
                color = MaterialTheme.colorScheme.errorContainer,
                contentColor = MaterialTheme.colorScheme.onErrorContainer,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
            ) {
                Text(
                    "Atención: esta central no publica precios desde el ${fechaCorta(fechaDatos)}. Pueden haber cambiado.",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(12.dp),
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        // Precio justo en el puesto: lo que la persona necesita en el mercado. Con un dato dudoso no se da
        // una cifra de "precio justo" (se vería como recomendación); solo el mayoreo y el aviso de abajo.
        if (!producto.dudoso) {
            Column(Modifier.semantics(mergeDescendants = true) {}) {
                Text("En mercado o tianguis, un precio justo es", style = MaterialTheme.typography.labelLarge)
                val justo = "hasta ${pesosRedondo(referencia)}${producto.sufijo}"
                Text(
                    justo, style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Black,
                    modifier = Modifier.leerComo(hablado(justo)),
                )
            }
            TextButton(
                onClick = { explicar = true },
                contentPadding = PaddingValues(horizontal = 0.dp, vertical = 8.dp),
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onPrimaryContainer),
            ) {
                Icon(Icons.Outlined.Info, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("¿Cómo se calcula?")
            }
            HorizontalDivider(Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.25f))
        }
        Text("Mayoreo en la central, semana del ${etiquetaSemana(semana)}", style = MaterialTheme.typography.labelLarge)
        // FlowRow: con letra grande o precios de 3 cifras, la píldora baja a otra línea en vez de encimarse.
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.Bottom, modifier = Modifier.leerComo("${pesos(mayoreo)} ${producto.elUnidad}")) {
                Text(pesos(mayoreo), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text(" ${producto.sufijo}", modifier = Modifier.padding(bottom = 4.dp))
            }
            // Píldora con fondo propio: el verde/rojo conserva su contraste en cualquier tema.
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surface) {
                Cambio(cambioSemanal, Modifier.padding(horizontal = 10.dp, vertical = 4.dp), contra = "contra la semana pasada", mostrarContra = true)
            }
        }
    }
    if (explicar) {
        val margen = ((factorMenudeo(producto.categoria) - 1) * 100).roundToInt()
        AlertDialog(
            onDismissRequest = { explicar = false },
            title = { Text("¿Cómo se calcula?") },
            text = {
                Text(
                    "El precio de mayoreo es lo que se paga ${producto.porUnidad} en la central de abasto, según los datos oficiales " +
                        "del gobierno (SNIIM). En el mercado o tianguis es normal pagar más por el transporte, la merma y la " +
                        "venta al menudeo. Tomamos como justo hasta un $margen% más que el mayoreo: de ${pesos(mayoreo)} " +
                        "a ${pesos(referencia)} ${producto.elUnidad}. Es un estimado; puede variar según el puesto y la calidad." +
                        (if (producto.porPieza) " Esta central reporta este producto por pieza (por ciento, docena o caja), no por kilo." else ""),
                )
            },
            confirmButton = { TextButton(onClick = { explicar = false }) { Text("Entendido") } },
        )
    }
}

/**
 * El SNIIM reporta este precio así semana tras semana, pero está muy lejos del de las demás centrales: casi seguro
 * es un error de captura. No se dice "precio justo" ni se compara lo que cobran con él.
 */
@Composable
private fun TarjetaDudoso(producto: Producto, mercado: Mercado) {
    Surface(
        color = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer,
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
    ) {
        Column(Modifier.padding(20.dp).semantics(mergeDescendants = true) {}) {
            Text("Dato dudoso", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
                "El precio de ${producto.nombreVisible.lowercase()} que publica el SNIIM para ${mercado.ciudad} es muy distinto al " +
                    "de las demás centrales del país; probablemente es un error de captura. No lo uses como referencia: " +
                    "compara en \"Más datos\" con las centrales cercanas.",
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}

/** Solo números con un punto decimal y hasta 2 decimales; acepta coma. */
private fun limpiarPrecio(nuevo: String): String {
    val t = nuevo.replace(',', '.').filter { it.isDigit() || it == '.' }
    val partes = t.split('.')
    val entero = partes[0].take(4) // hasta $9999.99: evita guardar "1850" por "18.50"
    return if (partes.size > 1) entero + "." + partes.drop(1).joinToString("").take(2) else entero
}

@Composable
private fun TarjetaSemaforo(
    producto: Producto,
    mayoreo: Double,
    ultimoLugar: String,
    onDeshacer: (id: Long) -> Unit,
    onCambiarLugar: (id: Long, lugar: String) -> Boolean,
    onVerMisPrecios: () -> Unit,
    hayMisPrecios: Boolean,
    /** "La última vez anotaste $130 el kilo, el lun 21 dic, en Tianguis": se ve al decidir si cobran de más. */
    ultimoAnotado: String? = null,
    onGuardar: (precioKg: Double, lugar: String) -> Long,
) {
    val avisos = LocalAvisos.current
    val teclado = LocalSoftwareKeyboardController.current
    // Si el SNIIM da el precio por pieza, la pieza es la unidad base y el kilo se calcula con el peso aproximado.
    val peso = if (producto.porPieza) pesoPiezaAprox(producto.nombre) else pesoPieza(producto.nombre)
    val baseUnidad = if (producto.porPieza) UnidadCobro.PIEZA else UnidadCobro.KILO
    /** Cuántas unidades del precio del SNIIM (kilos o piezas) hay en lo que cobran; null si no se puede convertir. */
    fun base(u: UnidadCobro): Double? = when {
        !producto.porPieza -> if (u == UnidadCobro.PIEZA) peso else u.kg
        u == UnidadCobro.PIEZA -> 1.0
        else -> peso?.let { u.kg / it }
    }
    // Unidad en que cobran: en el tianguis es común "a tanto el medio" o "el cuarto".
    var unidad by rememberSaveable(producto.id, producto.unidad) { mutableStateOf(baseUnidad) }
    // Pasa por el peso aproximado de una pieza: se dice cuánto se supuso.
    val conPeso = unidad != baseUnidad && (producto.porPieza || unidad == UnidadCobro.PIEZA)
    var texto by rememberSaveable(producto.id) { mutableStateOf("") }
    var lugar by rememberSaveable(producto.id) { mutableStateOf(ultimoLugar) }
    var guardado by rememberSaveable(producto.id) { mutableStateOf<String?>(null) }
    var guardadoId by rememberSaveable(producto.id) { mutableStateOf<Long?>(null) }
    val campoPrecio = remember { FocusRequester() }
    val escrito = texto.toDoubleOrNull()?.takeIf { it > 0 }
    // El semáforo compara en la unidad del SNIIM (kilo o pieza); lo demás se convierte (pieza ↔ kilo con el peso promedio).
    val precioKg = escrito?.let { e -> base(unidad)?.let { e / it } }
    val ev = precioKg?.let { evaluarPrecio(it, mayoreo, producto.categoria) }
    // Más de 3 veces lo justo: casi siempre faltó el punto (355 por 35.50).
    val muyAlto = ev != null && ev.diferencia > 200
    val muyBajo = precioKg != null && precioKg < mayoreo * 0.3
    // Un número que parece mal escrito (faltó o sobró un dígito) no muestra verde/rojo hasta que se confirme:
    // a pleno sol, el color grande dominaba sobre el aviso pequeño.
    var confirmado by rememberSaveable(producto.id) { mutableStateOf("") }
    val sospechoso = (muyAlto || muyBajo) && confirmado != "$texto|$unidad"
    val resultado = remember { BringIntoViewRequester() }
    LaunchedEffect(texto, unidad) {
        if (precioKg != null) { delay(150); resultado.bringIntoView() }
    }

    Tarjeta {
        TituloTarjeta("¿Cuánto te cobran?")
        val unidades = UnidadCobro.entries.filter { base(it) != null }.let { u ->
            // Por pieza primero si el SNIIM lo da por pieza.
            if (producto.porPieza) u.sortedBy { it != UnidadCobro.PIEZA } else u
        }
        SelectorUnico(unidades.map { it.nombre }, unidades.indexOf(unidad), { unidad = unidades[it] }, Modifier.fillMaxWidth().padding(top = 8.dp))
        // Lo justo en la unidad elegida, antes de escribir nada: "Por ½ kg, lo justo es hasta $53".
        val justoKg = mayoreo * factorMenudeo(producto.categoria)
        if (escrito == null && unidad != baseUnidad) {
            val kgUnidad = base(unidad)
            if (kgUnidad != null) {
                Text(
                    "${unidad.nombre}, lo justo es hasta ${pesosRedondo(justoKg * kgUnidad)}.",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(top = 8.dp).clearAndSetSemantics {
                        liveRegion = LiveRegionMode.Polite
                        text = AnnotatedString(hablado("${unidad.nombre}, lo justo es hasta ${pesosRedondo(justoKg * kgUnidad)}."))
                    },
                )
            }
        }
        OutlinedTextField(
            value = texto,
            onValueChange = { texto = limpiarPrecio(it) },
            label = { Text("Precio " + unidad.etiqueta) },
            prefix = { Text("$") },
            suffix = { Text(unidad.sufijo, Modifier.clearAndSetSemantics { contentDescription = hablado(unidad.sufijo) }) },
            trailingIcon = {
                if (texto.isNotEmpty()) IconButton(onClick = { texto = "" }) { Icon(Icons.Filled.Close, contentDescription = "Borrar precio") }
            },
            supportingText = when {
                conPeso && precioKg != null -> ({ Text("Equivale a ${pesos(precioKg)} ${producto.elUnidad} (pieza de unos ${((peso ?: 0.0) * 1000).roundToInt()} gramos)") })
                unidad != baseUnidad && precioKg != null -> ({ Text("Equivale a ${pesos(precioKg)} ${producto.elUnidad}") })
                else -> null
            },
            isError = sospechoso,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { teclado?.hide() }),
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp).focusRequester(campoPrecio).semantics {
                if (sospechoso) error(if (muyAlto) "El precio parece muy alto" else "El precio parece muy bajo")
            },
        )
        if (sospechoso && precioKg != null) {
            val justo = pesosRedondo(mayoreo * factorMenudeo(producto.categoria))
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                ),
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp).bringIntoViewRequester(resultado)
                    .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
            ) {
                Column(Modifier.padding(12.dp)) {
                    Text("Revisa el número", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    // Dice lo que se escribió y en qué unidad: el error común es dejar otra unidad elegida.
                    val escritoTexto = "Escribiste $$texto ${unidad.etiqueta}" +
                        (if (unidad != baseUnidad) " (son ${pesos(precioKg)} ${producto.elUnidad})" else "") + ". "
                    Text(
                        escritoTexto + if (muyAlto) {
                            "Lo justo es hasta $justo ${producto.elUnidad}: revisa si faltó un punto" +
                                (if (unidad != baseUnidad) " o si querías elegir otra unidad." else ".")
                        } else {
                            "Parece muy bajo (el mayoreo es ${pesos(mayoreo)} ${producto.elUnidad}): revisa si faltó un número."
                        },
                    )
                    // Lo más probable es un error de dedo: la acción principal es corregir; confirmar queda en segundo plano.
                    FlowRow(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Button(
                            shapes = ButtonDefaults.shapes(),
                            onClick = { texto = ""; campoPrecio.requestFocus(); teclado?.show() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.onErrorContainer,
                                contentColor = MaterialTheme.colorScheme.errorContainer,
                            ),
                        ) { Text("Corregir precio") }
                        TextButton(
                            shapes = ButtonDefaults.shapes(),
                            onClick = { confirmado = "$texto|$unidad" },
                            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onErrorContainer),
                        ) { Text("Sí, es correcto", textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline) }
                    }
                }
            }
        } else if (ev != null && precioKg != null) {
            // Cuántos pesos de más, en la unidad en que cobran (sin restar de cabeza en el puesto).
            val kgCobro = base(unidad)
            val deMas = if (kgCobro != null) "Te cobran ${pesosRedondo((precioKg - ev.referencia) * kgCobro)} de más ${unidad.etiqueta}"
                else "Te cobran ${pesosRedondo(precioKg - ev.referencia)} de más ${producto.porUnidad}"
            val arriba = porcentaje(ev.diferencia).removePrefix("+")
            val (color, titulo, detalle) = when (ev.semaforo) {
                Semaforo.VERDE -> if (precioKg < mayoreo) {
                    Triple(ColoresSemaforo.verde, "Muy barato", "Está debajo del precio de mayoreo: revisa la calidad y el peso.")
                } else {
                    Triple(ColoresSemaforo.verde, "Buen precio", "Está dentro de lo razonable.")
                }
                Semaforo.AMARILLO -> Triple(ColoresSemaforo.amarillo, "Un poco caro", "$deMas ($arriba arriba de lo justo).")
                Semaforo.ROJO -> Triple(ColoresSemaforo.rojo, "Caro", "$deMas ($arriba arriba de lo justo). Compara en otro puesto.")
            }
            // El veredicto y lo justo en la unidad elegida suben juntos sobre el teclado.
            Column(Modifier.bringIntoViewRequester(resultado)) {
            Card(
                colors = CardDefaults.cardColors(containerColor = color),
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp)
                    // TalkBack anuncia el resultado en cuanto aparece o cambia.
                    .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
            ) {
                val textoSemaforo = if (ev.semaforo == Semaforo.AMARILLO) Color(0xFF2B1D00) else Color.White
                Column(Modifier.padding(12.dp)) {
                    Text(titulo, color = textoSemaforo, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(detalle, color = textoSemaforo)
                }
            }
            // En la misma unidad en que cobran: "por ½ kg, lo justo es hasta $53" (sin hacer la división en el puesto).
            val justoUnidad = if (unidad == baseUnidad) {
                "Lo justo es hasta ${pesosRedondo(ev.referencia)} ${producto.elUnidad}: el mayoreo (${pesos(mayoreo)}) más lo que suele cobrar quien vende al menudeo."
            } else {
                base(unidad)?.let { "${unidad.nombre}, lo justo es hasta ${pesosRedondo(ev.referencia * it)} (hasta ${pesosRedondo(ev.referencia)} ${producto.elUnidad})." }
                    ?: "Lo justo es hasta ${pesosRedondo(ev.referencia)} ${producto.elUnidad}."
            }
            Text(
                justoUnidad,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp).leerComo(hablado(justoUnidad)),
            )
            }

            // ----- guardar en "Mis precios"
            OutlinedTextField(
                value = lugar,
                onValueChange = { lugar = it.take(60) },
                label = { Text("¿Dónde? (opcional)") },
                placeholder = { Text("Tianguis, mercado, recaudería…") },
                trailingIcon = {
                    if (lugar.isNotEmpty()) IconButton(onClick = { lugar = "" }) { Icon(Icons.Filled.Close, contentDescription = "Borrar lugar") }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
            )
            val claveActual = "$texto|$lugar|$unidad"
            if (guardado == claveActual) {
                // FlowRow: con letra grande el botón baja de línea en vez de aplastar el texto.
                FlowRow(
                    itemVerticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
                    ) {
                        Icon(Icons.Filled.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Guardado en Mis precios", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    TextButton(onClick = onVerMisPrecios) { Text("Ver mis precios") }
                }
            } else {
                // Mismo precio ya guardado y solo cambió "¿Dónde?": se corrige ese registro, no se duplica.
                val soloLugar = guardado?.let { g -> g.substringBefore('|') == texto && g.substringAfterLast('|') == unidad.toString() } == true
                OutlinedButton(
                    shapes = ButtonDefaults.shapes(),
                    // Con un número que parece mal escrito no se guarda: ensuciaría el historial y el promedio.
                    enabled = !sospechoso,
                    border = if (!sospechoso) bordeBoton() else ButtonDefaults.outlinedButtonBorder(enabled = false),
                    onClick = {
                        val id = guardadoId
                        val claveAnterior = guardado
                        if (soloLugar && id != null && onCambiarLugar(id, lugar)) {
                            // Deshacer regresa el lugar anterior; el precio sigue guardado.
                            val anterior = claveAnterior.orEmpty().substringAfter('|').substringBeforeLast('|')
                            guardado = claveActual
                            avisos.mostrar("Lugar actualizado.", "Deshacer") { onCambiarLugar(id, anterior); lugar = anterior; guardado = claveAnterior }
                        } else {
                            val nuevo = onGuardar(precioKg, lugar)
                            guardadoId = nuevo
                            guardado = claveActual
                            avisos.mostrar("Guardado en Mis precios.", "Deshacer") { onDeshacer(nuevo); guardado = null; guardadoId = null }
                        }
                    },
                    modifier = Modifier.padding(top = 8.dp),
                ) { Text(if (soloLugar) "Guardar con este lugar" else "Guardar en Mis precios") }
            }
        } else if (texto.isNotEmpty()) {
            Text(
                if (texto.toDoubleOrNull() == 0.0) "Escribe un precio mayor a cero." else "Escribe solo el precio, por ejemplo 45 o 45.50.",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 4.dp).semantics { liveRegion = LiveRegionMode.Polite },
            )
        }
        if (hayMisPrecios && guardado == null && texto.isEmpty()) {
            if (ultimoAnotado != null) {
                Text(
                    ultimoAnotado,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp).leerComo(hablado(ultimoAnotado)),
                )
            }
            TextButton(onClick = onVerMisPrecios, contentPadding = PaddingValues(horizontal = 0.dp, vertical = 8.dp)) {
                Text("Ver mis precios anotados")
            }
        }
    }
}

/** Mandado y aviso de bajada juntos: dos acciones rápidas en una sola tarjeta. */
@Composable
private fun TarjetaCompra(
    producto: Producto,
    articulo: ArticuloMandado?,
    onPoner: (ArticuloMandado?) -> Unit,
    onAbrirMandado: () -> Unit,
    seguido: Boolean,
    onSeguir: (Boolean) -> Unit,
    /** "Avisarme cuando bajen" de Ajustes: si está apagado, ningún producto avisa. */
    avisosActivos: Boolean = true,
    onActivarAvisos: () -> Unit = {},
) {
    val contexto = androidx.compose.ui.platform.LocalContext.current
    var permiso by remember { mutableStateOf(AvisosPrecios.permisoConcedido(contexto)) }
    var mostrarNegado by remember { mutableStateOf(!permiso) }
    var yaPedido by remember { mutableStateOf(false) }
    val pedir = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        permiso = it
        mostrarNegado = !it
        yaPedido = true
    }
    // Al volver de los ajustes del sistema se revisa otra vez el permiso.
    androidx.lifecycle.compose.LifecycleEventEffect(androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
        permiso = AvisosPrecios.permisoConcedido(contexto)
    }
    val avisos = LocalAvisos.current
    Tarjeta {
        if (articulo == null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    TituloTarjeta("¿Lo vas a comprar?")
                    Text(
                        "Agrégalo y calcula cuánto vas a gastar.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.width(12.dp))
                FilledTonalButton(onClick = { onPoner(articuloNuevo(producto)) }, shapes = ButtonDefaults.shapes()) {
                    Icon(Icons.Filled.AddShoppingCart, contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize))
                    Spacer(Modifier.width(8.dp))
                    Text("Agregar")
                }
            }
        } else {
            val selector: @Composable () -> Unit = {
                SelectorCantidad(articulo) { nuevo ->
                    onPoner(nuevo)
                    if (nuevo.kg <= 0.0) {
                        avisos.mostrar("Quitaste ${producto.nombreVisible.lowercase()} del mandado.", "Deshacer") { onPoner(articulo) }
                    }
                }
            }
            // Con letra grande la cantidad va abajo: junto al título no cabía.
            val apilar = LocalDensity.current.fontScale >= 1.3f
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    TituloTarjeta("En tu mandado")
                    TextButton(onClick = onAbrirMandado, contentPadding = PaddingValues(horizontal = 0.dp, vertical = 8.dp)) { Text("Ver mandado") }
                }
                if (!apilar) selector()
            }
            if (apilar) selector()
        }
        HorizontalDivider(Modifier.padding(vertical = 8.dp))
        FilaInterruptor(
            titulo = "Avisarme cuando baje",
            descripcion = "Te llega una notificación si baja 10% o más.",
            activo = seguido,
            onCambiar = { activo ->
                onSeguir(activo)
                if (activo && !permiso && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !yaPedido) {
                    mostrarNegado = false
                    pedir.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            },
        )
        if (seguido && !avisosActivos) {
            // Apagado en Ajustes: el interruptor de aquí se ve encendido, pero no llegaría nada.
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            ) {
                Column(Modifier.padding(12.dp)) {
                    Text(
                        "Los avisos de bajada están apagados en Ajustes; no te llegará este aviso.",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    )
                    Button(onClick = onActivarAvisos, shapes = ButtonDefaults.shapes(), modifier = Modifier.padding(top = 8.dp)) {
                        Text("Encender avisos")
                    }
                }
            }
        } else if (seguido && !permiso && mostrarNegado) {
            // Mismo recuadro que en Ajustes para la misma situación.
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            ) {
            Column(Modifier.padding(12.dp)) {
            Text(
                "Para que te llegue este aviso, permite las notificaciones de la app en el teléfono.",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            )
            Button(
                onClick = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !yaPedido) {
                        pedir.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        contexto.startActivity(
                            android.content.Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                                .putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, contexto.packageName)
                                .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK),
                        )
                    }
                },
                shapes = ButtonDefaults.shapes(),
                modifier = Modifier.padding(top = 8.dp),
            ) {
                Icon(Icons.Filled.NotificationsActive, contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize))
                Spacer(Modifier.width(8.dp))
                Text("Activar notificaciones")
            }
            }
            }
        }
    }
}

@Composable
private fun TarjetaCercanos(indice: Indice, producto: Producto, mercado: Mercado) {
    val ultimos = indice.preciosComparables(producto.id, producto.unidad)
    val precios = indice.cercanos(mercado, MERCADOS_COMPARACION + 4)
        .mapNotNull { m -> ultimos[m.id]?.let { m to it } }
        .take(MERCADOS_COMPARACION)
    if (precios.isEmpty()) return
    val masBarato = precios.minOfOrNull { it.second }
    Tarjeta {
        TituloTarjeta("En centrales cercanas")
        Text(
            "Mayoreo ${producto.porUnidad} en las centrales de abasto más cercanas" +
                (if (producto.porPieza) " que también lo reportan por pieza." else "."),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        precios.forEach { (m, frec) ->
            val actual = m.id == mercado.id
            Row(Modifier.fillMaxWidth().padding(top = 6.dp).semantics(mergeDescendants = true) {}) {
                val barato = frec == masBarato && precios.size > 1
                Text(
                    m.ciudad + (if (actual) " (tu central)" else "") + if (barato) " · más barato" else "",
                    fontWeight = if (actual || barato) FontWeight.Bold else FontWeight.Normal,
                    color = if (barato) ColorBaja else androidx.compose.ui.graphics.Color.Unspecified,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    "${pesos(frec)}${producto.sufijo}",
                    fontWeight = if (actual || barato) FontWeight.Bold else FontWeight.Normal,
                    color = if (barato) ColorBaja else androidx.compose.ui.graphics.Color.Unspecified,
                    modifier = Modifier.leerComo("${pesos(frec)} ${producto.elUnidad}"),
                )
            }
        }
    }
}

@Composable
internal fun Tarjeta(destacada: Boolean = false, content: @Composable () -> Unit) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = if (destacada) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
            contentColor = if (destacada) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
        ),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
    ) {
        Column(Modifier.padding(20.dp)) { content() }
    }
}

/** Cómo cobran en el puesto. */
private enum class UnidadCobro(val nombre: String, val etiqueta: String, val sufijo: String, val kg: Double) {
    KILO("Por kilo", "por kilo", "/kg", 1.0),
    MEDIO("Por ½ kg", "por medio kilo", "/½ kg", 0.5),
    CUARTO("Por ¼ kg", "por cuarto de kilo", "/¼ kg", 0.25),
    PIEZA("Por pieza", "por pieza", "/pieza", 1.0),
}
