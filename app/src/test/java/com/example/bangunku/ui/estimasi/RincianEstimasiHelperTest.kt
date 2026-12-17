package com.example.bangunku.ui.estimasi

import com.example.bangunku.domain.Denah
import com.example.bangunku.domain.Dinding
import com.example.bangunku.domain.HasilEstimasi
import com.example.bangunku.domain.Jendela
import com.example.bangunku.domain.Pintu
import com.example.bangunku.domain.Ruangan
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RincianEstimasiHelperTest {

    @Test
    fun anggaranLebihBesarDariTotal_sisaPositifTidakMelebihi() {
        val hasil = hitungRingkasanAnggaran(anggaran = 20_000_000L, totalBiaya = 16_654_835L)
        assertEquals(3_345_165L, hasil.selisih)
        assertFalse(hasil.melebihi)
    }

    @Test
    fun anggaranSamaDenganTotal_selisihNolTidakMelebihi() {
        val hasil = hitungRingkasanAnggaran(anggaran = 15_000_000L, totalBiaya = 15_000_000L)
        assertEquals(0L, hasil.selisih)
        assertFalse(hasil.melebihi)
    }

    @Test
    fun anggaranLebihKecilDariTotal_selisihNegatifDanMelebihi() {
        val hasil = hitungRingkasanAnggaran(anggaran = 10_000_000L, totalBiaya = 12_500_000L)
        assertEquals(-2_500_000L, hasil.selisih)
        assertTrue(hasil.melebihi)
    }

    @Test
    fun biayaCadangan_selisihTotalDanSubtotal() {
        val hasil = HasilEstimasi(
            rincian = emptyList(),
            subtotal = 15_861_748L,
            faktorCadangan = 0.05,
            totalBiaya = 16_654_835L,
        )
        assertEquals(793_087L, biayaCadangan(hasil))
        assertEquals(hasil.totalBiaya, hasil.subtotal + biayaCadangan(hasil))
    }

    @Test
    fun hitungDetailPerhitungan_ruangan4x3DenganSatuPintuDanSatuJendela() {
        val denah = Denah(
            ruangan = listOf(Ruangan(1, "Kamar", 0.0, 0.0, 4.0, 3.0)),
            dinding = listOf(Dinding(1, 0.0, 0.0, 4.0, 0.0, 0.15, 3.0)),
            pintu = listOf(Pintu(1, 1, 1.0, 0.9, 2.1)),
            jendela = listOf(Jendela(1, 1, 3.0, 1.2, 1.0)),
            sudutAtap = 30.0,
        )

        val detail = hitungDetailPerhitungan(denah)

        assertEquals(12.0, detail.luasDindingKotor, 1e-6)
        assertEquals(1.89, detail.luasBukaanPintu, 1e-6)
        assertEquals(1.20, detail.luasBukaanJendela, 1e-6)
        assertEquals(8.91, detail.luasDindingBersih, 1e-6)
        assertEquals(1, detail.jumlahPintu)
        assertEquals(1, detail.jumlahJendela)
        assertEquals(1, detail.jumlahRuangan)
        assertEquals(12.0, detail.luasLantai, 1e-6)
        assertEquals(13.8564, detail.luasAtap, 1e-3)
    }
}
