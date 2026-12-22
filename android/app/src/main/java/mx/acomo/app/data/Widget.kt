package mx.acomo.app.data

import kotlin.math.roundToInt

/** Un renglón del widget: "🍅 Jitomate · ▼ 12% · hasta $25/kg". */
data class FilaWidget(
    val id: String,
    val emoji: String,
    val nombre: String,
    /** Lo justo por kilo (o por pieza) en mercado o tianguis (mayoreo × factor de menudeo). */
    val justoKg: Double,
    /** Variación % contra la semana anterior (null si no hay). */
    val cambio: Double?,
    val porPieza: Boolean = false,
)

/**
 * Qué productos muestra el widget: primero los favoritos, luego los que tienen aviso, luego los del mandado y,
 * si faltan, los más baratos de la semana (para que nunca salga vacío). Solo con precio en la central elegida.
 */
fun productosWidget(
    productos: List<Producto>,
    favoritos: Collection<String>,
    seguidos: Collection<String>,
    mandado: Collection<String>,
    n: Int = 3,
): List<FilaWidget> {
    val conResumen = productos.filterNot { it.dudoso }.mapNotNull { p -> p.resumen()?.let { p to it } }
    val porId = conResumen.associateBy { it.first.id }
    val baratos = conResumen.sortedBy { it.second.vsPromedio }.map { it.first.id }
    return (favoritos + seguidos + mandado + baratos).asSequence()
        .distinct()
        .mapNotNull { porId[it] }
        .take(n)
        .map { (p, r) -> FilaWidget(p.id, p.emoji, p.nombreVisible, r.actual.frec * factorMenudeo(p.categoria), r.cambioSemanal, p.porPieza) }
        .toList()
}

/** "▼ 12%", "▲ 5%" o "" (sin cambio de al menos 1%). */
fun flechaCambio(cambio: Double?): String {
    val c = cambio?.let { it.roundToInt() } ?: return ""
    return when {
        c <= -1 -> "▼ ${-c}%"
        c >= 1 -> "▲ $c%"
        else -> ""
    }
}

/** Lo que lee TalkBack de un renglón: "Jitomate, hasta 25 pesos el kilo, bajó 12% esta semana". */
fun hablaWidget(f: FilaWidget): String {
    val c = f.cambio?.let { it.roundToInt() } ?: 0
    val cambio = when {
        c <= -1 -> ", bajó ${-c}% esta semana"
        c >= 1 -> ", subió $c% esta semana"
        else -> ""
    }
    return "${f.nombre}, hasta ${f.justoKg.roundToInt()} pesos ${if (f.porPieza) "la pieza" else "el kilo"}$cambio"
}
