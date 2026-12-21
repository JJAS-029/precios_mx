package mx.acomo.app.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip

import android.content.Context
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.MobileAds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import mx.acomo.app.BuildConfig

object Anuncios {
    private var iniciado = false

    /** Inicia el SDK de anuncios en segundo plano (una sola vez y solo si no hay Plus). */
    fun iniciar(contexto: Context) {
        if (iniciado) return
        iniciado = true
        CoroutineScope(Dispatchers.IO).launch { MobileAds.initialize(contexto.applicationContext) {} }
    }
}

/** Banner adaptable al ancho de la pantalla. No se muestra con ¿A cómo? Plus. */
@Composable
fun BannerAnuncio(plus: Boolean, modifier: Modifier = Modifier) {
    if (plus) return
    val contexto = LocalContext.current
    val ancho = LocalConfiguration.current.screenWidthDp
    val vista = remember(ancho) {
        Anuncios.iniciar(contexto)
        AdView(contexto).apply {
            adUnitId = BuildConfig.ADMOB_BANNER
            // 16 dp menos: el anuncio va con margen y esquinas, no de borde a borde (en modo oscuro era una franja blanca).
            setAdSize(AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(contexto, ancho - 16))
            loadAd(AdRequest.Builder().build())
        }
    }
    DisposableEffect(vista) { onDispose { vista.destroy() } }
    // Enmarcado y rotulado para que no se confunda con el contenido de la app.
    Column(modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceContainerHigh)) {
        HorizontalDivider()
        Text(
            "Anuncio",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 16.dp, top = 6.dp, bottom = 2.dp),
        )
        AndroidView(
            { vista },
            Modifier.fillMaxWidth().padding(start = 8.dp, end = 8.dp, bottom = 12.dp)
                .clip(RoundedCornerShape(8.dp))
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp)),
        )
        HorizontalDivider()
    }
}
