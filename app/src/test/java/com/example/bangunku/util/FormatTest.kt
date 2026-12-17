package com.example.bangunku.util

import com.example.bangunku.data.JenisKomponen
import com.example.bangunku.data.MaterialEntity
import com.example.bangunku.data.SatuanHarga
import org.junit.Assert.assertEquals
import org.junit.Test

class FormatTest {
    @Test
    fun formatRupiah_memakaiTitikSebagaiPemisahRibuan() {
        assertEquals("Rp 1.200.000", formatRupiah(1_200_000))
        assertEquals("Rp 80.000", formatRupiah(80_000))
        assertEquals("Rp 0", formatRupiah(0))
    }

    @Test
    fun formatMeter_tanpaNolTakPerluDanPemisahKoma() {
        assertEquals("3", formatMeter(3.0))
        assertEquals("1,5", formatMeter(1.5))
        assertEquals("3,25", formatMeter(3.25))
        assertEquals("0", formatMeter(0.0))
    }

    @Test
    fun hargaBerformat_menyertakanSatuan() {
        val bataMerah = MaterialEntity(
            nama = "Bata merah 1/2 batu",
            komponen = JenisKomponen.DINDING,
            satuan = SatuanHarga.M2,
            hargaSatuan = 63_000,
        )
        assertEquals("Rp 63.000 / m²", bataMerah.hargaBerformat())

        val pintuPvc = MaterialEntity(
            nama = "Pintu PVC kamar mandi 70x195",
            komponen = JenisKomponen.PINTU,
            satuan = SatuanHarga.UNIT,
            hargaSatuan = 450_000,
        )
        assertEquals("Rp 450.000 / unit", pintuPvc.hargaBerformat())
    }

    @Test
    fun formatBulat_memakaiTitikSebagaiPemisahRibuan() {
        assertEquals("8.122", formatBulat(8_122L))
        assertEquals("0", formatBulat(0L))
        assertEquals("1.200.000", formatBulat(1_200_000L))
    }
}
