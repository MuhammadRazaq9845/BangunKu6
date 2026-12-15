package com.example.bangunku.ui.editor

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidasiBukaanTest {

    @Test
    fun parseUkuran_sesuaiKriteria() {
        assertEquals(0.9, ValidasiBukaan.parseUkuran("0.9")!!, 1e-6)
        assertEquals(1.2, ValidasiBukaan.parseUkuran("1,2")!!, 1e-6)
        assertEquals(1.5, ValidasiBukaan.parseUkuran(" 1.5 ")!!, 1e-6)
        assertEquals(2.35, ValidasiBukaan.parseUkuran("2.345")!!, 1e-6)
        assertNull(ValidasiBukaan.parseUkuran("0"))
        assertNull(ValidasiBukaan.parseUkuran("-1"))
        assertNull(ValidasiBukaan.parseUkuran("abc"))
        assertNull(ValidasiBukaan.parseUkuran("NaN"))
        assertNull(ValidasiBukaan.parseUkuran("Infinity"))
        assertNull(ValidasiBukaan.parseUkuran("0.004"))
    }

    @Test
    fun periksa_sesuaiKriteria() {
        val p1 = ValidasiBukaan.periksa(0.9, 2.1, 2.0, 4.0, 3.0, emptyList())
        assertTrue(p1.valid)

        val p2 = ValidasiBukaan.periksa(4.5, 2.1, 2.0, 4.0, 3.0, emptyList())
        assertNotNull(p2.lebarError)

        val p3 = ValidasiBukaan.periksa(0.9, 3.5, 2.0, 4.0, 3.0, emptyList())
        assertNotNull(p3.tinggiError)

        val p4 = ValidasiBukaan.periksa(0.9, 2.1, 0.3, 4.0, 3.0, emptyList())
        assertEquals("Bukaan keluar dari dinding", p4.posisiError)

        val p5 = ValidasiBukaan.periksa(0.9, 2.1, 3.8, 4.0, 3.0, emptyList())
        assertEquals("Bukaan keluar dari dinding", p5.posisiError)

        val p6 = ValidasiBukaan.periksa(0.9, 2.1, 0.45, 4.0, 3.0, emptyList())
        assertTrue(p6.valid)

        val p7 = ValidasiBukaan.periksa(0.9, 2.1, 2.5, 4.0, 3.0, listOf(2.0 to 0.9))
        assertEquals("Bertabrakan dengan bukaan lain", p7.posisiError)

        val p8 = ValidasiBukaan.periksa(0.9, 2.1, 2.9, 4.0, 3.0, listOf(2.0 to 0.9))
        assertTrue(p8.valid)

        val p9 = ValidasiBukaan.periksa(null, 0.0, null, 4.0, 3.0, emptyList())
        assertEquals("Lebar harus lebih dari 0", p9.lebarError)
        assertEquals("Tinggi harus lebih dari 0", p9.tinggiError)
        assertEquals("Posisi tidak valid", p9.posisiError)
    }

    @Test
    fun cariPosisiKosong_sesuaiKriteria() {
        assertEquals(2.0, ValidasiBukaan.cariPosisiKosong(4.0, 0.9, emptyList())!!, 1e-6)
        assertEquals(1.1, ValidasiBukaan.cariPosisiKosong(4.0, 0.9, listOf(2.0 to 0.9))!!, 1e-6)
        assertNull(ValidasiBukaan.cariPosisiKosong(0.8, 0.9, emptyList()))
        assertNull(ValidasiBukaan.cariPosisiKosong(1.0, 0.9, listOf(0.5 to 0.9)))
    }
}
