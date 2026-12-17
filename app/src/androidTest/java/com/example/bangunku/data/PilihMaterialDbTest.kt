package com.example.bangunku.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.bangunku.domain.KalkulatorEstimasi
import com.example.bangunku.domain.keDomain
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PilihMaterialDbTest {

    private lateinit var db: BangunKuDatabase
    private lateinit var proyekRepo: ProyekRepository

    @Before
    fun siapkan() = runBlocking {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            BangunKuDatabase::class.java,
        ).build()
        DataAwal.isiJikaKosong(db)
        proyekRepo = ProyekRepository(db)
    }

    @After
    fun tutup() {
        db.close()
    }

    @Test
    fun simpanPilihanMaterial_mengubahEstimasiDanTersimpanDiDb() = runBlocking {
        val penggunaId = db.penggunaDao().sisipkan(
            PenggunaEntity(
                nama = "Uji",
                email = "uji@bangunku.id",
                kataSandi = "hash",
                peran = Peran.PELANGGAN,
            ),
        )
        val proyekId = proyekRepo.buatProyek(penggunaId, "Proyek Uji")
        val proyek = proyekRepo.proyek(proyekId).first()!!

        db.denahDao().sisipkanRuanganLaluSinkron(
            RuanganEntity(
                denahId = proyek.denahId,
                nama = "Ruang Uji",
                jenis = JenisRuangan.RUANG_TAMU,
                x = 0.0,
                y = 0.0,
                panjang = 4.0,
                lebar = 3.0,
            ),
        )

        val semuaMaterial = db.materialDao().semuaMaterial().first()
        val denah = db.denahDao().denahLengkapSekali(proyek.denahId)!!

        val estimasiAwal = KalkulatorEstimasi.hitung(
            denah.keDomain(),
            PilihanDefault.bangun(semuaMaterial, emptyList())!!,
            0.05,
        )

        val batako = semuaMaterial.first { it.nama == "Batako 10x20x40" }
        proyekRepo.simpanPilihan(PilihanMaterialEntity(proyekId, JenisKomponen.DINDING, batako.id))

        val pdp1 = proyekRepo.proyekDenganPilihan(proyekId).first()!!
        assertEquals(1, pdp1.pilihan.size)
        assertEquals(batako.id, PilihanDefault.idTerpilih(semuaMaterial, pdp1.pilihan)[JenisKomponen.DINDING])

        val estimasiBatako = KalkulatorEstimasi.hitung(
            denah.keDomain(),
            PilihanDefault.bangun(semuaMaterial, pdp1.pilihan)!!,
            0.05,
        )
        assertEquals(1_029_000L, estimasiAwal.subtotal - estimasiBatako.subtotal)

        val hebel = semuaMaterial.first { it.nama == "Bata ringan (hebel) 10 cm" }
        proyekRepo.simpanPilihan(PilihanMaterialEntity(proyekId, JenisKomponen.DINDING, hebel.id))

        val pdp2 = proyekRepo.proyekDenganPilihan(proyekId).first()!!
        assertEquals(1, pdp2.pilihan.size)

        val estimasiHebel = KalkulatorEstimasi.hitung(
            denah.keDomain(),
            PilihanDefault.bangun(semuaMaterial, pdp2.pilihan)!!,
            0.05,
        )
        assertEquals(1_743_000L, estimasiHebel.subtotal - estimasiBatako.subtotal)

        proyekRepo.ubahTotalEstimasi(proyekId, estimasiHebel.totalBiaya)
        val proyekTerbaru = proyekRepo.proyek(proyekId).first()!!
        assertEquals(estimasiHebel.totalBiaya, proyekTerbaru.totalEstimasi)
    }
}
