package com.example.bangunku.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

class SinkronDindingGeserTest {

    private val eps = 1e-6

    private fun cocokKoordinat(
        d: DindingEntity,
        x1: Double,
        y1: Double,
        x2: Double,
        y2: Double,
    ): Boolean =
        abs(min(d.x1, d.x2) - x1) < eps &&
            abs(min(d.y1, d.y2) - y1) < eps &&
            abs(max(d.x1, d.x2) - x2) < eps &&
            abs(max(d.y1, d.y2) - y2) < eps

    private fun cariDinding(
        daftar: List<DindingEntity>,
        x1: Double,
        y1: Double,
        x2: Double,
        y2: Double,
    ): DindingEntity = daftar.first { cocokKoordinat(it, x1, y1, x2, y2) }

    @Test
    fun kasusA_geserSeluruhnya_pertahankanTebalTinggiDanBukaanEksklusif() {
        val denahId = 1L
        val ro = RuanganEntity(
            id = 1L,
            denahId = denahId,
            nama = "R",
            jenis = JenisRuangan.RUANG_TAMU,
            x = 0.0,
            y = 0.0,
            panjang = 4.0,
            lebar = 3.0,
        )
        val rn = ro.copy(x = 2.0, y = 1.0)

        val dindingLama = listOf(
            DindingEntity(id = 1L, denahId = denahId, x1 = 0.0, y1 = 0.0, x2 = 4.0, y2 = 0.0, tebal = 0.25, tinggi = 3.0),
            DindingEntity(id = 2L, denahId = denahId, x1 = 0.0, y1 = 3.0, x2 = 4.0, y2 = 3.0, tebal = 0.20, tinggi = 3.5),
            DindingEntity(id = 3L, denahId = denahId, x1 = 0.0, y1 = 0.0, x2 = 0.0, y2 = 3.0, tebal = 0.20, tinggi = 3.5),
            DindingEntity(id = 4L, denahId = denahId, x1 = 4.0, y1 = 0.0, x2 = 4.0, y2 = 3.0, tebal = 0.20, tinggi = 3.5),
        )
        val pintuLama = listOf(
            PintuEntity(id = 10L, denahId = denahId, dindingId = 2L, posisi = 1.0, lebar = 0.9, tinggi = 2.1),
        )
        val jendelaLama = listOf(
            JendelaEntity(id = 20L, denahId = denahId, dindingId = 4L, posisi = 1.5, lebar = 1.2, tinggi = 1.0),
        )

        val denah = DenahLengkap(
            denah = DenahEntity(id = denahId),
            ruangan = listOf(rn),
            dinding = dindingLama,
            pintu = pintuLama,
            jendela = jendelaLama,
        )

        val hasil = SinkronDinding.hitung(denah, ruanganLama = ro)

        assertEquals(4, hasil.dinding.size)

        val atas = cariDinding(hasil.dinding, 2.0, 1.0, 6.0, 1.0)
        assertEquals(0.25, atas.tebal, eps)
        assertEquals(3.0, atas.tinggi, eps)

        val bawah = cariDinding(hasil.dinding, 2.0, 4.0, 6.0, 4.0)
        assertEquals(0.20, bawah.tebal, eps)
        assertEquals(3.5, bawah.tinggi, eps)

        val kiri = cariDinding(hasil.dinding, 2.0, 1.0, 2.0, 4.0)
        assertEquals(0.20, kiri.tebal, eps)
        assertEquals(3.5, kiri.tinggi, eps)

        val kanan = cariDinding(hasil.dinding, 6.0, 1.0, 6.0, 4.0)
        assertEquals(0.20, kanan.tebal, eps)
        assertEquals(3.5, kanan.tinggi, eps)

        assertEquals(1, hasil.pintu.size)
        val pintu = hasil.pintu.single()
        assertTrue(cocokKoordinat(hasil.dinding[pintu.indeksDinding], 2.0, 4.0, 6.0, 4.0))
        assertEquals(1.0, pintu.posisi, eps)
        assertEquals(0.9, pintu.lebar, eps)
        assertEquals(2.1, pintu.tinggi, eps)

        assertEquals(1, hasil.jendela.size)
        val jendela = hasil.jendela.single()
        assertTrue(cocokKoordinat(hasil.dinding[jendela.indeksDinding], 6.0, 1.0, 6.0, 4.0))
        assertEquals(1.5, jendela.posisi, eps)
        assertEquals(1.2, jendela.lebar, eps)
        assertEquals(1.0, jendela.tinggi, eps)
    }

