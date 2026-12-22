package mx.acomo.app.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import mx.acomo.app.BuildConfig
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.zip.GZIPInputStream

/**
 * Descarga los JSON generados por el recolector y guarda copia local
 * para que la app funcione sin internet (en el mercado suele haber mala señal).
 */
class Repositorio(
    /** URL base que termina en "/data/". */
    private val urlBase: String,
    private val dirCache: File,
) {
    private val json = Json { ignoreUnknownKeys = true }

    companion object {
        fun de(contexto: Context) = Repositorio(BuildConfig.URL_DATOS, File(contexto.filesDir, "datos"))
    }

    suspend fun indiceCache(): Indice? = leer("indice.json")
    suspend fun mercadoCache(id: String): DatosMercado? = leer("mercados/$id.json")

    suspend fun temporadaCache(): Temporada? = leer("temporada.json")

    suspend fun descargarIndice(): Indice = descargar("indice.json")
    suspend fun descargarTemporada(): Temporada = descargar("temporada.json")

    suspend fun gasolinaCache(): DatosGasolina? = leer("gasolina.json")
    suspend fun descargarGasolina(): DatosGasolina = descargar("gasolina.json")

    /** Antigüedad de la copia guardada de un archivo, en horas (null si no hay copia). */
    fun horasDeCopia(ruta: String): Double? =
        archivo(ruta).takeIf { it.exists() }?.let { (System.currentTimeMillis() - it.lastModified()) / 3_600_000.0 }
    suspend fun descargarMercado(id: String): DatosMercado = descargar("mercados/$id.json")

    private suspend inline fun <reified T> leer(ruta: String): T? = withContext(Dispatchers.IO) {
        runCatching { json.decodeFromString<T>(archivo(ruta).readText()) }.getOrNull()
    }

    private suspend inline fun <reified T> descargar(ruta: String): T = withContext(Dispatchers.IO) {
        val destino = archivo(ruta)
        val etiqueta = File(destino.path + ".etag")
        // Si ya hay copia, se pregunta si cambió: sin cambios, el servidor responde 304 sin mandar el archivo
        // (la gasolina, 320 KB, cambia una vez al día y la revisión en segundo plano corre dos veces).
        val previa = etiqueta.takeIf { destino.exists() && it.exists() }?.readText()?.trim()
        val respuesta = descargarTexto(urlBase + ruta, previa)
        if (respuesta == null) {
            // Sin cambios: la copia se da por revisada ahora (cuenta para "descargar si tiene más de 6 h").
            destino.setLastModified(System.currentTimeMillis())
            // Si la copia se dañó, sin etiqueta la próxima vez se baja completa.
            return@withContext runCatching { json.decodeFromString<T>(destino.readText()) }
                .onFailure { etiqueta.delete() }
                .getOrThrow()
        }
        val (texto, nueva) = respuesta
        val datos = json.decodeFromString<T>(texto) // valida antes de guardar
        destino.parentFile?.mkdirs()
        val tmp = File(destino.path + ".tmp")
        tmp.writeText(texto)
        tmp.renameTo(destino)
        if (nueva != null) etiqueta.writeText(nueva) else etiqueta.delete()
        datos
    }

    private fun archivo(ruta: String) = File(dirCache, ruta)

    /** Texto y ETag del archivo; null si no cambió desde [etiqueta] (respuesta 304). */
    private fun descargarTexto(url: String, etiqueta: String?): Pair<String, String?>? {
        val conexion = URL(url).openConnection() as HttpURLConnection
        try {
            conexion.connectTimeout = 15_000
            conexion.readTimeout = 30_000
            conexion.useCaches = false
            conexion.setRequestProperty("Accept-Encoding", "gzip")
            etiqueta?.let { conexion.setRequestProperty("If-None-Match", it) }
            val codigo = conexion.responseCode
            if (codigo == HttpURLConnection.HTTP_NOT_MODIFIED && etiqueta != null) return null
            check(codigo == 200) { "El servidor respondió $codigo" }
            val flujo = if (conexion.contentEncoding == "gzip") GZIPInputStream(conexion.inputStream) else conexion.inputStream
            return flujo.bufferedReader().use { it.readText() } to conexion.getHeaderField("ETag")
        } finally {
            conexion.disconnect()
        }
    }
}
