package mx.acomo.app.data

import kotlinx.serialization.Serializable

/** data/indice.json: mercados disponibles, catálogo y último precio por producto y mercado. */
@Serializable
data class Indice(
    val version: Int,
    val generado: String,
    val fuente: String = "",
    val unidad: String = "MXN/kg",
    val ultimaSemana: String = "",
    val mercados: List<Mercado>,
    val productos: List<InfoProducto> = emptyList(),
    /** id de producto -> (id de mercado -> precio frecuente de su última semana). */
    val ultimos: Map<String, Map<String, Double>> = emptyMap(),
    /** id de producto -> (id de mercado -> "pz") para los que el SNIIM da precio por pieza; el resto es por kilo. */
    val unidades: Map<String, Map<String, String>> = emptyMap(),
    /** id de producto -> centrales cuyo precio parece un error de captura (muy lejos del resto). */
    val dudosos: Map<String, List<String>> = emptyMap(),
)

/** "kg" o "pz": en qué unidad da el SNIIM el precio de un producto en una central. */
fun Indice.unidad(productoId: String, mercadoId: String): String = unidades[productoId]?.get(mercadoId) ?: "kg"

fun Indice.esDudoso(productoId: String, mercadoId: String): Boolean = dudosos[productoId]?.contains(mercadoId) == true

/**
 * Precios de un producto en las centrales, solo los comparables con [unidad] y sin los dudosos:
 * un nopal por pieza ($2) no se compara con uno por kilo ($24).
 */
fun Indice.preciosComparables(productoId: String, unidad: String): Map<String, Double> =
    ultimos[productoId].orEmpty().filterKeys { this.unidad(productoId, it) == unidad && !esDudoso(productoId, it) }

@Serializable
data class Mercado(
    val id: String,
    /** "Central de Abasto", "Mercado de Abasto Estrella"... */
    val nombre: String,
    val ciudad: String,
    val estado: String,
    val lat: Double,
    val lon: Double,
    val ultimaSemana: String = "",
    /** Fecha (AAAA-MM-DD) del dato más reciente que publicó el SNIIM para este mercado. */
    val ultimaFecha: String = "",
    val productos: Int = 0,
)

@Serializable
data class InfoProducto(
    val id: String,
    val nombre: String,
    val calidad: String,
    val categoria: String,
)

/** data/mercados/<id>.json: historial semanal de un mercado. */
@Serializable
data class DatosMercado(
    val version: Int,
    val mercado: String,
    val generado: String,
    /** Fecha (AAAA-MM-DD) del dato más reciente que publicó el SNIIM. */
    val ultimaFecha: String = "",
    val unidad: String = "MXN/kg",
    /** Semanas ISO ordenadas, p. ej. "2026-W46". */
    val semanas: List<String>,
    val productos: List<Producto>,
)

@Serializable
data class Producto(
    val id: String,
    val nombre: String,
    val calidad: String,
    val categoria: String,
    /**
     * "kg" o "pz". El SNIIM da por pieza lo que se vende por ciento, docena o caja de N piezas (nopal, lechuga,
     * coliflor, piña... en algunas centrales): ahí el precio es de UNA pieza, no de un kilo.
     */
    val unidad: String = "kg",
    /** Precio que la central reporta así semana tras semana, pero muy lejos del resto: casi seguro un error de captura. */
    val dudoso: Boolean = false,
    val semanas: List<PrecioSemana>,
)

val Producto.porPieza: Boolean get() = unidad == "pz"

/** "/kg" o "/pza". */
val Producto.sufijo: String get() = if (porPieza) "/pza" else "/kg"

/** "el kilo" o "la pieza": "$25 el kilo". */
val Producto.elUnidad: String get() = if (porPieza) "la pieza" else "el kilo"

/** "por kilo" o "por pieza". */
val Producto.porUnidad: String get() = if (porPieza) "por pieza" else "por kilo"

@Serializable
data class PrecioSemana(
    val semana: String,
    val min: Double? = null,
    val max: Double? = null,
    /** Precio más frecuente (mediana de la semana), en pesos por kg (o por pieza si el producto es por pieza). */
    val frec: Double,
    val dias: Int = 0,
)
