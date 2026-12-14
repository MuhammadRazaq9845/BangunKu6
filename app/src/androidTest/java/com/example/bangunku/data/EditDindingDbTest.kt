package com.example.bangunku.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class EditDindingDbTest {

    private lateinit var db: BangunKuDatabase
    private lateinit var denahRepo: DenahRepository
    private lateinit var proyekRepo: ProyekRepository

    @Before
    fun siapkan() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            BangunKuDatabase::class.java,
        ).build()
        proyekRepo = ProyekRepository(db)
        denahRepo = DenahRepository(db.denahDao(), proyekRepo)
    }

    @After
    fun tutup() {
        db.close()
    }

    @Test
    fun ubahDinding_mengubahHanyaSatuDindingTipe36() = runBlocking {
        DataAwal.isiJikaKosong(db)
        val template = db.templateDao().semuaTemplate().first().first { it.nama == "Tipe 36" }
        val denahId = template.denahId

        val denahSebelum = db.denahDao().denahLengkapSekali(denahId)!!
        val d1 = denahSebelum.dinding.first()

        denahRepo.ubahDinding(proyekId = 1L, idDinding = d1.id, tebal = 0.2, tinggi = 2.8)

        val denahSesudah = db.denahDao().denahLengkapSekali(denahId)!!
        val d1Updated = denahSesudah.dinding.first { it.id == d1.id }
        assertEquals(0.2, d1Updated.tebal, 1e-6)
        assertEquals(2.8, d1Updated.tinggi, 1e-6)

        denahSesudah.dinding.filter { it.id != d1.id }.forEach { d ->
            assertEquals(0.15, d.tebal, 1e-6)
            assertEquals(3.0, d.tinggi, 1e-6)
        }
    }

    @Test
    fun ubahSemuaDinding_hanyaMengubahDindingDenahItu_tidakTemplateAsli() = runBlocking {
        DataAwal.isiJikaKosong(db)
        val template = db.templateDao().semuaTemplate().first().first { it.nama == "Tipe 36" }
        val templateDenahId = template.denahId

        val penggunaId = db.penggunaDao().sisipkan(
            PenggunaEntity(nama = "User", email = "user@mail.com", peran = Peran.PELANGGAN, kataSandi = "hash")
        )
        val proyekId = proyekRepo.buatProyek(penggunaId, "Proyek Ku", 100_000_000L)
        val proyek = proyekRepo.proyek(proyekId).first()!!
        val proyekDenahId = proyek.denahId

        val denahTemplateSebelum = db.denahDao().denahLengkapSekali(templateDenahId)!!
        db.denahDao().sisipkanRuangan(
            denahTemplateSebelum.ruangan.map { it.copy(id = 0, denahId = proyekDenahId) }
        )
        denahRepo.sinkronJikaPerlu(proyekDenahId)

        denahRepo.ubahSemuaDinding(proyekId = proyekId, denahId = proyekDenahId, tebal = 0.2, tinggi = 2.8)

        val denahProyek = db.denahDao().denahLengkapSekali(proyekDenahId)!!
        denahProyek.dinding.forEach { d ->
            assertEquals(0.2, d.tebal, 1e-6)
            assertEquals(2.8, d.tinggi, 1e-6)
        }

        val denahTemplateSesudah = db.denahDao().denahLengkapSekali(templateDenahId)!!
        denahTemplateSesudah.dinding.forEach { d ->
            assertEquals(0.15, d.tebal, 1e-6)
            assertEquals(3.0, d.tinggi, 1e-6)
        }
    }

    @Test
    fun setelahUbahDinding_perbaruiRuanganIdentik_tidakMengubahNilaiDinding() = runBlocking {
        DataAwal.isiJikaKosong(db)
        val template = db.templateDao().semuaTemplate().first().first { it.nama == "Tipe 36" }
        val denahId = template.denahId

        val denahAwal = db.denahDao().denahLengkapSekali(denahId)!!
        val d1 = denahAwal.dinding.first()

        denahRepo.ubahDinding(proyekId = 1L, idDinding = d1.id, tebal = 0.2, tinggi = 2.8)

        val denahSetelahUbah = db.denahDao().denahLengkapSekali(denahId)!!
        val r1 = denahSetelahUbah.ruangan.first()

        denahRepo.perbaruiRuangan(proyekId = 1L, ruangan = r1)

        val denahAkhir = db.denahDao().denahLengkapSekali(denahId)!!
        assertEquals(denahSetelahUbah.dinding.size, denahAkhir.dinding.size)

        val d1Akhir = denahAkhir.dinding.first { it.x1 == d1.x1 && it.y1 == d1.y1 && it.x2 == d1.x2 && it.y2 == d1.y2 }
        assertEquals(0.2, d1Akhir.tebal, 1e-6)
        assertEquals(2.8, d1Akhir.tinggi, 1e-6)
    }

    @Test
    fun seedAsli_pilihanDefault_memilih5NamaDiharapkan() = runBlocking {
        DataAwal.isiJikaKosong(db)
        val semuaMaterial = db.materialDao().semuaMaterial().first()

        val hasil = PilihanDefault.bangun(semuaMaterial, emptyList())
        assertNotNull(hasil)

        assertEquals("Bata merah 1/2 batu", hasil!![JenisKomponen.DINDING]?.nama)
        assertEquals("Pintu PVC kamar mandi 70x195", hasil[JenisKomponen.PINTU]?.nama)
        assertEquals("Jendela kayu + kaca (kusen dan daun)", hasil[JenisKomponen.JENDELA]?.nama)
        assertEquals("Keramik lantai 40x40", hasil[JenisKomponen.LANTAI]?.nama)
        assertEquals("Genteng metal pasir", hasil[JenisKomponen.ATAP]?.nama)
    }
}
