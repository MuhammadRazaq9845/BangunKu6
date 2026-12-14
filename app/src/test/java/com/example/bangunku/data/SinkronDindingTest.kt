package com.example.bangunku.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SinkronDindingTest {

    @Test
    fun idempoten_pada3Template() {
        DataAwal.TEMPLATE_AWAL.forEach { template ->
            val rencana = DataAwal.rencanakan(template)
            val denahId = 1L
            val denahLengkap = DenahLengkap(
                denah = DenahEntity(id = denahId),
                ruangan = template.ruangan.mapIndexed { i, r ->
                    RuanganEntity(
                        id = i + 1L,
                        denahId = denahId,
                        nama = r.nama,
                        jenis = r.jenis,
                        x = r.x,
                        y = r.y,
                        panjang = r.panjang,
                        lebar = r.lebar,
                    )
                },
                dinding = rencana.dinding.mapIndexed { i, d ->
                    DindingEntity(
                        id = i + 1L,
                        denahId = denahId,
                        x1 = d.x1,
                        y1 = d.y1,
                        x2 = d.x2,
                        y2 = d.y2,
                        tebal = 0.15,
                        tinggi = 3.0,
                    )
                },
                pintu = rencana.pintu.mapIndexed { i, p ->
                    PintuEntity(
                        id = i + 1L,
                        denahId = denahId,
                        dindingId = p.indeksDinding + 1L,
                        posisi = p.posisi,
                        lebar = 0.9,
                        tinggi = 2.1,
                    )
                },
                jendela = rencana.jendela.mapIndexed { i, j ->
                    JendelaEntity(
                        id = i + 1L,
                        denahId = denahId,
                        dindingId = j.indeksDinding + 1L,
                        posisi = j.posisi,
                        lebar = 1.2,
                        tinggi = 1.0,
                    )
                },
            )

            val hasil = SinkronDinding.hitung(denahLengkap)
            assertTrue(
                "Idempoten gagal untuk template ${template.nama}",
                SinkronDinding.samaDenganTersimpan(denahLengkap, hasil)
            )
        }
    }

    @Test
    fun duaRuangan3x3Bersebelahan_tepatSatuDindingDiX3_total7Dinding() {
        val denahId = 1L
        val ruangan = listOf(
            RuanganEntity(id = 1, denahId = denahId, nama = "R1", jenis = JenisRuangan.RUANG_TAMU, x = 0.0, y = 0.0, panjang = 3.0, lebar = 3.0),
            RuanganEntity(id = 2, denahId = denahId, nama = "R2", jenis = JenisRuangan.KAMAR_TIDUR, x = 3.0, y = 0.0, panjang = 3.0, lebar = 3.0),
        )
        val denahLengkap = DenahLengkap(
            denah = DenahEntity(id = denahId),
            ruangan = ruangan,
            dinding = emptyList(),
            pintu = emptyList(),
            jendela = emptyList(),
        )

        val hasil = SinkronDinding.hitung(denahLengkap)
        assertEquals(7, hasil.dinding.size)

        val dindingDiX3 = hasil.dinding.filter { d ->
            d.x1 == 3.0 && d.x2 == 3.0 && d.y1 == 0.0 && d.y2 == 3.0
        }
        assertEquals(1, dindingDiX3.size)
    }

    @Test
    fun pembulatan_ruanganX11Panjang22DanRuanganX33_satuDindingDiX33() {
        val denahId = 1L
        val ruangan = listOf(
            RuanganEntity(id = 1, denahId = denahId, nama = "R1", jenis = JenisRuangan.RUANG_TAMU, x = 1.1, y = 0.0, panjang = 2.2, lebar = 3.0),
            RuanganEntity(id = 2, denahId = denahId, nama = "R2", jenis = JenisRuangan.KAMAR_TIDUR, x = 3.3, y = 0.0, panjang = 2.2, lebar = 3.0),
        )
        val denahLengkap = DenahLengkap(
            denah = DenahEntity(id = denahId),
            ruangan = ruangan,
            dinding = emptyList(),
            pintu = emptyList(),
            jendela = emptyList(),
        )

        val hasil = SinkronDinding.hitung(denahLengkap)
        val dindingDiX33 = hasil.dinding.filter { d ->
            d.x1 == 3.3 && d.x2 == 3.3 && d.y1 == 0.0 && d.y2 == 3.0
        }
        assertEquals(1, dindingDiX33.size)
    }

    @Test
    fun ruangan6x3_pintuDiDindingBawahPosisi3_perubahanPanjang() {
        val denahId = 1L
        val r6x3 = RuanganEntity(id = 1, denahId = denahId, nama = "R", jenis = JenisRuangan.RUANG_TAMU, x = 0.0, y = 0.0, panjang = 6.0, lebar = 3.0)
        val denahAwal = DenahLengkap(
            denah = DenahEntity(id = denahId),
            ruangan = listOf(r6x3),
            dinding = emptyList(),
            pintu = emptyList(),
            jendela = emptyList(),
        )
        val hasilAwal = SinkronDinding.hitung(denahAwal)
        val idxDindingBawah = hasilAwal.dinding.indexOfFirst { d -> d.y1 == 3.0 && d.y2 == 3.0 }
        assertTrue(idxDindingBawah >= 0)

        val dindingList = hasilAwal.dinding.mapIndexed { i, d -> d.copy(id = i + 1L) }
        val pintuList = listOf(PintuEntity(id = 10, denahId = denahId, dindingId = idxDindingBawah + 1L, posisi = 3.0, lebar = 0.9))

        // Case A: panjang becomes 8 -> door stays at pos 3
        val r8x3 = r6x3.copy(panjang = 8.0)
        val denahPanjang8 = DenahLengkap(
            denah = DenahEntity(id = denahId),
            ruangan = listOf(r8x3),
            dinding = dindingList,
            pintu = pintuList,
            jendela = emptyList(),
        )
        val hasilPanjang8 = SinkronDinding.hitung(denahPanjang8)
        assertEquals(1, hasilPanjang8.pintu.size)
        assertEquals(3.0, hasilPanjang8.pintu[0].posisi, 1e-6)

        // Case B: panjang becomes 2 -> door discarded
        val r2x3 = r6x3.copy(panjang = 2.0)
        val denahPanjang2 = DenahLengkap(
            denah = DenahEntity(id = denahId),
            ruangan = listOf(r2x3),
            dinding = dindingList,
            pintu = pintuList,
            jendela = emptyList(),
        )
        val hasilPanjang2 = SinkronDinding.hitung(denahPanjang2)
        assertEquals(0, hasilPanjang2.pintu.size)
    }

    @Test
    fun pewarisanTebalTinggi() {
        val denahId = 1L
        val r = RuanganEntity(id = 1, denahId = denahId, nama = "R", jenis = JenisRuangan.RUANG_TAMU, x = 0.0, y = 0.0, panjang = 4.0, lebar = 3.0)

        // Case 1: Matching geometry inherits 0.2 / 2.8
        val oldWallMatch = DindingEntity(id = 10L, denahId = denahId, x1 = 0.0, y1 = 0.0, x2 = 4.0, y2 = 0.0, tebal = 0.2, tinggi = 2.8)
        val denahWithMatch = DenahLengkap(
            denah = DenahEntity(id = denahId),
            ruangan = listOf(r),
            dinding = listOf(oldWallMatch),
            pintu = emptyList(),
            jendela = emptyList(),
        )
        val hasilMatch = SinkronDinding.hitung(denahWithMatch)
        val wallTop = hasilMatch.dinding.first { it.y1 == 0.0 && it.y2 == 0.0 }
        assertEquals(0.2, wallTop.tebal, 1e-6)
        assertEquals(2.8, wallTop.tinggi, 1e-6)

        // Case 2: Non-matching geometry inherits from first old wall
        val oldWallNonMatch = DindingEntity(id = 11L, denahId = denahId, x1 = 10.0, y1 = 10.0, x2 = 14.0, y2 = 10.0, tebal = 0.2, tinggi = 2.8)
        val denahWithNonMatch = DenahLengkap(
            denah = DenahEntity(id = denahId),
            ruangan = listOf(r),
            dinding = listOf(oldWallNonMatch),
            pintu = emptyList(),
            jendela = emptyList(),
        )
        val hasilNonMatch = SinkronDinding.hitung(denahWithNonMatch)
        hasilNonMatch.dinding.forEach { d ->
            assertEquals(0.2, d.tebal, 1e-6)
            assertEquals(2.8, d.tinggi, 1e-6)
        }

        // Case 3: Empty old walls inherits default 0.15 / 3.0
        val denahEmptyWalls = DenahLengkap(
            denah = DenahEntity(id = denahId),
            ruangan = listOf(r),
            dinding = emptyList(),
            pintu = emptyList(),
            jendela = emptyList(),
        )
        val hasilEmpty = SinkronDinding.hitung(denahEmptyWalls)
        hasilEmpty.dinding.forEach { d ->
            assertEquals(0.15, d.tebal, 1e-6)
            assertEquals(3.0, d.tinggi, 1e-6)
        }
    }

    @Test
    fun denahKosong_tanpaDindingDanBukaan() {
        val denahLengkap = DenahLengkap(
            denah = DenahEntity(id = 1L),
            ruangan = emptyList(),
            dinding = emptyList(),
            pintu = emptyList(),
            jendela = emptyList(),
        )
        val hasil = SinkronDinding.hitung(denahLengkap)
        assertTrue(hasil.dinding.isEmpty())
        assertTrue(hasil.pintu.isEmpty())
        assertTrue(hasil.jendela.isEmpty())
    }

    @Test
    fun bukaanTidakMuat_dibatalkan() {
        val denahId = 1L
        val oldWall = DindingEntity(id = 1L, denahId = denahId, x1 = 0.0, y1 = 0.0, x2 = 1.2, y2 = 0.0)
        val door = PintuEntity(id = 1L, denahId = denahId, dindingId = 1L, posisi = 0.6, lebar = 0.9)

        val rShort = RuanganEntity(id = 1L, denahId = denahId, nama = "R", jenis = JenisRuangan.RUANG_TAMU, x = 0.0, y = 0.0, panjang = 1.0, lebar = 3.0)
        val denah = DenahLengkap(
            denah = DenahEntity(id = denahId),
            ruangan = listOf(rShort),
            dinding = listOf(oldWall),
            pintu = listOf(door),
            jendela = emptyList(),
        )

        val hasil = SinkronDinding.hitung(denah)
        assertEquals(0, hasil.pintu.size)
    }

    @Test
    fun pewarisanAturan2_searahDanSegarisIrisanPanjang() {
        val denahId = 1L
        val r4x3 = RuanganEntity(id = 1, denahId = denahId, nama = "R", jenis = JenisRuangan.RUANG_TAMU, x = 0.0, y = 0.0, panjang = 4.0, lebar = 3.0)
        val oldTop = DindingEntity(id = 1, denahId = denahId, x1 = 0.0, y1 = 0.0, x2 = 4.0, y2 = 0.0, tebal = 0.2, tinggi = 2.8)
        val oldBottom = DindingEntity(id = 2, denahId = denahId, x1 = 0.0, y1 = 3.0, x2 = 4.0, y2 = 3.0, tebal = 0.1, tinggi = 2.5)

        val r6x3 = r4x3.copy(panjang = 6.0)
        val denahBaru = DenahLengkap(
            denah = DenahEntity(id = denahId),
            ruangan = listOf(r6x3),
            dinding = listOf(oldTop, oldBottom),
            pintu = emptyList(),
            jendela = emptyList(),
        )

        val hasil = SinkronDinding.hitung(denahBaru)
        val newTop = hasil.dinding.first { it.y1 == 0.0 && it.y2 == 0.0 }
        val newBottom = hasil.dinding.first { it.y1 == 3.0 && it.y2 == 3.0 }

        assertEquals(0.2, newTop.tebal, 1e-6)
        assertEquals(2.8, newTop.tinggi, 1e-6)

        assertEquals(0.1, newBottom.tebal, 1e-6)
        assertEquals(2.5, newBottom.tinggi, 1e-6)
    }

    @Test
    fun pewarisanAturan3_pasanganPalingSeringMuncul() {
        val denahId = 1L
        val w1 = DindingEntity(id = 1, denahId = denahId, x1 = 0.0, y1 = 0.0, x2 = 4.0, y2 = 0.0, tebal = 0.2, tinggi = 2.8)
        val w2 = DindingEntity(id = 2, denahId = denahId, x1 = 0.0, y1 = 3.0, x2 = 4.0, y2 = 3.0, tebal = 0.2, tinggi = 2.8)
        val w3 = DindingEntity(id = 3, denahId = denahId, x1 = 0.0, y1 = 0.0, x2 = 0.0, y2 = 3.0, tebal = 0.1, tinggi = 2.5)

        val rNew = RuanganEntity(id = 10, denahId = denahId, nama = "R", jenis = JenisRuangan.RUANG_TAMU, x = 10.0, y = 10.0, panjang = 3.0, lebar = 3.0)

        val denah = DenahLengkap(
            denah = DenahEntity(id = denahId),
            ruangan = listOf(rNew),
            dinding = listOf(w1, w2, w3),
            pintu = emptyList(),
            jendela = emptyList(),
        )

        val hasil = SinkronDinding.hitung(denah)
        hasil.dinding.forEach { d ->
            assertEquals(0.2, d.tebal, 1e-6)
            assertEquals(2.8, d.tinggi, 1e-6)
        }
    }
}
