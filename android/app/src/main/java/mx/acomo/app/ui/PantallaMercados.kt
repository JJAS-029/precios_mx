package mx.acomo.app.ui

import androidx.compose.runtime.LaunchedEffect

import androidx.compose.foundation.lazy.rememberLazyListState

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Button
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import mx.acomo.app.R
import androidx.compose.material3.Icon
import androidx.compose.material3.TextButton
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.toShape
import androidx.compose.ui.draw.clip
import mx.acomo.app.data.DIAS_DESACTUALIZADO
import mx.acomo.app.data.diasDesde
import mx.acomo.app.data.fechaCorta
import mx.acomo.app.data.fechaDatos
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.layout.imePadding
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import mx.acomo.app.data.Indice
import mx.acomo.app.data.Mercado
import mx.acomo.app.data.coincide
import mx.acomo.app.data.distanciaKm
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PantallaMercados(
    indice: Indice?,
    seleccionado: String?,
    error: String?,
    onElegir: (String) -> Unit,
    /** null cuando es la primera vez y aún no hay mercado elegido (no se puede volver). */
    onVolver: (() -> Unit)?,
    onReintentar: () -> Unit,
) {
    val contexto = LocalContext.current
    val alcance = rememberCoroutineScope()
    val teclado = LocalSoftwareKeyboardController.current
    var busqueda by rememberSaveable { mutableStateOf("") }
    var lat by rememberSaveable { mutableStateOf<Double?>(null) }
    var lon by rememberSaveable { mutableStateOf<Double?>(null) }
    var buscando by remember { mutableStateOf(false) }
    var aviso by remember { mutableStateOf<String?>(null) }

    fun ubicar() {
        buscando = true
        aviso = null
        alcance.launch {
            val loc = obtenerUbicacion(contexto)
            buscando = false
            if (loc != null) {
                lat = loc.latitude
                lon = loc.longitude
                busqueda = ""
            } else {
                aviso = "No pudimos obtener tu ubicación. Revisa que esté activada o busca tu ciudad."
            }
        }
    }

    // Si Android ya no vuelve a preguntar, el botón abre los ajustes de la app (si no, no pasaba nada).
    var bloqueada by remember { mutableStateOf(false) }
    val pedirPermiso = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        if (ok) { bloqueada = false; ubicar() } else {
            bloqueada = ubicacionBloqueada(contexto)
            aviso = "Sin permiso de ubicación. Puedes buscar tu ciudad o estado" +
                if (bloqueada) ", o permitirla en los ajustes del teléfono." else "."
        }
    }

    val usarUbicacion = {
        when {
            tienePermisoUbicacion(contexto) -> ubicar()
            bloqueada -> abrirAjustesApp(contexto)
            else -> pedirPermiso.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (onVolver == null) "Bienvenida" else "¿Dónde compras?", modifier = Modifier.semantics { heading() }) },
                navigationIcon = { if (onVolver != null) BotonVolver(onVolver) },
            )
        },
    ) { padding ->
        if (indice == null) {
            Column(
                Modifier.padding(padding).fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // También sin conexión se dice qué es la app (era lo primero que veía quien la instala sin señal).
                if (onVolver == null) Presentacion()
                if (error == null) {
                    LoadingIndicator(Modifier.padding(top = 32.dp).size(56.dp))
                    Text(
                        "Cargando centrales de abasto…",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 12.dp),
                    )
                } else {
                    EstadoVacio(
                        icono = Icons.Filled.CloudOff,
                        titulo = "Sin conexión",
                        texto = "$error\nLa primera vez se necesita internet para descargar los precios.",
                        accion = "Reintentar",
                        onAccion = onReintentar,
                    )
                }
            }
            return@Scaffold
        }

        val ordenados: List<Pair<Mercado, Double?>> = remember(indice, busqueda, lat, lon) {
            val filtrados = indice.mercados.filter { it.coincide(busqueda) }
            val la = lat
            val lo = lon
            if (la != null && lo != null) {
                filtrados.map { it to distanciaKm(la, lo, it.lat, it.lon) }.sortedBy { it.second }
            } else {
                filtrados.sortedWith(compareBy({ it.estado }, { it.ciudad })).map { it to null }
            }
        }

        val actual = indice.mercados.find { it.id == seleccionado }
        val listaEstado = rememberLazyListState()
        // Con la ubicación, la lista se desplaza a "Más cercanos a ti" (antes solo se reordenaba debajo).
        LaunchedEffect(lat) {
            if (lat != null) listaEstado.animateScrollToItem(if (onVolver == null) 4 else 3)
        }
        // Al escribir, se ocultan la presentación y el botón: el buscador sube y caben los resultados sobre el teclado.
        val escribiendo = busqueda.isNotBlank()
        LaunchedEffect(escribiendo) { if (escribiendo) listaEstado.scrollToItem(0) }
        LazyColumn(Modifier.padding(padding).fillMaxSize().imePadding().selectableGroup(), state = listaEstado) {
            if (onVolver == null && !escribiendo) {
                item(key = "presentacion") { Presentacion() }
            }
            if (!escribiendo) item(key = "explicacion") {
                // Al cambiar de central, la barra ya dice "¿Dónde compras?": no se repite.
                if (onVolver == null) EncabezadoSeccion("¿Dónde compras?", Modifier.padding(top = 0.dp))
                Text(
                    "Los precios justos se calculan con el mayoreo de la central de abasto que elijas. " +
                        "Escoge la más cercana a donde compras; puedes cambiarla cuando quieras.",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(16.dp, 0.dp, 16.dp, 8.dp),
                )
            }
            if (!escribiendo) item(key = "ubicacion") {
                Button(
                    shapes = ButtonDefaults.shapes(),
                    onClick = usarUbicacion,
                    enabled = !buscando,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).heightIn(min = 56.dp),
                ) {
                    Icon(Icons.Filled.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(if (buscando) "Buscando tu ubicación…" else if (bloqueada) "Permitir ubicación (ajustes)" else "Usar mi ubicación")
                }
                Text(
                    aviso ?: "Tu ubicación solo se usa en tu teléfono para ordenar las centrales por cercanía.",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (aviso != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(16.dp, 6.dp).semantics { liveRegion = LiveRegionMode.Polite },
                )
            }
            // Clave fija: al ocultarse lo de arriba, el buscador conserva el foco y el teclado.
            item(key = "buscador") {
                CampoBusqueda(
                    valor = busqueda,
                    onCambio = { busqueda = it },
                    texto = "Buscar ciudad o estado",
                    descripcion = "Buscar ciudad o estado",
                    modifier = Modifier.padding(16.dp, 8.dp),
                )
            }
            // Al buscar, TalkBack dice cuántas coinciden.
            if (busqueda.isNotBlank() && ordenados.isNotEmpty()) {
                item(key = "conteo") {
                    Text(
                        if (ordenados.size == 1) "1 central" else "${ordenados.size} centrales",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 16.dp).semantics { liveRegion = LiveRegionMode.Polite },
                    )
                }
            }
            if (lat != null && busqueda.isBlank()) {
                // Se anuncia al terminar de ubicar: la lista cambió de orden.
                item { EncabezadoSeccion("Más cercanos a ti", Modifier.padding(top = 0.dp).semantics { liveRegion = LiveRegionMode.Polite }) }
            } else if (actual != null && busqueda.isBlank()) {
                // La central elegida arriba, sin tener que buscarla en la lista por estado.
                item(key = "actual") {
                    EncabezadoSeccion("Tu central actual", Modifier.padding(top = 0.dp))
                    FilaMercado(actual, null, true) { onElegir(actual.id) }
                }
            }
            var estadoAnterior: String? = null
            // La central actual ya está arriba: no se repite en la lista por estado.
            val arriba = if (lat == null && busqueda.isBlank()) actual?.id else null
            ordenados.filter { it.first.id != arriba }.forEach { (m, km) ->
                // Sin ubicación, la lista va por estado: un encabezado por cada uno.
                if (km == null && m.estado != estadoAnterior) {
                    estadoAnterior = m.estado
                    item(key = "estado-" + m.estado) { EncabezadoSeccion(m.estado) }
                }
                item(key = m.id) { FilaMercado(m, km, m.id == seleccionado) { onElegir(m.id) } }
            }
            if (ordenados.isEmpty()) {
                item {
                    Column(Modifier.padding(16.dp).semantics { liveRegion = LiveRegionMode.Polite }) {
                        Text(
                            "No hay centrales de abasto que coincidan con \"$busqueda\". " +
                                "Prueba con el nombre de tu estado o usa tu ubicación para ver las más cercanas.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        TextButton(onClick = { busqueda = ""; usarUbicacion() }, modifier = Modifier.padding(top = 8.dp)) {
                            Text("Usar mi ubicación")
                        }
                    }
                }
            }
            item { FuenteSniim("Precios de mayoreo de las centrales de abasto.", Modifier.padding(16.dp, 16.dp)) }
        }
    }
}

