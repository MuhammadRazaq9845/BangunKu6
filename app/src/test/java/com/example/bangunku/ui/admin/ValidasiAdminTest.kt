package com.example.bangunku.ui.admin

import com.example.bangunku.data.JenisKomponen
import com.example.bangunku.data.SatuanHarga
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ValidasiAdminTest {

    @Test
    fun satuanUntuk_sesuaiKomponen() {
        assertEquals(SatuanHarga.M2, ValidasiAdmin.satuanUntuk(JenisKomponen.DINDING))
        assertEquals(SatuanHarga.M2, ValidasiAdmin.satuanUntuk(JenisKomponen.LANTAI))
        assertEquals(SatuanHarga.M2, ValidasiAdmin.satuanUntuk(JenisKomponen.ATAP))
        assertEquals(SatuanHarga.UNIT, ValidasiAdmin.satuanUntuk(JenisKomponen.PINTU))
        assertEquals(SatuanHarga.UNIT, ValidasiAdmin.satuanUntuk(JenisKomponen.JENDELA))
    }

    @Test
    fun validasiNamaMaterial_kosongDanTerlaluPanjangDitolak() {
        assertNotNull(ValidasiAdmin.validasiNamaMaterial(""))
        assertNotNull(ValidasiAdmin.validasiNamaMaterial("   "))
        assertNotNull(ValidasiAdmin.validasiNamaMaterial("a".repeat(81)))
        assertNull(ValidasiAdmin.validasiNamaMaterial("Bata merah"))
    }

    @Test
    fun validasiHarga_validDenganDanTanpaTitik() {
        assertEquals(63_000L to null, ValidasiAdmin.validasiHarga("63000"))
        assertEquals(1_200_000L to null, ValidasiAdmin.validasiHarga("1.200.000"))
    }

    @Test
    fun validasiHarga_nolDanNegatifDitolak() {
        val nol = ValidasiAdmin.validasiHarga("0")
        assertNull(nol.first)
        assertNotNull(nol.second)

        val negatif = ValidasiAdmin.validasiHarga("-5000")
        assertNull(negatif.first)
        assertNotNull(negatif.second)
    }

    @Test
    fun validasiHarga_kosongDanHurufDitolak() {
        val kosong = ValidasiAdmin.validasiHarga("")
        assertNull(kosong.first)
        assertNotNull(kosong.second)

        val huruf = ValidasiAdmin.validasiHarga("abc")
        assertNull(huruf.first)
        assertNotNull(huruf.second)
    }

    @Test
    fun validasiNamaTemplate_kosongDanTerlaluPanjangDitolak() {
        assertNotNull(ValidasiAdmin.validasiNamaTemplate(""))
        assertNotNull(ValidasiAdmin.validasiNamaTemplate("   "))
        assertNotNull(ValidasiAdmin.validasiNamaTemplate("a".repeat(51)))
        assertNull(ValidasiAdmin.validasiNamaTemplate("Tipe 48"))
    }

    @Test
    fun validasiUkuranTemplate_validKomaDanTitik() {
        val titik = ValidasiAdmin.validasiUkuranTemplate("6.5", "Panjang")
        assertNotNull(titik.first)
        assertEquals(6.5, titik.first!!, 1e-6)
        assertNull(titik.second)

        val koma = ValidasiAdmin.validasiUkuranTemplate("4,25", "Lebar")
        assertNotNull(koma.first)
        assertEquals(4.25, koma.first!!, 1e-6)
        assertNull(koma.second)
    }

    @Test
    fun validasiUkuranTemplate_batasDanInputSalahDitolak() {
        listOf("0", "-2", "31", "", "abc").forEach { input ->
            val hasil = ValidasiAdmin.validasiUkuranTemplate(input, "Panjang")
            assertNull(hasil.first)
            assertNotNull(hasil.second)
        }
    }
}
