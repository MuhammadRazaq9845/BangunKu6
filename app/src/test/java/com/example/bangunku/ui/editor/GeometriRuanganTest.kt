package com.example.bangunku.ui.editor

import com.example.bangunku.data.DataAwal
import com.example.bangunku.domain.Ruangan
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GeometriRuanganTest {

    @Test
    fun test1_sisiMenempel_bukanTumpangTindih() {
        val a = Ruangan(1, "R1", 0.0, 0.0, 4.0, 3.0)
        val b = Ruangan(2, "R2", 4.0, 0.0, 2.0, 3.0)
        assertFalse(GeometriRuangan.tumpangTindih(a, b))
    }

    @Test
    fun test2_irisanNyata_terdeteksiTumpangTindih() {
        val a = Ruangan(1, "R1", 0.0, 0.0, 4.0, 3.0)
        val b = Ruangan(2, "R2", 3.5, 0.5, 2.0, 3.0)
        assertTrue(GeometriRuangan.tumpangTindih(a, b))
    }

    @Test
    fun test3_tempatKosong_padaTipe36_danSatuRuanganBaru() {
        val tipe36Awal = DataAwal.TEMPLATE_AWAL.first { it.nama == "Tipe 36" }
        val ruanganTipe36 = tipe36Awal.ruangan.mapIndexed { index, r ->
            Ruangan(index + 1L, r.nama, r.x, r.y, r.panjang, r.lebar)
        }

        val (xKosong, yKosong) = GeometriRuangan.cariTempatKosong(ruanganTipe36, 3.0, 3.0)
        val kandidatBaru = Ruangan(99L, "Baru", xKosong, yKosong, 3.0, 3.0)
        assertTrue(ruanganTipe36.none { GeometriRuangan.tumpangTindih(kandidatBaru, it) })
    }

    @Test
    fun test4_jarakKeKiri_menghitungCelahSebelahKiri() {
        val r1 = Ruangan(1, "Kiri", 0.0, 0.0, 4.0, 3.0)
        val r2 = Ruangan(2, "Kanan", 5.0, 0.0, 3.0, 3.0)

        val jarak = GeometriRuangan.jarakKeKiri(r2, listOf(r1, r2))
        assertNotNull(jarak)
        assertEquals(1.0, jarak!!, 1e-9)
    }

    @Test
    fun test5_regresiGeserKeJarak_tipe45_kamarTidur2() {
        val tipe45Awal = DataAwal.TEMPLATE_AWAL.first { it.nama == "Tipe 45" }
        val ruanganTipe45 = tipe45Awal.ruangan.mapIndexed { index, r ->
            Ruangan(index + 1L, r.nama, r.x, r.y, r.panjang, r.lebar)
        }
        val kamarTidur2 = ruanganTipe45.first { it.nama == "Kamar Tidur 2" }

        val xBaru = GeometriRuangan.geserKeJarak(kamarTidur2, ruanganTipe45, 0.5)
        assertEquals(3.5, xBaru, 1e-9)
    }

    @Test
    fun test6_parseMeter_desimalDanNol() {
        assertEquals(3.25, GeometriRuangan.parseMeter("3,25")!!, 1e-9)
        assertEquals(1.5, GeometriRuangan.parseMeter("1,5")!!, 1e-9)
        assertEquals(0.0, GeometriRuangan.parseMeter("0", izinkanNol = true)!!, 1e-9)
        assertEquals(0.0, GeometriRuangan.parseMeter("0,00", izinkanNol = true)!!, 1e-9)
        assertNull(GeometriRuangan.parseMeter("-1", izinkanNol = true))
        assertNull(GeometriRuangan.parseMeter("0"))
        assertNull(GeometriRuangan.parseMeter("abc"))
    }

    @Test
    fun test7_snapPerSatuDesimalUntukSeret() {
        assertEquals(1.2, GeometriRuangan.snap(1.234, 0.1), 1e-9)
        assertEquals(3.5, GeometriRuangan.snap(3.48, 0.1), 1e-9)
    }
}
