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

@RunWith(AndroidJUnit4::class)
class EditBukaanDbTest {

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
    fun operasiDbPintu() = runBlocking {
        DataAwal.isiJikaKosong(db)
        val template = db.templateDao().semuaTemplate().first().first { it.nama == "Tipe 36" }
        val denahId = template.denahId
        val denah = db.denahDao().denahLengkapSekali(denahId)!!
        val jumlahAwal = denah.pintu.size
        val dindingId = denah.dinding.first().id

        val idPintu = denahRepo.tambahPintu(
            proyekId = 1L,
            PintuEntity(
                denahId = denahId,
                dindingId = dindingId,
                posisi = 1.0,
                lebar = 0.9,
                tinggi = 2.1,
            )
        )

        val denahSesudahTambah = db.denahDao().denahLengkapSekali(denahId)!!
        assertEquals(jumlahAwal + 1, denahSesudahTambah.pintu.size)
        val pintu = denahSesudahTambah.pintu.first { it.id == idPintu }
        assertEquals(1.0, pintu.posisi, 1e-6)
        assertEquals(0.9, pintu.lebar, 1e-6)
        assertEquals(2.1, pintu.tinggi, 1e-6)

        denahRepo.ubahPintu(1L, pintu.copy(posisi = 1.5, lebar = 0.8))
        val denahSesudahUbah = db.denahDao().denahLengkapSekali(denahId)!!
        val pintuUbah = denahSesudahUbah.pintu.first { it.id == idPintu }
        assertEquals(1.5, pintuUbah.posisi, 1e-6)
        assertEquals(0.8, pintuUbah.lebar, 1e-6)

        denahRepo.hapusPintu(1L, idPintu)
        val denahSesudahHapus = db.denahDao().denahLengkapSekali(denahId)!!
        assertEquals(jumlahAwal, denahSesudahHapus.pintu.size)
        assertTrue(denahSesudahHapus.pintu.none { it.id == idPintu })
    }

    @Test
    fun operasiDbJendela() = runBlocking {
        DataAwal.isiJikaKosong(db)
        val template = db.templateDao().semuaTemplate().first().first { it.nama == "Tipe 36" }
        val denahId = template.denahId
        val denah = db.denahDao().denahLengkapSekali(denahId)!!
        val jumlahAwal = denah.jendela.size
        val dindingId = denah.dinding.first().id

        val idJendela = denahRepo.tambahJendela(
            proyekId = 1L,
            JendelaEntity(
                denahId = denahId,
                dindingId = dindingId,
                posisi = 1.0,
                lebar = 1.2,
                tinggi = 1.0,
            )
        )

        val denahSesudahTambah = db.denahDao().denahLengkapSekali(denahId)!!
        assertEquals(jumlahAwal + 1, denahSesudahTambah.jendela.size)
        val jendela = denahSesudahTambah.jendela.first { it.id == idJendela }
        assertEquals(1.0, jendela.posisi, 1e-6)
        assertEquals(1.2, jendela.lebar, 1e-6)
        assertEquals(1.0, jendela.tinggi, 1e-6)

        denahRepo.ubahJendela(1L, jendela.copy(posisi = 1.5, lebar = 1.0))
        val denahSesudahUbah = db.denahDao().denahLengkapSekali(denahId)!!
        val jendelaUbah = denahSesudahUbah.jendela.first { it.id == idJendela }
        assertEquals(1.5, jendelaUbah.posisi, 1e-6)
        assertEquals(1.0, jendelaUbah.lebar, 1e-6)

        denahRepo.hapusJendela(1L, idJendela)
        val denahSesudahHapus = db.denahDao().denahLengkapSekali(denahId)!!
        assertEquals(jumlahAwal, denahSesudahHapus.jendela.size)
        assertTrue(denahSesudahHapus.jendela.none { it.id == idJendela })
    }
}
