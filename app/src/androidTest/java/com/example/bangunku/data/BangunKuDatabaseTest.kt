package com.example.bangunku.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.bangunku.domain.AsumsiRab
import com.example.bangunku.domain.KalkulatorEstimasi
import com.example.bangunku.domain.keDomain
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.math.abs

@RunWith(AndroidJUnit4::class)
class BangunKuDatabaseTest {

    private lateinit var db: BangunKuDatabase

    @Before
    fun siapkan() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            BangunKuDatabase::class.java,
        ).build()
    }

    @After
    fun tutup() {
        db.close()
    }

    @Test
    fun seed_menghasilkan14MaterialDenganJumlahPerKomponenSesuai() = runBlocking {
        DataAwal.isiJikaKosong(db)
        val semua = db.materialDao().semuaMaterial().first()
        assertEquals(14, semua.size)
        JenisKomponen.entries.forEach { komponen ->
            val expected = if (komponen == JenisKomponen.JENDELA) 2 else 3
            assertEquals(expected, semua.count { it.komponen == komponen })
        }
    }

    @Test
    fun seed_idempoten_dipanggilDuaKaliTetap14Material3Template() = runBlocking {
        DataAwal.isiJikaKosong(db)
        DataAwal.isiJikaKosong(db)
        assertEquals(14, db.materialDao().semuaMaterial().first().size)
        assertEquals(3, db.templateDao().semuaTemplate().first().size)
    }

    @Test
    fun seed_menghasilkan3TemplateDenganLuasRuanganSesuai() = runBlocking {
        DataAwal.isiJikaKosong(db)
        val daftarTemplate = db.templateDao().semuaTemplate().first()
        assertEquals(3, daftarTemplate.size)
        daftarTemplate.forEach { template ->
            val denah = db.denahDao().denahLengkap(template.denahId).first()
            assertNotNull(denah)
            val jumlahLuas = denah!!.ruangan.sumOf { it.panjang * it.lebar }
            assertTrue(
                "Luas ${template.nama}: $jumlahLuas != ${template.luasM2}",
                abs(jumlahLuas - template.luasM2) < 1e-9,
            )
        }
    }

    @Test
    fun hapusDenah_ikutMenghapusRuanganDindingPintuJendela() = runBlocking {
        DataAwal.isiJikaKosong(db)
        val template = db.templateDao().semuaTemplate().first().first()
        val denahId = template.denahId

        listOf("ruangan", "dinding", "pintu", "jendela").forEach { tabel ->
            assertTrue("Tabel $tabel kosong sebelum hapus", jumlahBaris(tabel, denahId) > 0)
        }

        db.denahDao().hapusDenah(denahId)

        listOf("ruangan", "dinding", "pintu", "jendela").forEach { tabel ->
            assertEquals("Tabel $tabel", 0, jumlahBaris(tabel, denahId))
        }
        assertEquals(2, db.templateDao().semuaTemplate().first().size)
    }

    @Test
    fun test1_buatProyek_membuatProyekDanSatuDenah() = runBlocking {
        val repo = ProyekRepository(db)
        val penggunaId = db.penggunaDao().sisipkan(
            PenggunaEntity(nama = "User 1", email = "user1@mail.com", peran = Peran.PELANGGAN, kataSandi = "hash"),
        )

        val idProyek = repo.buatProyek(penggunaId, "Rumah A", 200_000_000L)
        assertTrue(idProyek > 0)

        val proyek = repo.proyek(idProyek).first()
        assertNotNull(proyek)
        assertEquals("Rumah A", proyek!!.namaProyek)
        assertEquals(200_000_000L, proyek.anggaran)

        val denah = db.denahDao().denahLengkap(proyek.denahId).first()
        assertNotNull(denah)
    }

    @Test
    fun test2_duplikasiProyek_menyalinSemuaDataDanMenghapusSalinanTidakMemengaruhiAsli() = runBlocking {
        DataAwal.isiJikaKosong(db)
        val repo = ProyekRepository(db)
        val penggunaId = db.penggunaDao().sisipkan(
            PenggunaEntity(nama = "User 2", email = "user2@mail.com", peran = Peran.PELANGGAN, kataSandi = "hash"),
        )

        val idProyekAsli = repo.buatProyek(penggunaId, "Rumah Asli")
        val proyekAsli = repo.proyek(idProyekAsli).first()!!

        db.denahDao().sisipkanRuangan(
            listOf(RuanganEntity(denahId = proyekAsli.denahId, nama = "Kamar", jenis = JenisRuangan.KAMAR_TIDUR, x = 0.0, y = 0.0, panjang = 4.0, lebar = 3.0)),
        )
        val idDinding = db.denahDao().sisipkanDinding(
            listOf(DindingEntity(denahId = proyekAsli.denahId, x1 = 0.0, y1 = 0.0, x2 = 4.0, y2 = 0.0)),
        )
        db.denahDao().sisipkanPintu(
            listOf(PintuEntity(denahId = proyekAsli.denahId, dindingId = idDinding[0], posisi = 2.0)),
        )
        db.denahDao().sisipkanJendela(
            listOf(JendelaEntity(denahId = proyekAsli.denahId, dindingId = idDinding[0], posisi = 1.0)),
        )
        val matList = db.materialDao().semuaMaterial().first()
        repo.simpanPilihan(PilihanMaterialEntity(idProyekAsli, JenisKomponen.DINDING, matList[0].id))

        val idProyekSalinan = repo.duplikasiProyek(idProyekAsli)
        assertTrue(idProyekSalinan > 0)
        assertNotEquals(idProyekAsli, idProyekSalinan)

        val proyekSalinan = repo.proyek(idProyekSalinan).first()!!
        assertEquals("Rumah Asli (salinan)", proyekSalinan.namaProyek)

        val denahAsli = db.denahDao().denahLengkap(proyekAsli.denahId).first()!!
        val denahSalinan = db.denahDao().denahLengkap(proyekSalinan.denahId).first()!!
        assertEquals(denahAsli.ruangan.size, denahSalinan.ruangan.size)
        assertEquals(denahAsli.dinding.size, denahSalinan.dinding.size)
        assertEquals(denahAsli.pintu.size, denahSalinan.pintu.size)
        assertEquals(denahAsli.jendela.size, denahSalinan.jendela.size)

        val pilihanSalinan = db.proyekDao().pilihanMaterialUntukProyek(idProyekSalinan)
        assertEquals(1, pilihanSalinan.size)

        repo.hapusProyek(idProyekSalinan)

        val proyekAsliMasihAda = repo.proyek(idProyekAsli).first()
        assertNotNull(proyekAsliMasihAda)
        val denahAsliMasihAda = db.denahDao().denahLengkap(proyekAsli.denahId).first()
        assertNotNull(denahAsliMasihAda)
    }

    @Test
    fun test3_hapusProyek_menghapusSemuaDataAnakTanpaBarisYatim() = runBlocking {
        DataAwal.isiJikaKosong(db)
        val repo = ProyekRepository(db)
        val penggunaId = db.penggunaDao().sisipkan(
            PenggunaEntity(nama = "User 3", email = "user3@mail.com", peran = Peran.PELANGGAN, kataSandi = "hash"),
        )

        val idProyek = repo.buatProyek(penggunaId, "Rumah Hapus")
        val proyek = repo.proyek(idProyek).first()!!
        val denahId = proyek.denahId

        db.denahDao().sisipkanRuangan(
            listOf(RuanganEntity(denahId = denahId, nama = "Kamar", jenis = JenisRuangan.KAMAR_TIDUR, x = 0.0, y = 0.0, panjang = 4.0, lebar = 3.0)),
        )
        val idDinding = db.denahDao().sisipkanDinding(
            listOf(DindingEntity(denahId = denahId, x1 = 0.0, y1 = 0.0, x2 = 4.0, y2 = 0.0)),
        )
        db.denahDao().sisipkanPintu(
            listOf(PintuEntity(denahId = denahId, dindingId = idDinding[0], posisi = 2.0)),
        )

        repo.hapusProyek(idProyek)

        assertNull(repo.proyek(idProyek).first())
        assertNull(db.denahDao().denahLengkap(denahId).first())

        assertEquals(0, jumlahBaris("ruangan", denahId))
        assertEquals(0, jumlahBaris("dinding", denahId))
        assertEquals(0, jumlahBaris("pintu", denahId))
    }

    @Test
    fun test4_daftarProyek_hanyaBerisiMilikPenggunaYangDiminta() = runBlocking {
        val repo = ProyekRepository(db)
        val user1 = db.penggunaDao().sisipkan(
            PenggunaEntity(nama = "User A", email = "usera@mail.com", peran = Peran.PELANGGAN, kataSandi = "hash"),
        )
        val user2 = db.penggunaDao().sisipkan(
            PenggunaEntity(nama = "User B", email = "userb@mail.com", peran = Peran.PELANGGAN, kataSandi = "hash"),
        )

        repo.buatProyek(user1, "Proyek User 1")
        repo.buatProyek(user2, "Proyek User 2")

        val daftarUser1 = repo.proyekMilik(user1).first()
        assertEquals(1, daftarUser1.size)
        assertEquals("Proyek User 1", daftarUser1[0].namaProyek)

        val daftarUser2 = repo.proyekMilik(user2).first()
        assertEquals(1, daftarUser2.size)
        assertEquals("Proyek User 2", daftarUser2[0].namaProyek)
    }

    // ---- MODUL 6 TESTS ----

    @Test
    fun modul6_terapkanKeProyek_menyalinTigaTemplateKeProyekDenganBenar() = runBlocking {
        DataAwal.isiJikaKosong(db)
        val proyekRepo = ProyekRepository(db)
        val templateRepo = TemplateRepository(db)

        val penggunaId = db.penggunaDao().sisipkan(
            PenggunaEntity(nama = "Pelanggan M6", email = "m6@mail.com", peran = Peran.PELANGGAN, kataSandi = "hash"),
        )
        val idProyek = proyekRepo.buatProyek(penggunaId, "Proyek Modul 6")

        val templates = db.templateDao().semuaTemplate().first()
        assertEquals(3, templates.size)

        val expectedLuas = listOf(36.0, 45.0, 60.0)

        templates.forEachIndexed { index, templateEntity ->
            templateRepo.terapkanKeProyek(idProyek, templateEntity.id)

            val proyek = proyekRepo.proyek(idProyek).first()!!
            val denahProyek = db.denahDao().denahLengkap(proyek.denahId).first()!!
            val denahTemplate = db.denahDao().denahLengkap(templateEntity.denahId).first()!!

            // (1) Jumlah Ruangan, Dinding, Pintu, Jendela sama
            assertEquals(templateEntity.nama, denahTemplate.ruangan.size, denahProyek.ruangan.size)
            assertEquals(templateEntity.nama, denahTemplate.dinding.size, denahProyek.dinding.size)
            assertEquals(templateEntity.nama, denahTemplate.pintu.size, denahProyek.pintu.size)
            assertEquals(templateEntity.nama, denahTemplate.jendela.size, denahProyek.jendela.size)

            // (2) ID elemen berbeda dari milik template
            val idRuanganTemplate = denahTemplate.ruangan.map { it.id }.toSet()
            val idRuanganProyek = denahProyek.ruangan.map { it.id }.toSet()
            assertTrue("ID ruangan harus baru", idRuanganProyek.none { it in idRuanganTemplate })

            // (3) Bukaan menunjuk Dinding milik Denah proyek (bukan milik template)
            val idDindingProyek = denahProyek.dinding.map { it.id }.toSet()
            denahProyek.pintu.forEach { pintu ->
                assertTrue("Dinding pintu harus milik proyek", pintu.dindingId in idDindingProyek)
            }
            denahProyek.jendela.forEach { jendela ->
                assertTrue("Dinding jendela harus milik proyek", jendela.dindingId in idDindingProyek)
            }

            // (4) Luas total Ruangan
            val totalLuas = denahProyek.ruangan.sumOf { it.panjang * it.lebar }
            assertEquals(templateEntity.nama, expectedLuas[index], totalLuas, 1e-9)
        }
    }

    @Test
    fun modul6_mengubahRuanganProyek_tidakMengubahTemplate() = runBlocking {
        DataAwal.isiJikaKosong(db)
        val proyekRepo = ProyekRepository(db)
        val templateRepo = TemplateRepository(db)

        val penggunaId = db.penggunaDao().sisipkan(
            PenggunaEntity(nama = "User M6", email = "userm6@mail.com", peran = Peran.PELANGGAN, kataSandi = "hash"),
        )
        val idProyek = proyekRepo.buatProyek(penggunaId, "Proyek Isolasi")

        val templateTipe36 = db.templateDao().semuaTemplate().first().first { it.nama == "Tipe 36" }
        templateRepo.terapkanKeProyek(idProyek, templateTipe36.id)

        val denahTemplateAwal = db.denahDao().denahLengkap(templateTipe36.denahId).first()!!
        val denahProyekAwal = db.denahDao().denahLengkap(proyekRepo.proyek(idProyek).first()!!.denahId).first()!!

        val ruanganEdit = denahProyekAwal.ruangan.first().copy(panjang = 99.0)
        db.denahDao().perbaruiRuangan(ruanganEdit)

        val denahTemplateSetelah = db.denahDao().denahLengkap(templateTipe36.denahId).first()!!
        assertEquals(
            denahTemplateAwal.ruangan.first().panjang,
            denahTemplateSetelah.ruangan.first().panjang,
            1e-9,
        )
    }

    @Test
    fun modul6_menerapkanTemplateDuaKali_menggantikanIsiBukanMenggandakan() = runBlocking {
        DataAwal.isiJikaKosong(db)
        val proyekRepo = ProyekRepository(db)
        val templateRepo = TemplateRepository(db)

        val penggunaId = db.penggunaDao().sisipkan(
            PenggunaEntity(nama = "User M6_2", email = "userm6_2@mail.com", peran = Peran.PELANGGAN, kataSandi = "hash"),
        )
        val idProyek = proyekRepo.buatProyek(penggunaId, "Proyek Timpa")

        val templateTipe36 = db.templateDao().semuaTemplate().first().first { it.nama == "Tipe 36" }

        templateRepo.terapkanKeProyek(idProyek, templateTipe36.id)
        templateRepo.terapkanKeProyek(idProyek, templateTipe36.id)

        val denahProyek = db.denahDao().denahLengkap(proyekRepo.proyek(idProyek).first()!!.denahId).first()!!
        assertEquals(5, denahProyek.ruangan.size)
    }

    @Test
    fun modul6_denahKosong_tidakMenambahRuangan() = runBlocking {
        DataAwal.isiJikaKosong(db)
        val proyekRepo = ProyekRepository(db)
        val templateRepo = TemplateRepository(db)

        val penggunaId = db.penggunaDao().sisipkan(
            PenggunaEntity(nama = "User M6_3", email = "userm6_3@mail.com", peran = Peran.PELANGGAN, kataSandi = "hash"),
        )
        val idProyek = proyekRepo.buatProyek(penggunaId, "Proyek Kosong")

        val templateTipe36 = db.templateDao().semuaTemplate().first().first { it.nama == "Tipe 36" }
        templateRepo.terapkanKeProyek(idProyek, templateTipe36.id)

        templateRepo.terapkanDenahKosong(idProyek)

        val denahProyek = db.denahDao().denahLengkap(proyekRepo.proyek(idProyek).first()!!.denahId).first()!!
        assertTrue(denahProyek.ruangan.isEmpty())
        assertTrue(denahProyek.dinding.isEmpty())
    }

    @Test
    fun modul6_hitungSubtotalEstimasi_tigaTemplate() = runBlocking {
        DataAwal.isiJikaKosong(db)
        val proyekRepo = ProyekRepository(db)
        val templateRepo = TemplateRepository(db)

        val penggunaId = db.penggunaDao().sisipkan(
            PenggunaEntity(nama = "User Subtotal", email = "subtotal@mail.com", peran = Peran.PELANGGAN, kataSandi = "hash"),
        )
        val idProyek = proyekRepo.buatProyek(penggunaId, "Proyek Kalkulasi")

        val semuaMaterial = db.materialDao().semuaMaterial().first()
        val pilihanBabIV = mapOf(
            JenisKomponen.DINDING to semuaMaterial.first { it.nama == "Bata merah 1/2 batu" }.keDomain(),
            JenisKomponen.PINTU to semuaMaterial.first { it.nama == "Pintu PVC kamar mandi 70x195" }.keDomain(),
            JenisKomponen.JENDELA to semuaMaterial.first { it.nama == "Jendela kayu + kaca (kusen dan daun)" }.keDomain(),
            JenisKomponen.LANTAI to semuaMaterial.first { it.nama == "Keramik lantai 40x40" }.keDomain(),
            JenisKomponen.ATAP to semuaMaterial.first { it.nama == "Genteng metal pasir" }.keDomain(),
        )

        val templates = db.templateDao().semuaTemplate().first()

        templates.forEach { t ->
            templateRepo.terapkanKeProyek(idProyek, t.id)
            val denahProyek = db.denahDao().denahLengkap(proyekRepo.proyek(idProyek).first()!!.denahId).first()!!
            val estimasi = KalkulatorEstimasi.hitung(denahProyek.keDomain(), pilihanBabIV, AsumsiRab(overheadPersen = 0.0, pajakPersen = 0.0, faktorAtap = 1.2))
            println("SUBTOTAL_CALCULATED: ${t.nama} = Rp ${estimasi.jumlahMaterial} (Total dengan OH+PPN = Rp ${estimasi.total})")
            assertTrue("Jumlah material ${t.nama} harus > 0", estimasi.jumlahMaterial > 0)
        }
    }

    private fun jumlahBaris(tabel: String, denahId: Long): Int =
        db.query("SELECT COUNT(*) FROM $tabel WHERE denahId = ?", arrayOf<Any?>(denahId)).use {
            it.moveToFirst()
            it.getInt(0)
        }
}
