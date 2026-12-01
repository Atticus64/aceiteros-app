package com.example.aceiterosready.presentation.ventas

import com.example.aceiterosready.data.model.RefaccionDto
import org.junit.Assert.assertEquals
import org.junit.Test

class NuevaVentaStateTest {
    private val filtro = RefaccionDto(
        id = "r1",
        codigo = "F-1",
        nombre = "Filtro",
        stock = 5,
        precio = 120.5,
        tallerId = "t1",
    )

    private fun state(vararg lineas: LineaBorrador, descuento: String = "", iva: Boolean = false) =
        NuevaVentaState(lineas = lineas.toList(), descuentoText = descuento, conIva = iva)

    @Test
    fun totalesSinIva() {
        val s = state(
            LineaBorrador.Refaccion(1, filtro, 2),
            LineaBorrador.Producto(2, "Aromatizante", 3, 19.99),
            descuento = "10",
        )
        assertEquals(300.97, s.subtotal, 0.001) // 241.00 + 59.97
        assertEquals(10.0, s.descuento, 0.001)
        assertEquals(0.0, s.impuestos, 0.001)
        assertEquals(290.97, s.total, 0.001)
    }

    @Test
    fun ivaSeCalculaSobreSubtotalMenosDescuento() {
        val s = state(LineaBorrador.Producto(1, "Servicio express", 1, 100.0), descuento = "20", iva = true)
        assertEquals(12.8, s.impuestos, 0.001)
        assertEquals(92.8, s.total, 0.001)
    }

    @Test
    fun enCarritoSumaSoloLaMismaRefaccion() {
        val otra = filtro.copy(id = "r2")
        val s = state(
            LineaBorrador.Refaccion(1, filtro, 2),
            LineaBorrador.Refaccion(2, otra, 4),
            LineaBorrador.Refaccion(3, filtro, 1),
        )
        assertEquals(3, s.enCarrito("r1"))
    }
}
