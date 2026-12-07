package com.example.bangunku.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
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
    fun seed_menghasilkan15MaterialDengan3PerKomponen() = runBlocking {
        DataAwal.isiJikaKosong(db)
        val semua = db.materialDao().semuaMaterial().first()
        assertEquals(15, semua.size)
        JenisKomponen.entries.forEach { komponen ->
            assertEquals(3, semua.count { it.komponen == komponen })
        }
    }

    @Test
    fun seed_idempoten_dipanggilDuaKaliTetap15Material3Template() = runBlocking {
        DataAwal.isiJikaKosong(db)
        DataAwal.isiJikaKosong(db)
        assertEquals(15, db.materialDao().semuaMaterial().first().size)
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

        // Sebelum dihapus: semua anak ada
        listOf("ruangan", "dinding", "pintu", "jendela").forEach { tabel ->
            assertTrue("Tabel $tabel kosong sebelum hapus", jumlahBaris(tabel, denahId) > 0)
        }

        db.denahDao().hapusDenah(denahId)

        listOf("ruangan", "dinding", "pintu", "jendela").forEach { tabel ->
            assertEquals("Tabel $tabel", 0, jumlahBaris(tabel, denahId))
        }
        // Template yang menunjuk denah itu juga ikut hilang (FK template -> denah CASCADE)
        assertEquals(2, db.templateDao().semuaTemplate().first().size)
    }

    private fun jumlahBaris(tabel: String, denahId: Long): Int =
        db.query("SELECT COUNT(*) FROM $tabel WHERE denahId = ?", arrayOf<Any?>(denahId)).use {
            it.moveToFirst()
            it.getInt(0)
        }
}
