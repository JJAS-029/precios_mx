package mx.acomo.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp

/**
 * Fuentes oficiales de los datos y la renuncia de responsabilidad. Google Play exige que una app con
 * información gubernamental enlace sus fuentes originales y diga que no representa a ninguna entidad pública.
 */
object Fuentes {
    const val SNIIM = "https://www.economia-sniim.gob.mx"
    const val CNE = "https://www.gob.mx/cne"
    const val CNE_PRECIOS = "https://publicacionexterna.azurewebsites.net/publicaciones/prices"

    const val RENUNCIA =
        "¿A cómo? es una app independiente: no representa a ninguna entidad pública ni está afiliada al " +
            "Gobierno de México, la Secretaría de Economía ni la Comisión Nacional de Energía."
}

/** Texto con uno o más enlaces que se abren en el navegador. [partes]: texto normal o (texto, url). */
@Composable
fun TextoConEnlaces(vararg partes: Any, estilo: TextStyle = MaterialTheme.typography.bodySmall, modifier: Modifier = Modifier) {
    val enlace = TextLinkStyles(
        SpanStyle(color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Medium, textDecoration = TextDecoration.Underline),
    )
    Text(
        buildAnnotatedString {
            partes.forEach { p ->
                when (p) {
                    is Pair<*, *> -> withLink(LinkAnnotation.Url(p.second as String, enlace)) { append(p.first as String) }
                    else -> append(p.toString())
                }
            }
        },
        style = estilo,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier,
    )
}

/** Pie corto con la fuente del SNIIM enlazada. */
@Composable
fun FuenteSniim(detalle: String, modifier: Modifier = Modifier) {
    // El enlace va en su propia fila tocable (en el párrafo medía ~16 dp de alto).
    androidx.compose.foundation.layout.Column(modifier) {
        Text(
            "Fuente: SNIIM, Secretaría de Economía. $detalle No es una app del gobierno.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FilaEnlace("Sistema Nacional de Información e Integración de Mercados", "economia-sniim.gob.mx", Fuentes.SNIIM)
    }
}

/** Fila tocable (48 dp o más) que abre un enlace oficial en el navegador. */
@Composable
internal fun FilaEnlace(titulo: String, detalle: String, url: String) {
    val abrir = LocalUriHandler.current
    Row(
        Modifier.fillMaxWidth().heightIn(min = 56.dp)
            .clickable(role = Role.Button, onClickLabel = "Abrir sitio") { abrir.openUri(url) }
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(titulo, style = MaterialTheme.typography.bodyLarge)
            Text(detalle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
        }
        // Separado del texto: con títulos largos casi lo tocaba.
        Spacer(Modifier.width(12.dp))
        Icon(
            Icons.AutoMirrored.Filled.OpenInNew,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp),
        )
    }
}

/** Sección completa para Ajustes: todas las fuentes y la renuncia. */
@Composable
fun SeccionFuentes() {
    Column {
        FilaEnlace(
            "Frutas, verduras, chiles, huevo y pollo: SNIIM, Secretaría de Economía",
            "economia-sniim.gob.mx",
            Fuentes.SNIIM,
        )
        HorizontalDivider()
        FilaEnlace("Gasolina y diésel: Comisión Nacional de Energía (antes CRE)", "gob.mx/cne", Fuentes.CNE)
        HorizontalDivider()
        FilaEnlace("Datos abiertos de precios de gasolina (CNE)", "Publicación oficial de precios de la CNE", Fuentes.CNE_PRECIOS)
        Text(
            Fuentes.RENUNCIA + " Los precios de menudeo, el semáforo y la temporada son estimados de la app.",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(top = 12.dp),
        )
    }
}
