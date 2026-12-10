package com.example.bangunku.ui.editor

import com.example.bangunku.data.JenisRuangan
import com.example.bangunku.domain.Ruangan
import java.math.BigDecimal
import java.math.RoundingMode

object GeometriRuangan {

    fun snap(nilai: Double, langkah: Double = 0.1): Double =
        BigDecimal.valueOf(nilai)
            .divide(BigDecimal.valueOf(langkah), 0, RoundingMode.HALF_UP)
            .multiply(BigDecimal.valueOf(langkah))
            .setScale(2, RoundingMode.HALF_UP)
            .toDouble()

    fun tumpangTindih(a: Ruangan, b: Ruangan): Boolean {
        if (a.id != 0L && a.id == b.id) return false
        val irisX = maxOf(0.0, minOf(a.x + a.panjang, b.x + b.panjang) - maxOf(a.x, b.x))
        val irisY = maxOf(0.0, minOf(a.y + a.lebar, b.y + b.lebar) - maxOf(a.y, b.y))
        return (irisX * irisY) > 1e-9
    }

    fun cariDaftarTumpangTindih(daftar: List<Ruangan>): Set<Long> {
        val hasil = mutableSetOf<Long>()
        for (i in daftar.indices) {
            for (j in i + 1 until daftar.size) {
                if (tumpangTindih(daftar[i], daftar[j])) {
                    hasil.add(daftar[i].id)
                    hasil.add(daftar[j].id)
                }
            }
        }
        return hasil
    }

    fun cariTempatKosong(daftar: List<Ruangan>, panjang: Double, lebar: Double): Pair<Double, Double> {
        if (daftar.isEmpty()) return 0.0 to 0.0

        val xMin = snap(daftar.minOf { it.x })
        val xMax = snap(daftar.maxOf { it.x + it.panjang })
        val yMin = snap(daftar.minOf { it.y })
        val yMax = snap(daftar.maxOf { it.y + it.lebar })

        val langkah = 0.5
        var currentY = yMin
        while (currentY <= yMax + 1e-9) {
            var currentX = xMin
            while (currentX <= xMax + 1e-9) {
                val kandidat = Ruangan(id = -1L, nama = "", x = currentX, y = currentY, panjang = panjang, lebar = lebar)
                if (daftar.none { tumpangTindih(kandidat, it) }) {
                    return currentX to currentY
                }
                currentX = snap(currentX + langkah)
            }
            currentY = snap(currentY + langkah)
        }

        return xMax to yMin
    }

    fun jarakKeKiri(ruangan: Ruangan, daftar: List<Ruangan>): Double? {
        val kandidatKiri = daftar.filter { other ->
            other.id != ruangan.id &&
                other.x + other.panjang <= ruangan.x + 1e-9 &&
                maxOf(0.0, minOf(ruangan.y + ruangan.lebar, other.y + other.lebar) - maxOf(ruangan.y, other.y)) > 1e-9
        }
        if (kandidatKiri.isEmpty()) return null
        val terdekat = kandidatKiri.maxByOrNull { it.x + it.panjang } ?: return null
        val gap = ruangan.x - (terdekat.x + terdekat.panjang)
        return snap(maxOf(0.0, gap))
    }

    fun geserKeJarak(ruangan: Ruangan, daftar: List<Ruangan>, jarakBaru: Double): Double {
        val kandidatKiri = daftar.filter { other ->
            other.id != ruangan.id &&
                other.x + other.panjang <= ruangan.x + 1e-9 &&
                maxOf(0.0, minOf(ruangan.y + ruangan.lebar, other.y + other.lebar) - maxOf(ruangan.y, other.y)) > 1e-9
        }
        val terdekat = kandidatKiri.maxByOrNull { it.x + it.panjang } ?: return snap(ruangan.x)
        return snap(terdekat.x + terdekat.panjang + jarakBaru)
    }

    fun ukuranDefaultDanNama(jenis: JenisRuangan, jumlahSejenis: Int): Pair<Pair<Double, Double>, String> {
        val nomor = jumlahSejenis + 1
        val (ukuran, namaLabel) = when (jenis) {
            JenisRuangan.KAMAR_TIDUR -> (3.0 to 3.0) to "Kamar tidur"
            JenisRuangan.KAMAR_MANDI_WC -> (2.0 to 1.5) to "Kamar mandi/WC"
            JenisRuangan.DAPUR -> (2.0 to 1.5) to "Dapur"
            JenisRuangan.RUANG_TAMU -> (4.0 to 3.0) to "Ruang tamu"
            JenisRuangan.KORIDOR -> (3.0 to 1.0) to "Koridor"
            JenisRuangan.LAINNYA -> (3.0 to 3.0) to "Lainnya"
        }
        return ukuran to "$namaLabel $nomor"
    }

    fun parseMeter(teks: String, izinkanNol: Boolean = false): Double? {
        val bersih = teks.trim().replace(',', '.')
        val nilai = bersih.toDoubleOrNull() ?: return null
        val valid = if (izinkanNol) nilai >= 0.0 else nilai > 0.0
        if (!valid) return null
        return BigDecimal.valueOf(nilai).setScale(2, RoundingMode.HALF_UP).toDouble()
    }
}
