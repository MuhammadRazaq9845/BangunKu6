package com.example.bangunku.domain

import com.example.bangunku.data.JenisKomponen
import com.example.bangunku.data.SatuanHarga
import org.junit.Assert.assertEquals
import org.junit.Test

class KalkulatorEstimasiTest {

    private val delta = 1e-9

    private fun rincian(h: HasilEstimasi, k: JenisKomponen) = h.rincian.first { it.komponen == k }

    @Test
    fun tes1_dinding4x3_denganSatuPintu_luasBersih10koma11() {
        val denah = Denah(
            ruangan = listOf(Ruangan(1, "Kamar", 0.0, 0.0, 4.0, 3.0)),
            dinding = listOf(Dinding(1, 0.0, 0.0, 4.0, 0.0, 0.15, 3.0)),
            pintu = listOf(Pintu(1, 1, 2.0, 0.9, 2.1)),
            jendela = emptyList(),
            sudutAtap = 30.0,
        )
        val h = KalkulatorEstimasi.hitung(denah, DataUji.pilihanContoh)
        assertEquals(10.11, rincian(h, JenisKomponen.DINDING).kuantitas, 0.001)
    }

    @Test
    fun tes2_ruangan4x3_luasLantai12() {
        val denah = Denah(
            ruangan = listOf(Ruangan(1, "Kamar", 0.0, 0.0, 4.0, 3.0)),
            dinding = emptyList(),
            pintu = emptyList(),
            jendela = emptyList(),
            sudutAtap = 30.0,
        )
        val h = KalkulatorEstimasi.hitung(denah, DataUji.pilihanContoh)
        assertEquals(12.0, rincian(h, JenisKomponen.LANTAI).kuantitas, delta)
    }

    @Test
    fun tes3_denahSeluas12m2_sudutAtap30_luasAtap13koma86() {
        val denah = Denah(
            ruangan = listOf(Ruangan(1, "Kamar", 0.0, 0.0, 4.0, 3.0)),
            dinding = emptyList(),
            pintu = emptyList(),
            jendela = emptyList(),
            sudutAtap = 30.0,
        )
        val h = KalkulatorEstimasi.hitung(denah, DataUji.pilihanContoh)
        assertEquals(13.86, rincian(h, JenisKomponen.ATAP).kuantitas, 0.01)
    }

    @Test
    fun tes4_pintu3Unit_tidakBergantungUkuran() {
        val denah = Denah(
            ruangan = emptyList(),
            dinding = listOf(Dinding(1, 0.0, 0.0, 10.0, 0.0, 0.15, 3.0)),
            pintu = listOf(
                Pintu(1, 1, 1.0, 0.8, 2.0),
                Pintu(2, 1, 3.0, 0.9, 2.1),
                Pintu(3, 1, 5.0, 1.0, 2.2),
            ),
            jendela = emptyList(),
            sudutAtap = 30.0,
        )
        val h = KalkulatorEstimasi.hitung(denah, DataUji.pilihanContoh)
        assertEquals(3.0, rincian(h, JenisKomponen.PINTU).kuantitas, delta)
        assertEquals(1_350_000L, rincian(h, JenisKomponen.PINTU).subtotal)
    }

    @Test
    fun tes5_totalBiaya_subtotalDikalikanSatuKomaNolLima() {
        val h = KalkulatorEstimasi.hitung(
            DataUji.denahSatuRuangan(), DataUji.pilihanContoh, faktorCadangan = 0.05,
        )
        val expectedTotal = KalkulatorEstimasi.kaliUang(1.05, h.subtotal)
        assertEquals(expectedTotal, h.totalBiaya)
    }

    @Test(expected = IllegalArgumentException::class)
    fun tes6_ukuranNolAtauNegatifDitolak() {
        val denahSalah = Denah(
            ruangan = listOf(Ruangan(1, "Salah", 0.0, 0.0, -4.0, 3.0)),
            dinding = emptyList(), pintu = emptyList(), jendela = emptyList(),
        )
        KalkulatorEstimasi.hitung(denahSalah, DataUji.pilihanContoh)
    }

    @Test
    fun rincian_urutDanMemuatNamaMaterialSatuanDanHarga() {
        val h = KalkulatorEstimasi.hitung(DataUji.denahSatuRuangan(), DataUji.pilihanContoh)
        assertEquals(
            listOf(
                JenisKomponen.DINDING, JenisKomponen.PINTU, JenisKomponen.JENDELA,
                JenisKomponen.LANTAI, JenisKomponen.ATAP,
            ),
            h.rincian.map { it.komponen },
        )
        val dinding = h.rincian.first()
        assertEquals("Bata merah 1/2 batu", dinding.namaMaterial)
        assertEquals(SatuanHarga.M2, dinding.satuan)
        assertEquals(63_000L, dinding.hargaSatuan)
    }

    @Test(expected = IllegalArgumentException::class)
    fun komponenBelumDipilih_error() {
        val kurang = DataUji.pilihanContoh - JenisKomponen.PINTU
        KalkulatorEstimasi.hitung(DataUji.denahSatuRuangan(), kurang)
    }

    @Test(expected = IllegalArgumentException::class)
    fun satuanDindingBukanM2_error() {
        val salah = DataUji.pilihanContoh +
            (JenisKomponen.DINDING to PilihanMaterial("Bata merah", SatuanHarga.UNIT, 63_000))
        KalkulatorEstimasi.hitung(DataUji.denahSatuRuangan(), salah)
    }
}
