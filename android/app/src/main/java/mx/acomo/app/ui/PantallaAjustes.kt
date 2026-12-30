package mx.acomo.app.ui

import androidx.compose.material.icons.filled.NotificationsActive

import androidx.compose.material3.FilledTonalButton

import androidx.compose.material3.Surface

import androidx.compose.ui.semantics.LiveRegionMode

import androidx.compose.ui.semantics.liveRegion

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.foundation.clickable
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import mx.acomo.app.AvisosPrecios
import mx.acomo.app.BuildConfig
import mx.acomo.app.EstadoCompra
import mx.acomo.app.ui.theme.EstiloColor
import mx.acomo.app.ui.theme.ModoTema

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PantallaAjustes(
    estilo: EstiloColor,
    modo: ModoTema,
    plus: Boolean,
    compra: EstadoCompra,
    onComprar: (Activity) -> Unit,
    onLimpiarMensajeCompra: () -> Unit,
    avisos: Boolean,
    /** Productos seguidos: id -> nombre. */
    seguidos: Map<String, String>,
    onAvisos: (Boolean) -> Unit,
    onDejarDeSeguir: (String) -> Unit,
    /** Abre el producto seguido (para ver su precio de hoy). */
    onAbrirProducto: (String) -> Unit = {},
    onVolverASeguir: (String, String) -> Unit,
    avisosTemporada: Boolean,
    onAvisosTemporada: (Boolean) -> Unit,
    avisosGasolina: Boolean = false,
    onAvisosGasolina: (Boolean) -> Unit = {},
    /** Cuántas gasolineras favoritas hay y qué combustible se usa (para explicar el aviso). */
    gasolineras: Int = 0,
    combustible: String = "Magna",
    onPermiso: () -> Unit,
    onEstilo: (EstiloColor) -> Unit,
    onModo: (ModoTema) -> Unit,
    onCambiarPlus: (Boolean) -> Unit,
    onVolver: () -> Unit,
    /** Central elegida (rige Precios, Mandado y Gasolina) y cómo cambiarla. */
    mercado: mx.acomo.app.data.Mercado? = null,
    onCambiarMercado: () -> Unit = {},
    onVerTutorial: () -> Unit = {},
) {
    val avisosUi = LocalAvisos.current
    val actividad = LocalActivity.current
    val obtenerPlus = {
        onLimpiarMensajeCompra()
        actividad?.let(onComprar)
        Unit
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ajustes", modifier = Modifier.semantics { heading() }) },
                navigationIcon = { BotonVolver(onVolver) },
            )
        },
    ) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            TarjetaPlus(plus, compra.precio, compra.pendiente, onObtener = obtenerPlus)
            compra.mensaje?.let {
                Text(
                    it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                )
            }

            Titulo("Tu central de abasto")
            BotonMercado(mercado, onCambiarMercado, margen = 0.dp)

            Titulo("Avisos")
            SeccionAvisos(
                avisos, seguidos, onAvisos,
                onQuitar = { id, nombre ->
                    onDejarDeSeguir(id)
                    avisosUi.mostrar("Ya no sigues $nombre", "Deshacer") { onVolverASeguir(id, nombre) }
                },
                avisosTemporada, onAvisosTemporada, onPermiso,
                onAbrirProducto,
                avisosGasolina, onAvisosGasolina, gasolineras, combustible,
            )

            Titulo("Modo")
            SelectorUnico(ModoTema.entries.map { it.nombre }, ModoTema.entries.indexOf(modo), { onModo(ModoTema.entries[it]) })

            Titulo("Color")
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                shape = MaterialTheme.shapes.large,
            ) {
                // Grupo de opciones solo si hay varias elegibles (sin Plus, las bloqueadas son botones).
                Column(if (plus) Modifier.selectableGroup() else Modifier) {
                    EstiloColor.entries
                        .filter { it != EstiloColor.DINAMICO || EstiloColor.dinamicoDisponible }
                        .forEach { e ->
                            val bloqueado = e.plus && !plus
                            val efectivo = if (estilo.plus && !plus) EstiloColor.VERDE else estilo
                            val elegido = e == efectivo
                            Row(
                                Modifier.fillMaxWidth().heightIn(min = 56.dp)
                                    // Los de Plus no se pueden elegir: son botones (abren la oferta), no opciones de radio.
                                    .then(
                                        if (bloqueado) {
                                            Modifier.clickable(role = Role.Button, onClickLabel = "ver Plus") {
                                                avisosUi.mostrar("\"${e.nombre}\" es parte de ¿A cómo? Plus.", "Obtener Plus", obtenerPlus)
                                            }
                                        } else {
                                            Modifier.selectable(selected = elegido, role = Role.RadioButton) { onEstilo(e) }
                                        },
                                    )
                                    .clearAndSetSemantics {
                                        contentDescription = e.nombre + if (bloqueado) ", requiere Plus" else ""
                                        if (!bloqueado) selected = elegido
                                        role = if (bloqueado) Role.Button else Role.RadioButton
                                        onClick(label = if (bloqueado) "ver Plus" else null) {
                                            if (bloqueado) avisosUi.mostrar("\"${e.nombre}\" es parte de ¿A cómo? Plus.", "Obtener Plus", obtenerPlus)
                                            else onEstilo(e)
                                            true
                                        }
                                    }
                                    .padding(16.dp, 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    Modifier.size(36.dp)
                                        .clip(if (elegido) MaterialShapes.Cookie9Sided.toShape() else CircleShape)
                                        .background(e.muestra)
                                        .then(if (elegido) Modifier else Modifier.border(2.dp, MaterialTheme.colorScheme.outline, CircleShape)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (elegido) Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White)
                                }
                                Spacer(Modifier.width(16.dp))
                                Text(
                                    e.nombre,
                                    Modifier.weight(1f),
                                    fontWeight = if (elegido) FontWeight.Bold else FontWeight.Normal,
                                )
                                if (bloqueado) {
                                    Spacer(Modifier.width(12.dp))
                                    Icon(
                                        Icons.Filled.Lock,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text("Plus", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                }
            }


            if (BuildConfig.DEBUG) {
                Titulo("Pruebas (solo en versión de desarrollo)")
                FilaInterruptor("Activar Plus de prueba", null, plus, onCambiarPlus)
                val ctx = LocalContext.current
                OutlinedButton(onClick = { AvisosPrecios.probarAhora(ctx) }) { Text("Probar aviso ahora") }
                OutlinedButton(onClick = { AvisosPrecios.probarTemporada(ctx) }) { Text("Probar aviso de temporada") }
                OutlinedButton(onClick = { AvisosPrecios.probarGasolina(ctx) }) { Text("Probar aviso de gasolina") }
            }

            Titulo("Fuentes oficiales y aviso")
            // En tarjeta, como "Color" y "Avisos".
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                shape = MaterialTheme.shapes.large,
            ) {
                Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp)) { SeccionFuentes() }
            }

            Titulo("Acerca de")
            // El tutorial de bienvenida, para repasarlo cuando se quiera.
            androidx.compose.material3.OutlinedButton(
                onClick = onVerTutorial,
                modifier = Modifier.padding(bottom = 12.dp),
            ) { Text("Ver tutorial") }
            Text(
                "Precios de mayoreo actualizados cada semana; gasolina, cada día. " +
                    "El precio justo de menudeo es un estimado.\n\nVersión ${BuildConfig.VERSION_NAME}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun TarjetaPlus(plus: Boolean, precio: String?, pendiente: Boolean, onObtener: () -> Unit) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
        ),
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
    ) {
        Column(Modifier.padding(20.dp)) {
            TituloTarjeta("¿A cómo? Plus")
            Spacer(Modifier.height(8.dp))
            if (plus) {
                Text("Tienes Plus. ¡Gracias por apoyar la app!")
            } else {
                val extra = if (EstiloColor.dinamicoDisponible) "\n• Colores de tu fondo de pantalla" else ""
                Text("• Sin anuncios\n• 4 temas de color extra$extra")
                Text(
                    "Pago único. Se queda en tu cuenta de Google Play aunque cambies de teléfono.",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 8.dp),
                )
                Spacer(Modifier.height(12.dp))
                Button(onClick = onObtener, enabled = !pendiente, shapes = ButtonDefaults.shapes()) {
                    Text(
                        when {
                            pendiente -> "Pago pendiente"
                            precio != null -> "Obtener Plus · $precio"
                            else -> "Obtener Plus"
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun Titulo(texto: String) {
    Text(
        texto,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        // Mismo espacio que los encabezados de sección del resto de la app.
        modifier = Modifier.padding(top = 20.dp, bottom = 8.dp).semantics { heading() },
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SeccionAvisos(
    avisos: Boolean,
    seguidos: Map<String, String>,
    onAvisos: (Boolean) -> Unit,
    onQuitar: (String, String) -> Unit,
    avisosTemporada: Boolean,
    onAvisosTemporada: (Boolean) -> Unit,
    onPermiso: () -> Unit,
    onAbrirProducto: (String) -> Unit,
    avisosGasolina: Boolean,
    onAvisosGasolina: (Boolean) -> Unit,
    gasolineras: Int,
    combustible: String,
) {
    val contexto = LocalContext.current
    var permiso by remember { mutableStateOf(AvisosPrecios.permisoConcedido(contexto)) }
    // Si el usuario lo cambia en los ajustes del sistema y regresa, se vuelve a revisar.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        val ahora = AvisosPrecios.permisoConcedido(contexto)
        if (ahora != permiso) { permiso = ahora; onPermiso() }
    }
    var yaPedido by remember { mutableStateOf(false) }
    val pedir = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        permiso = it
        yaPedido = true
        onPermiso()
    }
    val pedirPermiso = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !yaPedido) {
            pedir.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            contexto.startActivity(
                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                    .putExtra(Settings.EXTRA_APP_PACKAGE, contexto.packageName)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        }
    }
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = MaterialTheme.shapes.large,
    ) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            // Sin permiso del teléfono: una nota (no un error) con el botón para permitirlas. Los interruptores
            // muestran lo que la persona eligió y se pueden apagar sin dar permiso.
            if ((avisos || avisosTemporada || avisosGasolina) && !permiso) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Text(
                            "Para que te lleguen estos avisos, permite las notificaciones de ¿A cómo? en tu teléfono.",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                        )
                        Button(onClick = pedirPermiso, shapes = ButtonDefaults.shapes(), modifier = Modifier.padding(top = 8.dp)) {
                            Icon(Icons.Filled.NotificationsActive, contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize))
                            Spacer(Modifier.width(8.dp))
                            Text("Activar notificaciones")
                        }
                    }
                }
            }
            FilaInterruptor(
                "Avisarme cuando bajen",
                // Encendido pero sin permiso: se dice que está en pausa (verlo en verde hacía creer que llegaría).
                (if (avisos && !permiso) "En pausa hasta que permitas las notificaciones. " else "") +
                    (if (seguidos.isEmpty()) "Aún no eliges productos: ábrelos y activa \"Avisarme cuando baje\"."
                    else "De los productos de abajo. Se revisa cada semana, cuando salen precios nuevos."),
                avisos,
                onCambiar = { activo ->
                    onAvisos(activo)
                    if (activo && !permiso) pedirPermiso()
                },
                modifier = Modifier.padding(vertical = 8.dp),
            )
            FilaInterruptor(
                "Avisarme cuando empiece una temporada",
                (if (avisosTemporada && !permiso) "En pausa hasta que permitas las notificaciones. " else "") +
                    "Por ejemplo: \"Empieza la temporada de mandarina\". Un aviso al mes como máximo.",
                avisosTemporada,
                onCambiar = { activo ->
                    onAvisosTemporada(activo)
                    if (activo && !permiso) pedirPermiso()
                },
                modifier = Modifier.padding(vertical = 8.dp),
            )
            FilaInterruptor(
                "Avisarme cuando baje la gasolina",
                (if (avisosGasolina && !permiso) "En pausa hasta que permitas las notificaciones. " else "") +
                    when (gasolineras) {
                        0 -> "Aún no tienes gasolineras favoritas: márcalas con la estrella en Gasolina."
                        1 -> "En tu gasolinera favorita"
                        else -> "En tus $gasolineras gasolineras favoritas"
                    }.let { if (gasolineras == 0) it else "$it, si la $combustible baja 25 centavos o más por litro." },
                avisosGasolina,
                onCambiar = { activo ->
                    onAvisosGasolina(activo)
                    if (activo && !permiso) pedirPermiso()
                },
                modifier = Modifier.padding(vertical = 8.dp),
            )
            HorizontalDivider(Modifier.padding(vertical = 8.dp))
            TituloTarjeta("Productos con aviso de bajada", Modifier.padding(vertical = 4.dp))
            if (seguidos.isEmpty()) {
                Text(
                    "Ninguno todavía.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 8.dp),
                )
            } else {
                seguidos.entries.sortedBy { it.value }.forEach { (id, nombre) ->
                    // Tocar el producto lo abre para ver su precio de hoy.
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.heightIn(min = 48.dp).clickable(onClickLabel = "Ver precio") { onAbrirProducto(id) },
                    ) {
                        Icon(
                            Icons.Filled.Notifications,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp),
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(nombre, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                        TextButton(onClick = { onQuitar(id, nombre) }) {
                            Text("Quitar", Modifier.clearAndSetSemantics { contentDescription = "Dejar de seguir $nombre" })
                        }
                    }
                }
            }
        }
    }
}
