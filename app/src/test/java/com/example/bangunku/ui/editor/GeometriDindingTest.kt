package com.example.bangunku.ui.editor

import com.example.bangunku.data.DindingEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GeometriDindingTest {

    private val dinding1 = DindingEntity(id = 1L, denahId = 1L, x1 = 0.0, y1 = 0.0, x2 = 4.0, y2 = 0.0)
    private val dinding2 = DindingEntity(id = 2L, denahId = 1L, x1 = 0.0, y1 = 0.3, x2 = 4.0, y2 = 0.3)
    private val dindingNol = DindingEntity(id = 3L, denahId = 1L, x1 = 2.0, y1 = 2.0, x2 = 2.0, y2 = 2.0)

    @Test
    fun tepatDiDinding_mengembalikanId() {
        val id = GeometriDinding.cariDindingTerdekat(2.0, 0.0, listOf(dinding1), 0.3)
        assertEquals(1L, id)
    }

    @Test
    fun dalamToleransi_mengembalikanId() {
        val id = GeometriDinding.cariDindingTerdekat(2.0, 0.2, listOf(dinding1), 0.3)
        assertEquals(1L, id)
    }

    @Test
    fun diLuarToleransi_mengembalikanNull() {
        val id = GeometriDinding.cariDindingTerdekat(2.0, 1.0, listOf(dinding1), 0.3)
        assertNull(id)
    }

    @Test
    fun duaDindingBerdekatan_mengembalikanYangTerdekat() {
        val id = GeometriDinding.cariDindingTerdekat(2.0, 0.25, listOf(dinding1, dinding2), 0.3)
        assertEquals(2L, id)
    }

    @Test
    fun melewatiUjungSegmen_diLuarToleransi_mengembalikanNull() {
        val id = GeometriDinding.cariDindingTerdekat(4.5, 0.0, listOf(dinding1), 0.3)
        assertNull(id)
    }

    @Test
    fun daftarKosongAtaudindingPanjangNol_mengembalikanNull() {
        assertNull(GeometriDinding.cariDindingTerdekat(2.0, 0.0, emptyList(), 0.3))
        assertNull(GeometriDinding.cariDindingTerdekat(2.0, 2.0, listOf(dindingNol), 0.3))
    }
}
