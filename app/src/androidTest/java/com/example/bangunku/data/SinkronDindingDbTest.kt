package com.example.bangunku.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

@RunWith(AndroidJUnit4::class)
class SinkronDindingDbTest {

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
    fun tipe36_perbaruiRuanganDenganNilaiIdentik_dindingPintuJendelaTidakBerubah() = runBlocking {
        DataAwal.isiJikaKosong(db)
        val template = db.templateDao().semuaTemplate().first().first { it.nama == "Tipe 36" }
        val denahId = template.denahId

        val denahSebelum = db.denahDao().denahLengkapSekali(denahId)!!
        val r1 = denahSebelum.ruangan.first()

        denahRepo.perbaruiRuangan(proyekId = 1L, ruangan = r1)

        val denahSesudah = db.denahDao().denahLengkapSekali(denahId)!!
        assertEquals(denahSebelum.dinding.size, denahSesudah.dinding.size)
        assertEquals(denahSebelum.pintu.size, denahSesudah.pintu.size)
        assertEquals(denahSebelum.jendela.size, denahSesudah.jendela.size)
    }

    @Test
    fun ubahPanjangSatuRuangan_dindingDiDbSesuaiBentukDindingRuanganBaru() = runBlocking {
        DataAwal.isiJikaKosong(db)
        val template = db.templateDao().semuaTemplate().first().first { it.nama == "Tipe 36" }
        val denahId = template.denahId

        val denahSebelum = db.denahDao().denahLengkapSekali(denahId)!!
        val r1 = denahSebelum.ruangan.first()
        val r1Baru = r1.copy(panjang = r1.panjang + 2.0)

        denahRepo.perbaruiRuangan(proyekId = 1L, ruangan = r1Baru)

        val denahSesudah = db.denahDao().denahLengkapSekali(denahId)!!
        val dindingDiharapkan = DataAwal.bentukDinding(
            denahSesudah.ruangan.map { DataAwal.Persegi(it.x, it.y, it.panjang, it.lebar) }
        )

        assertEquals(dindingDiharapkan.size, denahSesudah.dinding.size)
    }

    @Test
    fun hapusSatuRuangan_dindingSesuaiRuanganTersisa_tidakAdaBukaanYatim() = runBlocking {
        DataAwal.isiJikaKosong(db)
        val template = db.templateDao().semuaTemplate().first().first { it.nama == "Tipe 36" }
        val denahId = template.denahId

        val denahSebelum = db.denahDao().denahLengkapSekali(denahId)!!
        val r1 = denahSebelum.ruangan.first()

        denahRepo.hapusRuangan(proyekId = 1L, idRuangan = r1.id)

        val denahSesudah = db.denahDao().denahLengkapSekali(denahId)!!
        val wallIds = denahSesudah.dinding.map { it.id }.toSet()

        denahSesudah.pintu.forEach { p ->
            assertTrue("Pintu dindingId ${p.dindingId} yatim!", wallIds.contains(p.dindingId))
        }
        denahSesudah.jendela.forEach { j ->
            assertTrue("Jendela dindingId ${j.dindingId} yatim!", wallIds.contains(j.dindingId))
        }

        val dindingDiharapkan = DataAwal.bentukDinding(
            denahSesudah.ruangan.map { DataAwal.Persegi(it.x, it.y, it.panjang, it.lebar) }
        )
        assertEquals(dindingDiharapkan.size, denahSesudah.dinding.size)
    }

    @Test
    fun sinkronJikaPerlu_membuatDindingDanIdempoten() = runBlocking {
        val denahId = db.denahDao().sisipkanDenah(DenahEntity())
        val r = RuanganEntity(
            denahId = denahId,
            nama = "Kamar",
            jenis = JenisRuangan.KAMAR_TIDUR,
            x = 0.0,
            y = 0.0,
            panjang = 3.0,
            lebar = 3.0,
        )
        db.denahDao().sisipkanSatuRuangan(r)

        val denahKosong = db.denahDao().denahLengkapSekali(denahId)!!
        assertTrue(denahKosong.dinding.isEmpty())

        denahRepo.sinkronJikaPerlu(denahId)
        val denahSetelahSinkron1 = db.denahDao().denahLengkapSekali(denahId)!!
        assertEquals(4, denahSetelahSinkron1.dinding.size)

        val wallIds1 = denahSetelahSinkron1.dinding.map { it.id }

        denahRepo.sinkronJikaPerlu(denahId)
        val denahSetelahSinkron2 = db.denahDao().denahLengkapSekali(denahId)!!
        val wallIds2 = denahSetelahSinkron2.dinding.map { it.id }

        assertEquals(wallIds1, wallIds2)
    }

    @Test
    fun geserRuangan_pintuEksklusifIkutBergeserDenganPosisiRelatifTetap() = runBlocking {
        val denahId = db.denahDao().sisipkanDenah(DenahEntity())
        db.denahDao().sisipkanRuanganLaluSinkron(
            RuanganEntity(
                denahId = denahId,
                nama = "R",
                jenis = JenisRuangan.RUANG_TAMU,
                x = 0.0,
                y = 0.0,
                panjang = 4.0,
                lebar = 3.0,
            )
        )

        val denahAwal = db.denahDao().denahLengkapSekali(denahId)!!
        val ruangan = denahAwal.ruangan.single()
        val dindingBawah = denahAwal.dinding.first { it.y1 == 3.0 && it.y2 == 3.0 }
        db.denahDao().sisipkanSatuPintu(
            PintuEntity(
                denahId = denahId,
                dindingId = dindingBawah.id,
                posisi = 1.0,
                lebar = 0.9,
                tinggi = 2.1,
            )
        )

        denahRepo.perbaruiRuangan(proyekId = 1L, ruangan = ruangan.copy(x = 2.0, y = 1.0))

        val denahSesudah = db.denahDao().denahLengkapSekali(denahId)!!
        assertEquals(1, denahSesudah.pintu.size)

        val pintu = denahSesudah.pintu.single()
        val dindingPintu = denahSesudah.dinding.first { it.id == pintu.dindingId }
        val eps = 1e-6
        assertEquals(2.0, min(dindingPintu.x1, dindingPintu.x2), eps)
        assertEquals(4.0, min(dindingPintu.y1, dindingPintu.y2), eps)
        assertEquals(6.0, max(dindingPintu.x1, dindingPintu.x2), eps)
        assertEquals(4.0, max(dindingPintu.y1, dindingPintu.y2), eps)
        assertEquals(1.0, pintu.posisi, eps)
        assertTrue(abs(pintu.posisi - 1.0) < eps)
    }
}
