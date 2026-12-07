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
    fun hargaBerformat_menyertakanSatuan() {
        val batuBata = MaterialEntity(
            nama = "Batu bata",
            komponen = JenisKomponen.DINDING,
            satuan = SatuanHarga.M3,
            hargaSatuan = 1_200_000,
        )
        assertEquals("Rp 1.200.000/m3", batuBata.hargaBerformat())
    }
}
