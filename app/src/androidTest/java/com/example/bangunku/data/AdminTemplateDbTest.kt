package com.example.bangunku.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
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

@RunWith(AndroidJUnit4::class)
class AdminTemplateDbTest {

    private lateinit var db: BangunKuDatabase
    private lateinit var templateRepo: TemplateRepository

    @Before
    fun siapkan() = runBlocking {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            BangunKuDatabase::class.java,
        ).build()
        DataAwal.isiJikaKosong(db)
        templateRepo = TemplateRepository(db)
    }

    @After
    fun tutup() {
        db.close()
    }

    @Test
    fun tambahTemplateSederhana_membuat4DindingDanTolakDuplikat() = runBlocking {
        val hasilTambah = templateRepo.tambahTemplateSederhana("Tipe 24", 6.0, 4.0)
        assertEquals(HasilAksiAdmin.Berhasil, hasilTambah)

        val t = templateRepo.semuaTemplate().first().firstOrNull { it.nama == "Tipe 24" }
        assertNotNull(t)
        assertEquals(24.0, t!!.luasM2, 1e-6)

        val denah = db.denahDao().denahLengkapSekali(t.denahId)!!
        assertEquals(1, denah.ruangan.size)
        assertEquals(4, denah.dinding.size)

        val hasilDuplikat = templateRepo.tambahTemplateSederhana("tipe 24", 6.0, 4.0)
        assertTrue(hasilDuplikat is HasilAksiAdmin.Gagal)
    }

    @Test
    fun tambahTemplateDariSalinan_menyalinDenahTerisolasi() = runBlocking {
        val tipe36 = templateRepo.semuaTemplate().first().first { it.nama == "Tipe 36" }
        val denahAsal = db.denahDao().denahLengkapSekali(tipe36.denahId)!!

        val hasilSalin = templateRepo.tambahTemplateDariSalinan("Tipe 36 Plus", tipe36.id)
        assertEquals(HasilAksiAdmin.Berhasil, hasilSalin)

        val salinan = templateRepo.semuaTemplate().first().firstOrNull { it.nama == "Tipe 36 Plus" }
        assertNotNull(salinan)
        assertNotEquals(tipe36.denahId, salinan!!.denahId)

        val denahBaru = db.denahDao().denahLengkapSekali(salinan.denahId)!!
        assertEquals(denahAsal.ruangan.size, denahBaru.ruangan.size)
        assertEquals(denahAsal.dinding.size, denahBaru.dinding.size)
        assertEquals(denahAsal.pintu.size, denahBaru.pintu.size)
        assertEquals(denahAsal.jendela.size, denahBaru.jendela.size)
    }

    @Test
    fun ubahNamaDanHapusTemplate_membersihkanDenah() = runBlocking {
        val hasilTambah = templateRepo.tambahTemplateSederhana("Tipe Uji", 5.0, 4.0)
        assertEquals(HasilAksiAdmin.Berhasil, hasilTambah)

        val t = templateRepo.semuaTemplate().first().first { it.nama == "Tipe Uji" }

        val hasilDuplikat = templateRepo.ubahNamaTemplate(t.id, "Tipe 36")
        assertTrue(hasilDuplikat is HasilAksiAdmin.Gagal)

        val hasilUbah = templateRepo.ubahNamaTemplate(t.id, "Tipe Uji Baru")
        assertEquals(HasilAksiAdmin.Berhasil, hasilUbah)

        val setelahUbah = db.templateDao().templateSync(t.id)
        assertNotNull(setelahUbah)
        assertEquals("Tipe Uji Baru", setelahUbah!!.nama)

        val hasilHapus = templateRepo.hapusTemplate(t.id)
        assertEquals(HasilAksiAdmin.Berhasil, hasilHapus)
        assertNull(db.templateDao().templateSync(t.id))
        assertNull(db.denahDao().denahLengkapSekali(t.denahId))
    }

    @Test
    fun perbaruiLuasDariDenah_mengikutiTotalLuasRuanganDiDenah() = runBlocking {
        val hasilTambah = templateRepo.tambahTemplateSederhana("Tipe Custom", 4.0, 3.0)
        assertEquals(HasilAksiAdmin.Berhasil, hasilTambah)

        val template = templateRepo.semuaTemplate().first().first { it.nama == "Tipe Custom" }
        assertEquals(12.0, template.luasM2, 1e-6)

        db.denahDao().sisipkanRuanganLaluSinkron(
            RuanganEntity(
                denahId = template.denahId,
                nama = "Kamar Tambahan",
                jenis = JenisRuangan.KAMAR_TIDUR,
                x = 4.0,
                y = 0.0,
                panjang = 3.0,
                lebar = 3.0,
            ),
        )

        templateRepo.perbaruiLuasDariDenah(template.id)

        val terbaru = db.templateDao().templateSync(template.id)!!
        assertEquals(21.0, terbaru.luasM2, 1e-6)
    }
}
