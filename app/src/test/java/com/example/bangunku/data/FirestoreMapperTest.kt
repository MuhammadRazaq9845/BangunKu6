package com.example.bangunku.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class FirestoreMapperTest {

    @Test
    fun materialRoundTrip_mempertahankanSemuaField() {
        val asli = MaterialEntity(
            id = 7L,
            nama = "Bata Ringan (Hebel)",
            komponen = JenisKomponen.DINDING,
            satuan = SatuanHarga.M2,
            hargaSatuan = 80_000L,
            tanggalHarga = 1_700_000_000_000L,
        )

        val map = FirestoreMapper.materialKeMap(asli)
        val hasil = FirestoreMapper.materialDariMap(docId = "7", data = map)

        assertEquals(asli, hasil)
    }

    @Test
    fun materialDariMap_fallbackDocIdDanTanganiEnumTidakValid() {
        val mapTanpaId = mapOf(
            "nama" to "Pintu UPVC",
            "komponen" to "PINTU",
            "satuan" to "UNIT",
            "hargaSatuan" to 750_000,
            "tanggalHarga" to 1_700_000_123_456L,
        )
        val hasil = FirestoreMapper.materialDariMap(docId = "12", data = mapTanpaId)
        assertNotNull(hasil)
        assertEquals(12L, hasil?.id)
        assertEquals("Pintu UPVC", hasil?.nama)
        assertEquals(JenisKomponen.PINTU, hasil?.komponen)
        assertEquals(SatuanHarga.UNIT, hasil?.satuan)
        assertEquals(750_000L, hasil?.hargaSatuan)

        val mapKomponenTidakValid = mapOf(
            "id" to 13L,
            "nama" to "Material Aneh",
            "komponen" to "TIDAK_ADA",
            "satuan" to "M2",
            "hargaSatuan" to 10_000L,
        )
        assertNull(FirestoreMapper.materialDariMap(docId = "13", data = mapKomponenTidakValid))

        val mapSatuanTidakValid = mapOf(
            "id" to 14L,
            "nama" to "Material Aneh 2",
            "komponen" to "LANTAI",
            "satuan" to "KG",
            "hargaSatuan" to 10_000L,
        )
        assertNull(FirestoreMapper.materialDariMap(docId = "14", data = mapSatuanTidakValid))
    }

    @Test
    fun denahRoundTrip_mempertahankanSeluruhElemenDenah() {
        val denahId = 99L
        val asli = DenahLengkap(
            denah = DenahEntity(id = denahId, sudutAtap = 35.0),
            ruangan = listOf(
                RuanganEntity(
                    id = 1L,
                    denahId = denahId,
                    nama = "Ruang Tamu",
                    jenis = JenisRuangan.RUANG_TAMU,
                    x = 0.0,
                    y = 0.0,
                    panjang = 4.0,
                    lebar = 3.0,
                ),
            ),
            dinding = listOf(
                DindingEntity(
                    id = 10L,
                    denahId = denahId,
                    x1 = 0.0,
                    y1 = 0.0,
                    x2 = 4.0,
                    y2 = 0.0,
                    tebal = 0.15,
                    tinggi = 3.2,
                ),
            ),
            pintu = listOf(
                PintuEntity(
                    id = 20L,
                    denahId = denahId,
                    dindingId = 10L,
                    posisi = 2.0,
                    lebar = 0.9,
                    tinggi = 2.1,
                ),
            ),
            jendela = listOf(
                JendelaEntity(
                    id = 30L,
                    denahId = denahId,
                    dindingId = 10L,
                    posisi = 1.0,
                    lebar = 1.2,
                    tinggi = 1.0,
                ),
            ),
        )

        val map = FirestoreMapper.denahKeMap(asli)
        val hasil = FirestoreMapper.denahDariMap(denahId = denahId, data = map)

        assertEquals(asli, hasil)
    }

    @Test
    fun templateRoundTrip_mempertahankanNamaLuasDanDenahUtuh() {
        val templateId = 3L
        val asli = TemplateDenganDenah(
            template = TemplateEntity(
                id = templateId,
                nama = "Tipe 60",
                luasM2 = 60.0,
                denahId = templateId,
            ),
            ruangan = listOf(
                RuanganEntity(
                    id = 1L,
                    denahId = templateId,
                    nama = "Kamar Tidur",
                    jenis = JenisRuangan.KAMAR_TIDUR,
                    x = 0.0,
                    y = 0.0,
                    panjang = 4.0,
                    lebar = 3.0,
                ),
                RuanganEntity(
                    id = 2L,
                    denahId = templateId,
                    nama = "Dapur",
                    jenis = JenisRuangan.DAPUR,
                    x = 4.0,
                    y = 0.0,
                    panjang = 3.0,
                    lebar = 3.0,
                ),
            ),
            dinding = listOf(
                DindingEntity(
                    id = 1L,
                    denahId = templateId,
                    x1 = 0.0,
                    y1 = 0.0,
                    x2 = 7.0,
                    y2 = 0.0,
                ),
            ),
            pintu = listOf(
                PintuEntity(
                    id = 1L,
                    denahId = templateId,
                    dindingId = 1L,
                    posisi = 2.0,
                ),
            ),
            jendela = listOf(
                JendelaEntity(
                    id = 1L,
                    denahId = templateId,
                    dindingId = 1L,
                    posisi = 5.0,
                ),
            ),
        )

        val map = FirestoreMapper.templateKeMap(asli)
        val hasil = FirestoreMapper.templateDariMap(docId = "3", data = map)

        assertEquals(asli, hasil)
    }

    @Test
    fun proyekRoundTrip_mempertahankanUidAnggaranEstimasiPilihanDanDenah() {
        val proyekId = 1_700_000_555_000L
        val denah = DenahLengkap(
            denah = DenahEntity(id = proyekId, sudutAtap = 32.5),
            ruangan = listOf(
                RuanganEntity(
                    id = 1L,
                    denahId = proyekId,
                    nama = "Ruang Keluarga",
                    jenis = JenisRuangan.RUANG_TAMU,
                    x = 0.0,
                    y = 0.0,
                    panjang = 5.0,
                    lebar = 4.0,
                ),
            ),
            dinding = listOf(
                DindingEntity(
                    id = 1L,
                    denahId = proyekId,
                    x1 = 0.0,
                    y1 = 0.0,
                    x2 = 5.0,
                    y2 = 0.0,
                    tebal = 0.15,
                    tinggi = 3.0,
                ),
            ),
            pintu = listOf(
                PintuEntity(
                    id = 1L,
                    denahId = proyekId,
                    dindingId = 1L,
                    posisi = 2.5,
                    lebar = 0.9,
                    tinggi = 2.1,
                ),
            ),
            jendela = listOf(
                JendelaEntity(
                    id = 1L,
                    denahId = proyekId,
                    dindingId = 1L,
                    posisi = 1.0,
                    lebar = 1.2,
                    tinggi = 1.0,
                ),
            ),
        )
        val asli = ProyekDokumenFirestore(
            proyek = ProyekEntity(
                idProyek = proyekId,
                idPengguna = 0L,
                namaProyek = "Rumah Minimalis",
                denahId = proyekId,
                faktorCadangan = 0.05,
                tanggalDibuat = 1_700_000_000_000L,
                tanggalUbah = 1_700_000_111_000L,
                anggaran = 150_000_000L,
                totalEstimasi = 120_500_000L,
            ),
            penggunaUid = "uid-pelanggan-42",
            pilihan = listOf(
                PilihanMaterialEntity(proyekId, JenisKomponen.DINDING, 1L),
                PilihanMaterialEntity(proyekId, JenisKomponen.LANTAI, 5L),
            ),
            denah = denah,
        )

        val map = FirestoreMapper.proyekKeMap(asli)
        val hasil = FirestoreMapper.proyekDariMap(docId = proyekId.toString(), data = map)

        assertNotNull(hasil)
        assertEquals(asli.proyek, hasil?.proyek)
        assertEquals(asli.penggunaUid, hasil?.penggunaUid)
        assertEquals(asli.pilihan.toSet(), hasil?.pilihan?.toSet())
        assertEquals(asli.denah, hasil?.denah)
    }

    @Test
    fun terapkanHasilSinkron_memberiIdBerurutanDanMemetakanDindingId() {
        val denahId = 55L
        val denahAwal = DenahLengkap(
            denah = DenahEntity(id = denahId, sudutAtap = 30.0),
            ruangan = listOf(
                RuanganEntity(
                    id = 1L,
                    denahId = denahId,
                    nama = "Kamar",
                    jenis = JenisRuangan.KAMAR_TIDUR,
                    x = 0.0,
                    y = 0.0,
                    panjang = 4.0,
                    lebar = 3.0,
                ),
            ),
            dinding = emptyList(),
            pintu = emptyList(),
            jendela = emptyList(),
        )

        val hasilSinkron = HasilSinkron(
            dinding = listOf(
                DindingEntity(id = 0L, denahId = denahId, x1 = 0.0, y1 = 0.0, x2 = 4.0, y2 = 0.0),
                DindingEntity(id = 0L, denahId = denahId, x1 = 4.0, y1 = 0.0, x2 = 4.0, y2 = 3.0),
            ),
            pintu = listOf(
                BukaanSinkron(indeksDinding = 0, posisi = 2.0, lebar = 0.9, tinggi = 2.1),
            ),
            jendela = listOf(
                BukaanSinkron(indeksDinding = 1, posisi = 1.5, lebar = 1.2, tinggi = 1.0),
            ),
        )

        val hasil = FirestoreMapper.terapkanHasilSinkron(denahAwal, hasilSinkron)

        assertEquals(listOf(1L, 2L), hasil.dinding.map { it.id })
        assertEquals(listOf(denahId, denahId), hasil.dinding.map { it.denahId })
        assertEquals(1, hasil.pintu.size)
        assertEquals(1L, hasil.pintu[0].id)
        assertEquals(1L, hasil.pintu[0].dindingId)
        assertEquals(denahId, hasil.pintu[0].denahId)
        assertEquals(1, hasil.jendela.size)
        assertEquals(1L, hasil.jendela[0].id)
        assertEquals(2L, hasil.jendela[0].dindingId)
        assertEquals(denahId, hasil.jendela[0].denahId)
    }
}
