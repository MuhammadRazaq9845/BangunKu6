package com.example.bangunku.ui.estimasi

import com.example.bangunku.domain.HasilEstimasi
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
}
