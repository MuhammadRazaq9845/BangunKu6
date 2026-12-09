package com.example.bangunku.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class DataAwalTest {

    @Test
    fun material_14butir_danNamaUnikPerKomponen() {
        assertEquals(14, DataAwal.MATERIAL_AWAL.size)
        JenisKomponen.entries.forEach { k ->
            val daftar = DataAwal.MATERIAL_AWAL.filter { it.komponen == k }
            if (k == JenisKomponen.JENDELA) {
                assertEquals(2, daftar.size)
            } else {
                assertEquals(3, daftar.size)
            }
            assertEquals(daftar.size, daftar.map { it.nama }.distinct().size)
        }
    }

    @Test
    fun satuan_m2AtauUnit() {
        DataAwal.MATERIAL_AWAL.forEach {
            val diharapkan = if (it.komponen == JenisKomponen.PINTU || it.komponen == JenisKomponen.JENDELA) {
                SatuanHarga.UNIT
            } else {
                SatuanHarga.M2
            }
            assertEquals(it.nama, diharapkan, it.satuan)
        }
    }

    @Test
    fun luasRuangan_samaDenganLuasM2() {
        assertEquals(3, DataAwal.TEMPLATE_AWAL.size)
        DataAwal.TEMPLATE_AWAL.forEach { t ->
            DataAwal.periksaLuas(t)
            val lebarBangunan = t.ruangan.maxOf { it.x + it.panjang }
            val tinggiBangunan = t.ruangan.maxOf { it.y + it.lebar }
            assertTrue(abs(lebarBangunan * tinggiBangunan - t.luasM2) < 1e-9)
        }
    }

    @Test
    fun dinding_tanpaDuplikat_danJumlahSesuai() {
        val jumlahDiharapkan = mapOf("Tipe 36" to 15, "Tipe 45" to 16, "Tipe 60" to 22)
        DataAwal.TEMPLATE_AWAL.forEach { t ->
            val dinding = DataAwal.bentukDinding(t.ruangan)
            assertEquals(t.nama, jumlahDiharapkan[t.nama], dinding.size)
            assertEquals("Ada dinding duplikat di ${t.nama}", dinding.size, dinding.distinct().size)
            dinding.forEach { assertTrue(it.panjang > 0) }
        }
    }

    @Test
    fun jumlahPintuDanJendela_setelahTumpangTindihDibuang() {
        val pintu = mapOf("Tipe 36" to 5, "Tipe 45" to 5, "Tipe 60" to 6)
        val jendela = mapOf("Tipe 36" to 4, "Tipe 45" to 4, "Tipe 60" to 5)
        DataAwal.TEMPLATE_AWAL.forEach { t ->
            val rencana = DataAwal.rencanakan(t)
            assertEquals(t.nama, pintu[t.nama], rencana.pintu.size)
            assertEquals(t.nama, jendela[t.nama], rencana.jendela.size)
        }
    }
}