@Composable
private fun Presentacion() {
    // Primer uso: qué es la app antes de pedir nada.
    Row(Modifier.padding(16.dp, 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Image(
            painter = painterResource(R.drawable.logo_koala),
            contentDescription = null,
            modifier = Modifier.size(64.dp),
        )
        Spacer(Modifier.width(16.dp))
        Column {
            Text("¿A cómo?", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
            Text(
                "Cuánto es justo pagar en el mercado o tianguis, y dónde está la gasolina más barata.",
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Composable
private fun FilaMercado(m: Mercado, km: Double?, elegido: Boolean, onClick: () -> Unit) {
    // En la fila elegida todo el texto usa onSecondaryContainer (contraste AA también en los temas oscuros Plus).
    val secundario = if (elegido) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
    ListItem(
        headlineContent = {
            Text(m.ciudad, fontWeight = if (elegido) FontWeight.Bold else FontWeight.Normal)
        },
        supportingContent = {
            val fecha = m.fechaDatos
            val viejo = (diasDesde(fecha) ?: 0) > DIAS_DESACTUALIZADO
            Column {
                Text(if (km != null) "${m.nombre} · ${m.estado}" else m.nombre)
                Text(
                    if (viejo) "Sin datos desde el ${fechaCorta(fecha)}" else "Datos al ${fechaCorta(fecha)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (viejo) MaterialTheme.colorScheme.error else secundario,
                )
            }
        },
        trailingContent = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (km != null) Text(formatoKm(km), style = MaterialTheme.typography.labelLarge)
                if (elegido) {
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
                }
            }
        },
        colors = if (elegido) {
            ListItemDefaults.colors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                headlineColor = MaterialTheme.colorScheme.onSecondaryContainer,
                supportingColor = MaterialTheme.colorScheme.onSecondaryContainer,
                trailingIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
            )
        } else {
            ListItemDefaults.colors()
        },
        modifier = Modifier.selectable(selected = elegido, role = Role.RadioButton, onClick = onClick),
    )
    HorizontalDivider(Modifier.padding(horizontal = 16.dp))
}

private fun formatoKm(km: Double): String = when {
    km < 10 -> "${(km * 10).roundToInt() / 10.0} km"
    else -> "${km.roundToInt()} km"
}