    @Test
    fun kasusB_perbesarKeKanan_dindingKananDanJendelaIkutBergeser() {
        val denahId = 1L
        val ro = RuanganEntity(
            id = 1L,
            denahId = denahId,
            nama = "R",
            jenis = JenisRuangan.RUANG_TAMU,
            x = 0.0,
            y = 0.0,
            panjang = 4.0,
            lebar = 3.0,
        )
        val rn = ro.copy(panjang = 6.0)

        val dindingLama = listOf(
            DindingEntity(id = 1L, denahId = denahId, x1 = 0.0, y1 = 0.0, x2 = 4.0, y2 = 0.0, tebal = 0.20, tinggi = 3.5),
            DindingEntity(id = 2L, denahId = denahId, x1 = 0.0, y1 = 3.0, x2 = 4.0, y2 = 3.0, tebal = 0.20, tinggi = 3.5),
            DindingEntity(id = 3L, denahId = denahId, x1 = 0.0, y1 = 0.0, x2 = 0.0, y2 = 3.0, tebal = 0.20, tinggi = 3.5),
            DindingEntity(id = 4L, denahId = denahId, x1 = 4.0, y1 = 0.0, x2 = 4.0, y2 = 3.0, tebal = 0.30, tinggi = 3.2),
        )
        val jendelaLama = listOf(
            JendelaEntity(id = 20L, denahId = denahId, dindingId = 4L, posisi = 1.5, lebar = 1.2, tinggi = 1.0),
        )

        val denah = DenahLengkap(
            denah = DenahEntity(id = denahId),
            ruangan = listOf(rn),
            dinding = dindingLama,
            pintu = emptyList(),
            jendela = jendelaLama,
        )

        val hasil = SinkronDinding.hitung(denah, ruanganLama = ro)

        val kanan = cariDinding(hasil.dinding, 6.0, 0.0, 6.0, 3.0)
        assertEquals(0.30, kanan.tebal, eps)
        assertEquals(3.2, kanan.tinggi, eps)

        assertEquals(1, hasil.jendela.size)
        val jendela = hasil.jendela.single()
        assertTrue(cocokKoordinat(hasil.dinding[jendela.indeksDinding], 6.0, 0.0, 6.0, 3.0))
        assertEquals(1.5, jendela.posisi, eps)

        val atas = cariDinding(hasil.dinding, 0.0, 0.0, 6.0, 0.0)
        assertEquals(0.20, atas.tebal, eps)
        assertEquals(3.5, atas.tinggi, eps)
    }

    @Test
    fun kasusC_perkecil_bukaanTidakMuatDibuang() {
        val denahId = 1L
        val ro = RuanganEntity(
            id = 1L,
            denahId = denahId,
            nama = "R",
            jenis = JenisRuangan.RUANG_TAMU,
            x = 0.0,
            y = 0.0,
            panjang = 4.0,
            lebar = 3.0,
        )
        val rn = ro.copy(panjang = 3.0)

        val dindingLama = listOf(
            DindingEntity(id = 1L, denahId = denahId, x1 = 0.0, y1 = 0.0, x2 = 4.0, y2 = 0.0, tebal = 0.20, tinggi = 3.5),
            DindingEntity(id = 2L, denahId = denahId, x1 = 0.0, y1 = 3.0, x2 = 4.0, y2 = 3.0, tebal = 0.20, tinggi = 3.5),
            DindingEntity(id = 3L, denahId = denahId, x1 = 0.0, y1 = 0.0, x2 = 0.0, y2 = 3.0, tebal = 0.20, tinggi = 3.5),
            DindingEntity(id = 4L, denahId = denahId, x1 = 4.0, y1 = 0.0, x2 = 4.0, y2 = 3.0, tebal = 0.20, tinggi = 3.5),
        )
        val pintuLama = listOf(
            PintuEntity(id = 10L, denahId = denahId, dindingId = 1L, posisi = 3.5, lebar = 0.9, tinggi = 2.1),
            PintuEntity(id = 11L, denahId = denahId, dindingId = 1L, posisi = 1.0, lebar = 0.9, tinggi = 2.1),
        )

        val denah = DenahLengkap(
            denah = DenahEntity(id = denahId),
            ruangan = listOf(rn),
            dinding = dindingLama,
            pintu = pintuLama,
            jendela = emptyList(),
        )

        val hasil = SinkronDinding.hitung(denah, ruanganLama = ro)

        assertEquals(1, hasil.pintu.size)
        val pintu = hasil.pintu.single()
        assertTrue(cocokKoordinat(hasil.dinding[pintu.indeksDinding], 0.0, 0.0, 3.0, 0.0))
        assertEquals(1.0, pintu.posisi, eps)
    }

