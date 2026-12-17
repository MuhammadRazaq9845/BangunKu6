package com.example.bangunku.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AdminMaterialDbTest {

    private lateinit var db: BangunKuDatabase
    private lateinit var materialRepo: MaterialRepository
    private lateinit var proyekRepo: ProyekRepository

    @Before
    fun siapkan() = runBlocking {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            BangunKuDatabase::class.java,
        ).build()
        DataAwal.isiJikaKosong(db)
        materialRepo = MaterialRepository(db.materialDao())
        proyekRepo = ProyekRepository(db)
    }

    @After
    fun tutup() {
        db.close()
    }

    @Test
    fun tambahMaterialBaru_danTolakDuplikatDalamKomponenSama() = runBlocking {
        val hasilTambah = materialRepo.tambahMaterial(
            nama = "Bata ekspos",
            komponen = JenisKomponen.DINDING,
            hargaSatuan = 95_000L,
        )
        assertEquals(HasilAksiAdmin.Berhasil, hasilTambah)

        val daftar = materialRepo.semuaMaterial().first()
        val baru = daftar.firstOrNull { it.nama == "Bata ekspos" && it.komponen == JenisKomponen.DINDING }
        assertNotNull(baru)
        assertEquals(SatuanHarga.M2, baru!!.satuan)
        assertEquals(95_000L, baru.hargaSatuan)

        val hasilDuplikat = materialRepo.tambahMaterial(
            nama = "bata ekspos",
            komponen = JenisKomponen.DINDING,
            hargaSatuan = 100_000L,
        )
        assertTrue(hasilDuplikat is HasilAksiAdmin.Gagal)
    }

    @Test
    fun perbaruiHarga_mengubahHargaDiDatabase() = runBlocking {
        val daftar = materialRepo.semuaMaterial().first()
        val mat = daftar.first { it.nama == "Bata Merah" }

        val hasil = materialRepo.perbaruiHarga(mat.id, 72_500L)
        assertEquals(HasilAksiAdmin.Berhasil, hasil)

        val terbaru = db.materialDao().materialSync(mat.id)
        assertNotNull(terbaru)
        assertEquals(72_500L, terbaru!!.hargaSatuan)
    }

    @Test
    fun hapusMaterial_tolakJikaDipakaiProyekAtauTinggalSatu_bolehJikaBebas() = runBlocking {
        val penggunaId = db.penggunaDao().sisipkan(
            PenggunaEntity(
                nama = "Admin Uji",
                email = "admin.uji@bangunku.id",
                kataSandi = "hash",
                peran = Peran.PELANGGAN,
            ),
        )
        val proyekId = proyekRepo.buatProyek(penggunaId, "Proyek Uji Hapus")

        val daftarAwal = materialRepo.semuaMaterial().first()
        val batako = daftarAwal.first { it.nama == "Batako" }
        proyekRepo.simpanPilihan(PilihanMaterialEntity(proyekId, JenisKomponen.DINDING, batako.id))

        val hasilHapusDipakai = materialRepo.hapusMaterial(batako.id)
        assertTrue(hasilHapusDipakai is HasilAksiAdmin.Gagal)

        val hasilTambahBaru = materialRepo.tambahMaterial(
            nama = "Bata uji hapus",
            komponen = JenisKomponen.DINDING,
            hargaSatuan = 50_000L,
        )
        assertEquals(HasilAksiAdmin.Berhasil, hasilTambahBaru)

        val matBaru = materialRepo.semuaMaterial().first().first { it.nama == "Bata uji hapus" }
        val hasilHapusBebas = materialRepo.hapusMaterial(matBaru.id)
        assertEquals(HasilAksiAdmin.Berhasil, hasilHapusBebas)
        assertNull(db.materialDao().materialSync(matBaru.id))

        val daftarJendela = materialRepo.materialPerKomponen(JenisKomponen.JENDELA).first()
        assertEquals(2, daftarJendela.size)

        val hasilHapusJendela1 = materialRepo.hapusMaterial(daftarJendela[0].id)
        assertEquals(HasilAksiAdmin.Berhasil, hasilHapusJendela1)

        val hasilHapusJendelaTerakhir = materialRepo.hapusMaterial(daftarJendela[1].id)
        assertTrue(hasilHapusJendelaTerakhir is HasilAksiAdmin.Gagal)
    }

    @Test
    fun perbaruiMaterial_ubahNamaDanHarga_danTolakNamaDuplikat() = runBlocking {
        val daftar = materialRepo.semuaMaterial().first()
        val bataMerah = daftar.first { it.nama == "Bata Merah" }

        val hasilDuplikat = materialRepo.perbaruiMaterial(
            id = bataMerah.id,
            namaBaru = "Batako",
            hargaBaru = 70_000L,
        )
        assertTrue(hasilDuplikat is HasilAksiAdmin.Gagal)

        val hasilBerhasil = materialRepo.perbaruiMaterial(
            id = bataMerah.id,
            namaBaru = "Bata Merah Super",
            hargaBaru = 75_000L,
        )
        assertEquals(HasilAksiAdmin.Berhasil, hasilBerhasil)

        val terbaru = db.materialDao().materialSync(bataMerah.id)
        assertNotNull(terbaru)
        assertEquals("Bata Merah Super", terbaru!!.nama)
        assertEquals(75_000L, terbaru.hargaSatuan)
    }
}
