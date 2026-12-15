package com.example.bangunku.ui.editor

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ValidasiDindingTest {

    @Test
    fun parseTebalMeter_sesuaiKriteria() {
        assertEquals(0.15, ValidasiDinding.parseTebalMeter("15")!!, 1e-6)
        assertEquals(0.155, ValidasiDinding.parseTebalMeter("15,5")!!, 1e-6)
        assertEquals(0.01, ValidasiDinding.parseTebalMeter("1")!!, 1e-6)
        assertEquals(0.5, ValidasiDinding.parseTebalMeter("50")!!, 1e-6)
        assertNull(ValidasiDinding.parseTebalMeter("0"))
        assertNull(ValidasiDinding.parseTebalMeter("51"))
        assertNull(ValidasiDinding.parseTebalMeter("abc"))
        assertNull(ValidasiDinding.parseTebalMeter("NaN"))
    }

    @Test
    fun parseTinggiMeter_sesuaiKriteria() {
        assertEquals(3.0, ValidasiDinding.parseTinggiMeter("3")!!, 1e-6)
        assertEquals(1.0, ValidasiDinding.parseTinggiMeter("1")!!, 1e-6)
        assertEquals(10.0, ValidasiDinding.parseTinggiMeter("10")!!, 1e-6)
        assertNull(ValidasiDinding.parseTinggiMeter("0.5"))
        assertNull(ValidasiDinding.parseTinggiMeter("10.01"))
        assertNull(ValidasiDinding.parseTinggiMeter("NaN"))
    }
}
