package com.example.bangunku.data

import com.example.bangunku.domain.DataUji
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class PilihanDefaultTest {

    private val semuaMaterial = DataAwal.MATERIAL_AWAL.mapIndexed { i, m ->
        MaterialEntity(
            id = i + 1L,
            nama = m.nama,
            komponen = m.komponen,
            satuan = m.satuan,
            hargaSatuan = m.hargaSatuan,
        )
    }

    @Test
    fun tanpaPilihan_samaDenganDataUjiPilihanContoh() {
        val hasil = PilihanDefault.bangun(semuaMaterial, emptyList())
        assertNotNull(hasil)
        assertEquals(DataUji.pilihanContoh, hasil)
    }

    @Test
    fun satuPilihanTersimpan_menggantiHanyaKomponenItu() {
        val idBatako = semuaMaterial.first { it.nama == "Batako 10x20x40" }.id
        val pilihanTersimpan = listOf(
            PilihanMaterialEntity(proyekId = 1L, komponen = JenisKomponen.DINDING, materialId = idBatako)
        )
        val hasil = PilihanDefault.bangun(semuaMaterial, pilihanTersimpan)
        assertNotNull(hasil)
        assertEquals("Batako 10x20x40", hasil!![JenisKomponen.DINDING]?.nama)
        assertEquals("Pintu PVC kamar mandi 70x195", hasil[JenisKomponen.PINTU]?.nama)
        assertEquals("Jendela kayu + kaca (kusen dan daun)", hasil[JenisKomponen.JENDELA]?.nama)
        assertEquals("Keramik lantai 40x40", hasil[JenisKomponen.LANTAI]?.nama)
        assertEquals("Genteng metal pasir", hasil[JenisKomponen.ATAP]?.nama)
    }

    @Test
    fun tanpaMaterialSalahSatuKomponen_mengembalikanNull() {
        val tanpaJendela = semuaMaterial.filter { it.komponen != JenisKomponen.JENDELA }
        val hasil = PilihanDefault.bangun(tanpaJendela, emptyList())
        assertNull(hasil)
    }
}