    @Test
    fun kasusD_dindingBersamaTetapDiTempat() {
        val denahId = 1L
        val aLama = RuanganEntity(
            id = 1L,
            denahId = denahId,
            nama = "A",
            jenis = JenisRuangan.RUANG_TAMU,
            x = 0.0,
            y = 0.0,
            panjang = 4.0,
            lebar = 3.0,
        )
        val b = RuanganEntity(
            id = 2L,
            denahId = denahId,
            nama = "B",
            jenis = JenisRuangan.KAMAR_TIDUR,
            x = 4.0,
            y = 0.0,
            panjang = 3.0,
            lebar = 3.0,
        )

        val denahAwal = DenahLengkap(
            denah = DenahEntity(id = denahId),
            ruangan = listOf(aLama, b),
            dinding = emptyList(),
            pintu = emptyList(),
            jendela = emptyList(),
        )
        val dindingLama = SinkronDinding.hitung(denahAwal).dinding.mapIndexed { idx, d ->
            d.copy(id = idx + 1L)
        }
        val dindingBersama = cariDinding(dindingLama, 4.0, 0.0, 4.0, 3.0)
        val pintuLama = listOf(
            PintuEntity(
                id = 10L,
                denahId = denahId,
                dindingId = dindingBersama.id,
                posisi = 1.5,
                lebar = 0.9,
                tinggi = 2.1,
            ),
        )

        val aBaru = aLama.copy(y = 5.0)
        val denahSesudahGeser = DenahLengkap(
            denah = DenahEntity(id = denahId),
            ruangan = listOf(aBaru, b),
            dinding = dindingLama,
            pintu = pintuLama,
            jendela = emptyList(),
        )

        val hasil = SinkronDinding.hitung(denahSesudahGeser, ruanganLama = aLama)

        assertEquals(1, hasil.pintu.size)
        val pintu = hasil.pintu.single()
        assertTrue(cocokKoordinat(hasil.dinding[pintu.indeksDinding], 4.0, 0.0, 4.0, 3.0))
        assertEquals(1.5, pintu.posisi, eps)
    }

    @Test
    fun kasusE_geometriSama_identikDenganTanpaRuanganLama() {
        val denahId = 1L
        val r = RuanganEntity(
            id = 1L,
            denahId = denahId,
            nama = "Ruang Tamu",
            jenis = JenisRuangan.RUANG_TAMU,
            x = 0.0,
            y = 0.0,
            panjang = 4.0,
            lebar = 3.0,
        )
        val dindingLama = listOf(
            DindingEntity(id = 1L, denahId = denahId, x1 = 0.0, y1 = 0.0, x2 = 4.0, y2 = 0.0, tebal = 0.25, tinggi = 3.0),
            DindingEntity(id = 2L, denahId = denahId, x1 = 0.0, y1 = 3.0, x2 = 4.0, y2 = 3.0, tebal = 0.20, tinggi = 3.5),
            DindingEntity(id = 3L, denahId = denahId, x1 = 0.0, y1 = 0.0, x2 = 0.0, y2 = 3.0, tebal = 0.20, tinggi = 3.5),
            DindingEntity(id = 4L, denahId = denahId, x1 = 4.0, y1 = 0.0, x2 = 4.0, y2 = 3.0, tebal = 0.20, tinggi = 3.5),
        )
        val pintuLama = listOf(
            PintuEntity(id = 10L, denahId = denahId, dindingId = 2L, posisi = 1.0, lebar = 0.9, tinggi = 2.1),
        )
        val denah = DenahLengkap(
            denah = DenahEntity(id = denahId),
            ruangan = listOf(r),
            dinding = dindingLama,
            pintu = pintuLama,
            jendela = emptyList(),
        )

        val tanpaLama = SinkronDinding.hitung(denah)
        val samaPersis = SinkronDinding.hitung(denah, ruanganLama = r.copy())
        val bedaNama = SinkronDinding.hitung(denah, ruanganLama = r.copy(nama = "Nama Lama"))

        assertEquals(tanpaLama, samaPersis)
        assertEquals(tanpaLama, bedaNama)
    }
}
