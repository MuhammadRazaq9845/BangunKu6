package com.example.bangunku.domain

import com.example.bangunku.data.DataAwal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Satu-satunya tes yang bergantung pada bentuk DataAwal. Diasumsikan:
 *   DataAwal.TEMPLATE_AWAL : List<...>
 *   DataAwal.rencanakan(template) : DenahLengkap
 * Sesuaikan dua baris di bawah bila tanda tangannya berbeda.
 * Sengaja tidak mengunci angka total (belum diverifikasi manual).
 */
class TemplateBawaanTest {

    @Test
    fun adaTigaTemplateBawaan() {
        assertEquals(3, DataAwal.TEMPLATE_AWAL.size)
    }

    @Test
    fun semuaTemplateBawaan_tidakErrorDanTotalPositif() {
        DataAwal.TEMPLATE_AWAL.forEach { template ->
            val denah = template.keDomainDenah()
            val h = KalkulatorEstimasi.hitung(denah, DataUji.pilihanContoh)
            assertTrue("total harus > 0", h.total > 0L)
            assertTrue("semua subtotal > 0", h.rincian.all { it.subtotal > 0L })
        }
    }
}

private fun DataAwal.TemplateAwal.keDomainDenah(): Denah {
    val rencana = DataAwal.rencanakan(this)
    return Denah(
        ruangan = ruangan.mapIndexed { index, r ->
            Ruangan(id = index + 1L, nama = r.nama, x = r.x, y = r.y, panjang = r.panjang, lebar = r.lebar)
        },
        dinding = rencana.dinding.mapIndexed { index, d ->
            Dinding(id = index + 1L, x1 = d.x1, y1 = d.y1, x2 = d.x2, y2 = d.y2, tebal = 0.15, tinggi = 3.0)
        },
        pintu = rencana.pintu.mapIndexed { index, p ->
            Pintu(id = index + 1L, dindingId = p.indeksDinding + 1L, posisi = p.posisi, lebar = 0.9, tinggi = 2.1)
        },
        jendela = rencana.jendela.mapIndexed { index, j ->
            Jendela(id = index + 1L, dindingId = j.indeksDinding + 1L, posisi = j.posisi, lebar = 1.2, tinggi = 1.0)
        },
    )
}
