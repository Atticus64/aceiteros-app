package com.example.aceiterosready.presentation.common

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FechasTest {
    @Test
    fun sumarDiasCruzaMesYAnio() {
        assertEquals("2027-01-01", sumarDias("2026-12-31", 1))
        assertEquals("2026-02-28", sumarDias("2026-03-01", -1))
        assertEquals("basura", sumarDias("basura", 1))
    }

    @Test
    fun esFechaValidaRechazaFormatosYFechasImposibles() {
        assertTrue(esFechaValida("2026-11-28"))
        assertFalse(esFechaValida("2026-02-30"))
        assertFalse(esFechaValida("28/11/2026"))
        assertFalse(esFechaValida("2026-1-5"))
    }
}
