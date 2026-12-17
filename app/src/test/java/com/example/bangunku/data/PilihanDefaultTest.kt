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
        val idBatako = semuaMaterial.first { it.nama == "Batako" }.id
        val pilihanTersimpan = listOf(
            PilihanMaterialEntity(proyekId = 1L, komponen = JenisKomponen.DINDING, materialId = idBatako)
        )
        val hasil = PilihanDefault.bangun(semuaMaterial, pilihanTersimpan)
        assertNotNull(hasil)
        assertEquals("Batako", hasil!![JenisKomponen.DINDING]?.nama)
        assertEquals("Pintu PVC", hasil[JenisKomponen.PINTU]?.nama)
        assertEquals("Jendela Kayu + Kaca", hasil[JenisKomponen.JENDELA]?.nama)
        assertEquals("Keramik 40x40", hasil[JenisKomponen.LANTAI]?.nama)
        assertEquals("Genteng Metal", hasil[JenisKomponen.ATAP]?.nama)
    }

    @Test
    fun tanpaMaterialSalahSatuKomponen_mengembalikanNull() {
        val tanpaJendela = semuaMaterial.filter { it.komponen != JenisKomponen.JENDELA }
        val hasil = PilihanDefault.bangun(tanpaJendela, emptyList())
        assertNull(hasil)
    }

    @Test
    fun idTerpilih_tanpaPilihan_pilihIdTerkecilPerKomponen() {
        val hasil = PilihanDefault.idTerpilih(semuaMaterial, emptyList())
        assertEquals(5, hasil.size)
        assertEquals(semuaMaterial.first { it.nama == "Bata Merah" }.id, hasil[JenisKomponen.DINDING])
        assertEquals(semuaMaterial.first { it.nama == "Keramik 40x40" }.id, hasil[JenisKomponen.LANTAI])
        assertEquals(semuaMaterial.first { it.nama == "Genteng Metal" }.id, hasil[JenisKomponen.ATAP])
        assertEquals(semuaMaterial.first { it.nama == "Pintu PVC" }.id, hasil[JenisKomponen.PINTU])
        assertEquals(semuaMaterial.first { it.nama == "Jendela Kayu + Kaca" }.id, hasil[JenisKomponen.JENDELA])
    }

    @Test
    fun idTerpilih_denganPilihanTersimpan_menggantiHanyaKomponenItu() {
        val idBatako = semuaMaterial.first { it.nama == "Batako" }.id
        val pilihanTersimpan = listOf(
            PilihanMaterialEntity(proyekId = 1L, komponen = JenisKomponen.DINDING, materialId = idBatako),
        )
        val hasil = PilihanDefault.idTerpilih(semuaMaterial, pilihanTersimpan)
        assertEquals(5, hasil.size)
        assertEquals(idBatako, hasil[JenisKomponen.DINDING])
        assertEquals(semuaMaterial.first { it.nama == "Keramik 40x40" }.id, hasil[JenisKomponen.LANTAI])
        assertEquals(semuaMaterial.first { it.nama == "Genteng Metal" }.id, hasil[JenisKomponen.ATAP])
        assertEquals(semuaMaterial.first { it.nama == "Pintu PVC" }.id, hasil[JenisKomponen.PINTU])
        assertEquals(semuaMaterial.first { it.nama == "Jendela Kayu + Kaca" }.id, hasil[JenisKomponen.JENDELA])
    }

    @Test
    fun idTerpilih_materialTersimpanTidakAda_fallbackKeIdTerkecil() {
        val pilihanTersimpan = listOf(
            PilihanMaterialEntity(proyekId = 1L, komponen = JenisKomponen.DINDING, materialId = 999L),
        )
        val hasil = PilihanDefault.idTerpilih(semuaMaterial, pilihanTersimpan)
        assertEquals(semuaMaterial.first { it.nama == "Bata Merah" }.id, hasil[JenisKomponen.DINDING])
    }
}
