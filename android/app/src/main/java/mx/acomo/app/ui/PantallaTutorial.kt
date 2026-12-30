package mx.acomo.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

/** Una página del tutorial: emoji decorativo, título, explicación corta y, si aplica, dónde tocar paso a paso. */
private data class PaginaTutorial(val emoji: String, val titulo: String, val texto: String, val pasos: List<String> = emptyList())

private val PAGINAS = listOf(
    PaginaTutorial(
        "🍅", "Sabe cuánto es justo pagar",
        "Cada semana el gobierno (SNIIM) publica cuánto cuestan las frutas y verduras en las centrales de abasto. " +
            "Con eso te decimos hasta cuánto es justo pagar en el mercado o el tianguis.",
    ),
    PaginaTutorial(
        "🚦", "¿Te están cobrando de más?",
        "Compruébalo en el puesto, en segundos:",
        listOf(
            "Busca el producto arriba en Precios y tócalo.",
            "En \"¿Cuánto te cobran?\" elige por kilo, medio, cuarto o pieza.",
            "Escribe el precio: verde es buen precio; amarillo o rojo, está caro.",
        ),
    ),
    PaginaTutorial(
        "🔔", "Avisos cuando baja",
        "Te avisamos con una notificación:",
        listOf(
            "Abre un producto y activa \"Avisarme cuando baje\": te llega un aviso si baja 10% o más.",
            "En Gasolina, toca la estrella ☆ de una gasolinera para que sea favorita y te avisemos cuando baje.",
            "En Ajustes ves y quitas tus avisos.",
        ),
    ),
    PaginaTutorial(
        "🛒", "Tu lista del mandado",
        "Calcula cuánto vas a gastar y mándala a quien va a comprar:",
        listOf(
            "Toca el carrito 🛒 junto a cada producto que necesitas.",
            "En la pestaña Mandado ajusta cuántos kilos o piezas con − y +.",
            "Toca \"Compartir\" para mandarla por WhatsApp con el precio justo de cada cosa, o \"Guardar lista\" para la próxima vez.",
        ),
    ),
    PaginaTutorial(
        "⛽", "Gasolina más barata cerca",
        "Precios de hoy de las gasolineras cercanas:",
        listOf(
            "En la pestaña Gasolina elige Magna, Premium o Diésel.",
            "Toca \"Mapa\" (arriba) para verlas en el mapa: azul es más barata y rojo, más cara.",
            "Toca una gasolinera para ver su precio; \"Ir\" te abre la ruta. Con \"Buscar en otra zona\" ves otro lugar.",
        ),
    ),
    PaginaTutorial(
        "📍", "¿Para qué tu ubicación?",
        "Solo para encontrar la central de abasto y las gasolineras más cercanas a ti, con \"Usar mi ubicación\". " +
            "Se usa únicamente en tu teléfono: no la guardamos ni la compartimos. " +
            "Si prefieres no darla, busca tu ciudad a mano; la app funciona igual.",
    ),
)

/**
 * Tutorial de bienvenida: páginas que se deslizan, con dónde tocar para cada cosa. Sale solo en instalaciones nuevas, antes de elegir la central,
 * y se puede repetir desde Ajustes → "Ver tutorial".
 *
 * [desdeAjustes]: el último botón dice "Listo" en vez de "Elegir mi central".
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PantallaTutorial(desdeAjustes: Boolean, onTerminar: () -> Unit) {
    val paginas = rememberPagerState { PAGINAS.size }
    val alcance = rememberCoroutineScope()
    val ultima = paginas.currentPage == PAGINAS.lastIndex
    // Atrás regresa una página; en la primera sale (desde Ajustes) o no hace nada (primera vez: no hay a dónde volver).
    BackHandler(enabled = paginas.currentPage > 0 || desdeAjustes) {
        if (paginas.currentPage > 0) alcance.launch { paginas.animateScrollToPage(paginas.currentPage - 1) } else onTerminar()
    }

    Surface(color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            // "Saltar" arriba a la derecha, siempre a la mano (en la última página ya no hace falta).
            Box(Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 8.dp)) {
                if (!ultima) TextButton(onClick = onTerminar, modifier = Modifier.align(Alignment.CenterEnd)) { Text("Saltar") }
            }
            HorizontalPager(paginas, modifier = Modifier.weight(1f).fillMaxWidth()) { i ->
                Pagina(PAGINAS[i])
            }
            Indicador(paginas.currentPage, PAGINAS.size)
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (paginas.currentPage > 0) {
                    TextButton(onClick = { alcance.launch { paginas.animateScrollToPage(paginas.currentPage - 1) } }) { Text("Anterior") }
                } else {
                    Spacer(Modifier.width(1.dp))
                }
                Button(
                    onClick = {
                        if (ultima) onTerminar() else alcance.launch { paginas.animateScrollToPage(paginas.currentPage + 1) }
                    },
                    shapes = ButtonDefaults.shapes(),
                ) {
                    Text(if (!ultima) "Siguiente" else if (desdeAjustes) "Listo" else "Elegir mi central")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun Pagina(p: PaginaTutorial) {
    // Con letra grande el texto puede no caber: la página se desplaza.
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            Modifier.size(120.dp).clip(MaterialShapes.Cookie9Sided.toShape())
                .background(MaterialTheme.colorScheme.primaryContainer).clearAndSetSemantics {},
            contentAlignment = Alignment.Center,
        ) {
            // Tamaño fijo en dp: el emoji es decorativo y no debe desbordar la forma con letra grande.
            val densidad = LocalDensity.current
            Text(p.emoji, fontSize = with(densidad) { 58.dp.toSp() })
        }
        Spacer(Modifier.height(24.dp))
        Text(
            p.titulo,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics { heading() },
        )
        Spacer(Modifier.height(16.dp))
        Text(
            p.texto,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (p.pasos.isNotEmpty()) {
            Spacer(Modifier.height(20.dp))
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                p.pasos.forEachIndexed { i, paso ->
                    // Cada paso se lee completo con su número ("Paso 1: ...").
                    Row(Modifier.semantics(mergeDescendants = true) {}, verticalAlignment = Alignment.Top) {
                        Box(
                            Modifier.size(28.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary)
                                .clearAndSetSemantics { contentDescription = "Paso ${i + 1}:" },
                            contentAlignment = Alignment.Center,
                        ) {
                            // Tamaño fijo: con letra grande el número se salía del círculo (el paso sí crece).
                            val densidad = LocalDensity.current
                            Text("${i + 1}", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold,
                                fontSize = with(densidad) { 15.dp.toSp() })
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(paso, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

/** Puntos de página; TalkBack lee "Página 2 de 4". */
@Composable
private fun Indicador(actual: Int, total: Int) {
    Row(
        Modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = "Página ${actual + 1} de $total" },
        horizontalArrangement = Arrangement.Center,
    ) {
        repeat(total) { i ->
            val ancho by animateDpAsState(if (i == actual) 24.dp else 8.dp, label = "punto")
            Box(
                Modifier.padding(horizontal = 4.dp).size(width = ancho, height = 8.dp).clip(CircleShape)
                    .background(if (i == actual) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
            )
        }
    }
}
