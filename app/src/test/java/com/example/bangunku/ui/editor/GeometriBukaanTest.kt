package com.example.bangunku.ui.editor

import com.example.bangunku.data.DindingEntity
import com.example.bangunku.data.JendelaEntity
import com.example.bangunku.data.PintuEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GeometriBukaanTest {

    private val H = DindingEntity(id = 1L, denahId = 1L, x1 = 0.0, y1 = 0.0, x2 = 4.0, y2 = 0.0)
    private val V = DindingEntity(id = 2L, denahId = 1L, x1 = 2.0, y1 = 0.0, x2 = 2.0, y2 = 3.0)

    @Test
    fun testTitikDanSegmenBukaan() {
        val t1 = GeometriBukaan.titikBukaan(H, 1.0)
        assertEquals(1.0, t1.first, 1e-6)
        assertEquals(0.0, t1.second, 1e-6)

        val t2 = GeometriBukaan.titikBukaan(V, 1.5)
        assertEquals(2.0, t2.first, 1e-6)
        assertEquals(1.5, t2.second, 1e-6)

        val s1 = GeometriBukaan.segmenBukaan(H, 2.0, 0.9)
        assertEquals(1.55, s1.first.first, 1e-6)
        assertEquals(0.0, s1.first.second, 1e-6)
        assertEquals(2.45, s1.second.first, 1e-6)
        assertEquals(0.0, s1.second.second, 1e-6)

        val s2 = GeometriBukaan.segmenBukaan(V, 1.5, 1.2)
        assertEquals(2.0, s2.first.first, 1e-6)
        assertEquals(0.9, s2.first.second, 1e-6)
        assertEquals(2.0, s2.second.first, 1e-6)
        assertEquals(2.1, s2.second.second, 1e-6)
    }

    @Test
    fun testCariBukaanTerdekatKasusDasar() {
        val pintuList = listOf(
            PintuEntity(id = 10L, denahId = 1L, dindingId = 1L, posisi = 2.0, lebar = 0.9, tinggi = 2.1)
        )
        val jendelaList = listOf(
            JendelaEntity(id = 20L, denahId = 1L, dindingId = 1L, posisi = 3.2, lebar = 1.0, tinggi = 1.0)
        )

        val res1 = GeometriBukaan.cariBukaanTerdekat(2.0, 0.1, listOf(H), pintuList, jendelaList, 0.3)
        assertEquals(BukaanTerpilih(JenisBukaan.PINTU, 10L), res1)

        val res2 = GeometriBukaan.cariBukaanTerdekat(3.2, 0.0, listOf(H), pintuList, jendelaList, 0.3)
        assertEquals(BukaanTerpilih(JenisBukaan.JENDELA, 20L), res2)

        val res3 = GeometriBukaan.cariBukaanTerdekat(2.6, 0.0, listOf(H), pintuList, jendelaList, 0.3)
        assertEquals(BukaanTerpilih(JenisBukaan.JENDELA, 20L), res3)

        val res4 = GeometriBukaan.cariBukaanTerdekat(2.0, 0.5, listOf(H), pintuList, jendelaList, 0.3)
        assertNull(res4)

        val res5 = GeometriBukaan.cariBukaanTerdekat(0.2, 0.0, listOf(H), pintuList, jendelaList, 0.3)
        assertNull(res5)
    }

    @Test
    fun testCariBukaanTerdekatEdgeCases() {
        assertNull(GeometriBukaan.cariBukaanTerdekat(2.0, 0.1, listOf(H), emptyList(), emptyList(), 0.3))

        val pintuInvalid = listOf(
            PintuEntity(id = 99L, denahId = 1L, dindingId = 99L, posisi = 2.0, lebar = 0.9, tinggi = 2.1)
        )
        assertNull(GeometriBukaan.cariBukaanTerdekat(2.0, 0.1, listOf(H), pintuInvalid, emptyList(), 0.3))
    }
}
