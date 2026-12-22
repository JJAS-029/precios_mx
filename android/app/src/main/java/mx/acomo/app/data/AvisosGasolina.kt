package mx.acomo.app.data

import kotlinx.serialization.Serializable

/** Cuánto tiene que bajar el litro en una gasolinera favorita para avisar (40 L × 25 ¢ = $10 por tanque). */
const val BAJA_MINIMA_LITRO = 0.25

/**
 * Precio de referencia de una gasolinera favorita para los avisos: el último precio avisado, o el más alto visto
 * desde entonces. Así, una bajada poco a poco (10 ¢ diarios) también avisa cuando ya suma [BAJA_MINIMA_LITRO].
 */
@Serializable
data class PrecioReferencia(val precio: Double, val fecha: String = "")

data class BajadaGasolina(val nombre: String, val antes: Double, val ahora: Double, val fechaAntes: String) {
    val baja: Double get() = antes - ahora
}

/**
 * Compara los precios de hoy de las gasolineras favoritas contra su referencia.
 * Devuelve las que bajaron y las referencias nuevas (solo de las favoritas que siguen en los datos).
 */
fun revisarGasolineras(
    favoritas: Map<String, String>,
    referencias: Map<String, PrecioReferencia>,
    datos: DatosGasolina,
    tipo: Combustible,
    hoy: String,
): Pair<List<BajadaGasolina>, Map<String, PrecioReferencia>> {
    val bajadas = mutableListOf<BajadaGasolina>()
    val nuevas = mutableMapOf<String, PrecioReferencia>()
    val porId = datos.estaciones.associateBy { it.i.toString() }
    favoritas.forEach { (id, nombre) ->
        val ahora = porId[id]?.let(tipo::precio)
        val ref = referencias[id]
        when {
            // Sin precio hoy (cerrada o sin ese combustible): se conserva la referencia.
            ahora == null -> ref?.let { nuevas[id] = it }
            // Primera vez: solo se toma la referencia.
            ref == null -> nuevas[id] = PrecioReferencia(ahora, hoy)
            ahora <= ref.precio - BAJA_MINIMA_LITRO + 1e-9 -> {
                bajadas += BajadaGasolina(porId[id]?.n ?: nombre, ref.precio, ahora, ref.fecha)
                nuevas[id] = PrecioReferencia(ahora, hoy)
            }
            ahora > ref.precio -> nuevas[id] = PrecioReferencia(ahora, hoy)
            else -> nuevas[id] = ref
        }
    }
    return bajadas.sortedByDescending { it.baja } to nuevas
}

/** Referencias de hoy para todas las favoritas (al elegir otro combustible o marcar una favorita nueva). */
fun referenciasDeHoy(
    favoritas: Set<String>,
    anteriores: Map<String, PrecioReferencia>,
    datos: DatosGasolina,
    tipo: Combustible,
    hoy: String,
    reiniciar: Boolean = false,
): Map<String, PrecioReferencia> {
    val porId = datos.estaciones.associateBy { it.i.toString() }
    return favoritas.mapNotNull { id ->
        val previa = anteriores[id]?.takeIf { !reiniciar }
        val ahora = porId[id]?.let(tipo::precio)
        (previa ?: ahora?.let { PrecioReferencia(it, hoy) })?.let { id to it }
    }.toMap()
}

/** Título y líneas de la notificación: "Bajó la Magna en Hidrosina Plus" / "$23.10 → $22.80 por litro". */
fun textoAvisoGasolina(b: List<BajadaGasolina>, tipo: Combustible): Pair<String, List<String>> {
    val lineas = b.map { "${it.nombre}: ${pesos(it.antes)} → ${pesos(it.ahora)} por litro (${pesos(it.baja)} menos)" }
    val titulo = if (b.size == 1) "Bajó la ${tipo.nombre} en ${b[0].nombre}"
    else "Bajó la ${tipo.nombre} en ${b.size} de tus gasolineras"
    return titulo to lineas
}
