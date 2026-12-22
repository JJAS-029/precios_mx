package mx.acomo.app

import mx.acomo.app.data.ArticuloMandado
import mx.acomo.app.data.Combustible
import mx.acomo.app.data.DatosGasolina
import mx.acomo.app.data.Estacion
import mx.acomo.app.data.PrecioReferencia
import mx.acomo.app.data.PrecioSemana
import mx.acomo.app.data.Producto
import mx.acomo.app.data.flechaCambio
import mx.acomo.app.data.hablaWidget
import mx.acomo.app.data.mandadoTexto
import mx.acomo.app.data.presupuesto
import mx.acomo.app.data.productosWidget
import mx.acomo.app.data.referenciasDeHoy
import mx.acomo.app.data.resumen
import mx.acomo.app.data.revisarGasolineras
import mx.acomo.app.data.textoAvisoGasolina
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Avisos de gasolina, widget y mandado para compartir. */
class IdeasTest {

    private fun datos(vararg precios: Pair<Int, Double?>) = DatosGasolina(
        estaciones = precios.map { (i, r) -> Estacion(i, 19.3, -99.6, "Gas $i", r = r, p = 25.0) },
    )
    private val favs = mapOf("1" to "Gas 1", "2" to "Gas 2")

    @Test fun primeraVezSoloTomaReferencia() {
        val (b, refs) = revisarGasolineras(favs, emptyMap(), datos(1 to 23.0, 2 to 24.0), Combustible.MAGNA, "2026-12-21")
        assertTrue(b.isEmpty())
        assertEquals(23.0, refs["1"]!!.precio, 0.0)
        assertEquals(24.0, refs["2"]!!.precio, 0.0)
    }

    @Test fun avisaSiBaja25CentavosOMas() {
        val refs = mapOf("1" to PrecioReferencia(23.0, "2026-12-18"), "2" to PrecioReferencia(24.0, "2026-12-18"))
        val (b, nuevas) = revisarGasolineras(favs, refs, datos(1 to 22.75, 2 to 23.90), Combustible.MAGNA, "2026-12-21")
        assertEquals(1, b.size)
        assertEquals("Gas 1", b[0].nombre)
        assertEquals(0.25, b[0].baja, 1e-9)
        // La que bajó toma el precio nuevo; la que bajó poco conserva su referencia (se acumula).
        assertEquals(22.75, nuevas["1"]!!.precio, 0.0)
        assertEquals(24.0, nuevas["2"]!!.precio, 0.0)
        val (titulo, lineas) = textoAvisoGasolina(b, Combustible.MAGNA)
        assertEquals("Bajó la Magna en Gas 1", titulo)
        assertEquals("Gas 1: $23.00 → $22.75 por litro ($0.25 menos)", lineas[0])
    }

    @Test fun bajadaPocoAPocoTambienAvisa() {
        var refs = mapOf("1" to PrecioReferencia(23.0))
        val uno = mapOf("1" to "Gas 1")
        var avisos = 0
        listOf(22.9, 22.8, 22.7).forEach { precio ->
            val (b, n) = revisarGasolineras(uno, refs, datos(1 to precio), Combustible.MAGNA, "x")
            avisos += b.size
            refs = n
        }
        assertEquals(1, avisos)
        assertEquals(22.7, refs["1"]!!.precio, 0.0)
    }

    @Test fun siSubeLaReferenciaSubeYSinPrecioSeConserva() {
        val refs = mapOf("1" to PrecioReferencia(23.0), "2" to PrecioReferencia(24.0))
        val (b, nuevas) = revisarGasolineras(favs, refs, datos(1 to 23.5, 2 to null), Combustible.MAGNA, "x")
        assertTrue(b.isEmpty())
        assertEquals(23.5, nuevas["1"]!!.precio, 0.0)
        assertEquals(24.0, nuevas["2"]!!.precio, 0.0)
        // Otro combustible: se reinician con los precios de hoy.
        val premium = referenciasDeHoy(setOf("1", "2"), nuevas, datos(1 to 23.5, 2 to null), Combustible.PREMIUM, "x", reiniciar = true)
        assertEquals(25.0, premium["2"]!!.precio, 0.0)
    }

    private fun prod(id: String, nombre: String, base: Double, actual: Double) = Producto(
        id = id, nombre = nombre, calidad = "Primera", categoria = "Hortalizas",
        semanas = listOf(PrecioSemana("2026-W45", null, null, base, 5), PrecioSemana("2026-W46", null, null, actual, 5)),
    )

    @Test fun widgetPrimeroFavoritosYLuegoBaratos() {
        val a = prod("a", "Tomate Saladette", 30.0, 33.0)
        val b = prod("b", "Cebolla Blanca", 20.0, 10.0)
        val c = prod("c", "Papa Alpha", 20.0, 19.0)
        val d = prod("d", "Zanahoria Mediana", 20.0, 20.0)
        val filas = productosWidget(listOf(a, b, c, d), favoritos = listOf("d"), seguidos = listOf("no-hay"), mandado = listOf("d", "a"))
        assertEquals(listOf("d", "a", "b"), filas.map { it.id })
        assertEquals(49.5, filas[1].justoKg, 1e-9) // 33 × 1.5
        assertEquals("▲ 10%", flechaCambio(filas[1].cambio))
        assertEquals("▼ 50%", flechaCambio(filas[2].cambio))
        assertEquals("", flechaCambio(0.4))
        assertEquals("Jitomate saladette, hasta 50 pesos el kilo, subió 10% esta semana", hablaWidget(filas[1]))
        // Mismo redondeo que lo que se ve ("hasta $53"): 52.5 → 53.
        assertEquals("X, hasta 53 pesos el kilo", hablaWidget(filas[1].copy(nombre = "X", justoKg = 52.5, cambio = null)))
    }

    @Test fun mandadoCompartidoDiceHastaPorKilo() {
        val a = prod("a", "Tomate Saladette", 30.0, 20.0)
        val p = presupuesto(listOf(ArticuloMandado("a", "Jitomate", 2.0)), listOf(a))
        val texto = mandadoTexto(p, "Toluca")
        assertTrue(texto, texto.contains("• 2 kg Jitomate saladette: hasta $30/kg (≈ $60)"))
        assertTrue(texto.contains("Total aproximado: $60"))
    }

    @Test fun semanaPasadaSoloSiEsLaAnterior() {
        // Dato anterior de hace 23 semanas: no hay "contra la semana pasada" y el promedio usa solo las recientes.
        val viejo = Producto(
            id = "m", nombre = "Mango Indio", calidad = "", categoria = "Frutas",
            semanas = listOf(PrecioSemana("2026-W26", null, null, 10.0, 5), PrecioSemana("2026-W49", null, null, 36.7, 5)),
        )
        val r = viejo.resumen()!!
        assertEquals(null, r.cambioSemanal)
        assertEquals(36.7, r.promedio8, 1e-9)
        // Semanas seguidas, aunque crucen de año: sí compara.
        val seguido = viejo.copy(semanas = listOf(PrecioSemana("2025-W52", null, null, 10.0, 5), PrecioSemana("2026-W01", null, null, 11.0, 5)))
        assertEquals(10.0, seguido.resumen()!!.cambioSemanal!!, 1e-9)
    }
}
