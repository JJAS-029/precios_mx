package mx.acomo.app

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.RemoteViews
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import mx.acomo.app.data.AlmacenLocal
import mx.acomo.app.data.Repositorio
import mx.acomo.app.data.fechaCorta
import mx.acomo.app.data.fechaDatos
import mx.acomo.app.data.flechaCambio
import mx.acomo.app.data.hablaWidget
import mx.acomo.app.data.pesosRedondo
import mx.acomo.app.data.productosWidget

/**
 * Widget "Precios de hoy": lo justo por kilo de 3 productos (favoritos, con aviso, del mandado o los más baratos),
 * con la copia guardada de la central elegida. No descarga nada: lo actualizan la app y la revisión de avisos.
 */
class WidgetPrecios : AppWidgetProvider() {

    /**
     * Al actualizar la app, el lanzador vuelve a poner el diseño inicial poco después de avisar: se dibuja ahora
     * y otra vez a los pocos segundos (si no, quedaba vacío hasta abrir la app).
     */
    override fun onReceive(contexto: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_MY_PACKAGE_REPLACED) return super.onReceive(contexto, intent)
        val manager = AppWidgetManager.getInstance(contexto) ?: return
        val ids = manager.getAppWidgetIds(ComponentName(contexto, WidgetPrecios::class.java))
        if (ids.isEmpty()) return
        dibujar(manager, ids, contexto, repetirEn = 5_000)
    }

    override fun onUpdate(contexto: Context, manager: AppWidgetManager, ids: IntArray) = dibujar(manager, ids, contexto)

    private fun dibujar(manager: AppWidgetManager, ids: IntArray, contexto: Context, repetirEn: Long = 0) {
        val pendiente = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                ids.forEach { manager.updateAppWidget(it, construir(contexto)) }
                if (repetirEn > 0) {
                    kotlinx.coroutines.delay(repetirEn)
                    ids.forEach { manager.updateAppWidget(it, construir(contexto)) }
                }
            } finally {
                pendiente.finish()
            }
        }
    }

    companion object {
        private val FILAS = intArrayOf(R.id.fila0, R.id.fila1, R.id.fila2)
        private val NOMBRES = intArrayOf(R.id.nombre0, R.id.nombre1, R.id.nombre2)
        // Bajó y subió son dos textos con su color en el diseño: así toman el tono claro u oscuro del teléfono.
        private val BAJAS = intArrayOf(R.id.baja0, R.id.baja1, R.id.baja2)
        private val SUBES = intArrayOf(R.id.sube0, R.id.sube1, R.id.sube2)
        private val PRECIOS = intArrayOf(R.id.precio0, R.id.precio1, R.id.precio2)

        /** Vuelve a dibujar los widgets puestos (si no hay ninguno, no hace nada). */
        fun actualizar(contexto: Context) {
            val manager = AppWidgetManager.getInstance(contexto) ?: return
            val ids = manager.getAppWidgetIds(ComponentName(contexto, WidgetPrecios::class.java))
            if (ids.isEmpty()) return
            contexto.sendBroadcast(
                Intent(contexto, WidgetPrecios::class.java)
                    .setAction(AppWidgetManager.ACTION_APPWIDGET_UPDATE)
                    .putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids),
            )
        }

        private fun abrir(contexto: Context, codigo: Int, productoId: String?): PendingIntent {
            val intent = Intent(contexto, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                productoId?.let { putExtra(AvisosPrecios.EXTRA_PRODUCTO, it) }
            }
            return PendingIntent.getActivity(
                contexto, codigo, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
        }

        private suspend fun construir(contexto: Context): RemoteViews {
            val v = RemoteViews(contexto.packageName, R.layout.widget_precios)
            v.setOnClickPendingIntent(R.id.widget_raiz, abrir(contexto, 100, null))
            val almacen = AlmacenLocal.de(contexto)
            val repo = Repositorio.de(contexto)
            val mercado = almacen.mercado
            val datos = mercado?.let { repo.mercadoCache(it) }
            val filas = datos?.let {
                productosWidget(it.productos, almacen.favoritos.keys, almacen.seguidos.keys, almacen.mandado.map { a -> a.productoId })
            }.orEmpty()

            val ciudad = mercado?.let { id -> repo.indiceCache()?.mercados?.find { it.id == id }?.ciudad }.orEmpty()
            v.setTextViewText(R.id.titulo, if (ciudad.isBlank()) "Lo justo por kilo" else "Lo justo por kilo · $ciudad")
            v.setViewVisibility(R.id.vacio, if (filas.isEmpty()) View.VISIBLE else View.GONE)
            v.setTextViewText(
                R.id.vacio,
                if (mercado == null) "Abre ¿A cómo? y elige tu central de abasto." else "Abre ¿A cómo? para descargar los precios.",
            )
            v.setTextViewText(
                R.id.pie,
                datos?.fechaDatos?.takeIf { it.isNotBlank() && filas.isNotEmpty() }
                    ?.let { "Mayoreo del ${fechaCorta(it)}" }.orEmpty(),
            )
            FILAS.indices.forEach { i ->
                val f = filas.getOrNull(i)
                v.setViewVisibility(FILAS[i], if (f == null) View.GONE else View.VISIBLE)
                if (f == null) return@forEach
                v.setTextViewText(NOMBRES[i], "${f.emoji} ${f.nombre}")
                val flecha = flechaCambio(f.cambio)
                val bajo = flecha.startsWith("▼")
                v.setTextViewText(BAJAS[i], flecha)
                v.setTextViewText(SUBES[i], flecha)
                v.setViewVisibility(BAJAS[i], if (flecha.isNotEmpty() && bajo) View.VISIBLE else View.GONE)
                v.setViewVisibility(SUBES[i], if (flecha.isNotEmpty() && !bajo) View.VISIBLE else View.GONE)
                v.setTextViewText(PRECIOS[i], "hasta ${pesosRedondo(f.justoKg)}" + if (f.porPieza) "/pza" else "")
                // TalkBack lee el renglón completo, sin "flecha abajo" ni "/kg".
                v.setContentDescription(FILAS[i], hablaWidget(f))
                v.setOnClickPendingIntent(FILAS[i], abrir(contexto, 101 + i, f.id))
            }
            return v
        }
    }
}
