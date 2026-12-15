package com.example.bangunku.ui.editor

import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.abs

enum class JenisBukaan {
    PINTU,
    JENDELA,
}

data class BukaanTerpilih(
    val jenis: JenisBukaan,
    val id: Long,
)

data class HasilValidasiBukaan(
    val lebarError: String?,
    val tinggiError: String?,
    val posisiError: String?,
) {
    val valid: Boolean
        get() = lebarError == null && tinggiError == null && posisiError == null
}

object ValidasiBukaan {

    fun round2(value: Double): Double {
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).toDouble()
    }

    fun parseUkuran(teks: String): Double? {
        val bersih = teks.trim().replace(',', '.')
        val d = bersih.toDoubleOrNull() ?: return null
        if (d.isNaN() || d.isInfinite()) return null
        val dibulatkan = round2(d)
        if (dibulatkan <= 0.0) return null
        return dibulatkan
    }

    fun periksa(
        lebar: Double?,
        tinggi: Double?,
        posisi: Double?,
        panjangDinding: Double,
        tinggiDinding: Double,
        bukaanLain: List<Pair<Double, Double>>,
    ): HasilValidasiBukaan {
        val lebarError = when {
            lebar == null || lebar <= 0.0 -> "Lebar harus lebih dari 0"
            lebar > panjangDinding -> "Lebar melebihi panjang dinding"
            else -> null
        }

        val tinggiError = when {
            tinggi == null || tinggi <= 0.0 -> "Tinggi harus lebih dari 0"
            tinggi > tinggiDinding -> "Tinggi melebihi tinggi dinding"
            else -> null
        }

        val lebarValid = lebar != null && lebar > 0.0 && lebar <= panjangDinding

        val posisiError = when {
            posisi == null -> "Posisi tidak valid"
            lebarValid -> {
                when {
                    posisi - lebar / 2 < -1e-9 || posisi + lebar / 2 > panjangDinding + 1e-9 ->
                        "Bukaan keluar dari dinding"
                    bukaanLain.any { (p, w) ->
                        abs(posisi - p) < (lebar + w) / 2 - 1e-9
                    } -> "Bertabrakan dengan bukaan lain"
                    else -> null
                }
            }
            else -> null
        }

        return HasilValidasiBukaan(lebarError, tinggiError, posisiError)
    }

    fun cariPosisiKosong(
        panjangDinding: Double,
        lebar: Double,
        bukaanLain: List<Pair<Double, Double>>,
    ): Double? {
        if (lebar > panjangDinding + 1e-9) return null

        val kandidatSet = mutableSetOf<Double>()
        kandidatSet.add(round2(panjangDinding / 2))

        var k = 0
        while (true) {
            val p = round2(lebar / 2 + k * 0.05)
            if (p - lebar / 2 > panjangDinding + 1e-9) break
            kandidatSet.add(p)
            k++
            if (k > 10000) break
        }

        val validKandidat = kandidatSet.filter { p ->
            val res = periksa(lebar, 1.0, p, panjangDinding, 10.0, bukaanLain)
            res.posisiError == null && res.lebarError == null
        }

        if (validKandidat.isEmpty()) return null

        return validKandidat.minWithOrNull(
            compareBy<Double> { abs(it - panjangDinding / 2) }
                .thenBy { it }
        )
    }
}
