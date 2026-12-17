package com.example.bangunku.domain

import com.example.bangunku.data.JenisKomponen
import kotlin.math.ceil
import kotlin.math.roundToLong

data class KebutuhanBeliMaterial(
    val komponen: JenisKomponen,
    val namaMaterial: String,
    val jumlahBeli: Long?,
    val satuanBeli: String,
    val jumlahTambahan: Long? = null,
    val satuanTambahan: String? = null,
    val luasFallbackM2: Double? = null,
    val keteranganRumus: String,
    val termasukCadangan: Boolean,
)

object KonversiSatuanMaterial {

    private val REGEX_UKURAN_CM = Regex("""(\d+)\s*[x×]\s*(\d+)""")

    fun hitung(
        item: RincianKomponen,
        faktorCadangan: Double = 0.05,
    ): KebutuhanBeliMaterial {
        val namaLower = item.namaMaterial.lowercase()
        val kuantitasAman = item.kuantitas.coerceAtLeast(0.0)
        val luasDenganCadangan = kuantitasAman * (1.0 + faktorCadangan)

        return when (item.komponen) {
            JenisKomponen.DINDING -> hitungDinding(item, namaLower, kuantitasAman, luasDenganCadangan)
            JenisKomponen.LANTAI -> hitungLantai(item, namaLower, kuantitasAman, luasDenganCadangan)
            JenisKomponen.ATAP -> hitungAtap(item, namaLower, kuantitasAman, luasDenganCadangan)
            JenisKomponen.PINTU -> KebutuhanBeliMaterial(
                komponen = JenisKomponen.PINTU,
                namaMaterial = item.namaMaterial,
                jumlahBeli = item.kuantitas.roundToLong().coerceAtLeast(0L),
                satuanBeli = "unit",
                keteranganRumus = "Sesuai jumlah pintu pada denah",
                termasukCadangan = false,
            )
            JenisKomponen.JENDELA -> KebutuhanBeliMaterial(
                komponen = JenisKomponen.JENDELA,
                namaMaterial = item.namaMaterial,
                jumlahBeli = item.kuantitas.roundToLong().coerceAtLeast(0L),
                satuanBeli = "unit",
                keteranganRumus = "Sesuai jumlah jendela pada denah",
                termasukCadangan = false,
            )
        }
    }

    fun hitungSemua(hasil: HasilEstimasi): List<KebutuhanBeliMaterial> =
        hasil.rincian.map { hitung(it, hasil.faktorCadangan) }

    private fun hitungDinding(
        item: RincianKomponen,
        namaLower: String,
        kuantitasAman: Double,
        luasDenganCadangan: Double,
    ): KebutuhanBeliMaterial = when {
        namaLower.contains("bata ringan") || namaLower.contains("hebel") -> KebutuhanBeliMaterial(
            komponen = JenisKomponen.DINDING,
            namaMaterial = item.namaMaterial,
            jumlahBeli = bulatkanAtas(kuantitasAman, luasDenganCadangan * 8.33),
            satuanBeli = "buah",
            keteranganRumus = "8,33 buah/m²",
            termasukCadangan = true,
        )
        namaLower.contains("batako") -> KebutuhanBeliMaterial(
            komponen = JenisKomponen.DINDING,
            namaMaterial = item.namaMaterial,
            jumlahBeli = bulatkanAtas(kuantitasAman, luasDenganCadangan * 12.5),
            satuanBeli = "buah",
            keteranganRumus = "12,5 buah/m²",
            termasukCadangan = true,
        )
        namaLower.contains("bata") -> KebutuhanBeliMaterial(
            komponen = JenisKomponen.DINDING,
            namaMaterial = item.namaMaterial,
            jumlahBeli = bulatkanAtas(kuantitasAman, luasDenganCadangan * 70.0),
            satuanBeli = "buah",
            keteranganRumus = "70 buah/m²",
            termasukCadangan = true,
        )
        else -> fallbackM2(item, luasDenganCadangan)
    }

    private fun hitungLantai(
        item: RincianKomponen,
        namaLower: String,
        kuantitasAman: Double,
        luasDenganCadangan: Double,
    ): KebutuhanBeliMaterial = when {
        namaLower.contains("40x40") || namaLower.contains("40 x 40") -> {
            val jumlahDus = bulatkanAtas(kuantitasAman, luasDenganCadangan / 0.96)
            KebutuhanBeliMaterial(
                komponen = JenisKomponen.LANTAI,
                namaMaterial = item.namaMaterial,
                jumlahBeli = jumlahDus,
                satuanBeli = "dus",
                jumlahTambahan = jumlahDus * 6L,
                satuanTambahan = "keping",
                keteranganRumus = "0,96 m²/dus (isi 6 keping)",
                termasukCadangan = true,
            )
        }
        namaLower.contains("50x50") || namaLower.contains("50 x 50") -> {
            val jumlahDus = bulatkanAtas(kuantitasAman, luasDenganCadangan / 1.0)
            KebutuhanBeliMaterial(
                komponen = JenisKomponen.LANTAI,
                namaMaterial = item.namaMaterial,
                jumlahBeli = jumlahDus,
                satuanBeli = "dus",
                jumlahTambahan = jumlahDus * 4L,
                satuanTambahan = "keping",
                keteranganRumus = "1 m²/dus (isi 4 keping)",
                termasukCadangan = true,
            )
        }
        namaLower.contains("60x60") || namaLower.contains("60 x 60") -> {
            val jumlahDus = bulatkanAtas(kuantitasAman, luasDenganCadangan / 1.44)
            KebutuhanBeliMaterial(
                komponen = JenisKomponen.LANTAI,
                namaMaterial = item.namaMaterial,
                jumlahBeli = jumlahDus,
                satuanBeli = "dus",
                jumlahTambahan = jumlahDus * 4L,
                satuanTambahan = "keping",
                keteranganRumus = "1,44 m²/dus (isi 4 keping)",
                termasukCadangan = true,
            )
        }
        else -> {
            val match = REGEX_UKURAN_CM.find(namaLower)
            val p = match?.groupValues?.get(1)?.toIntOrNull()
            val l = match?.groupValues?.get(2)?.toIntOrNull()
            if (p != null && l != null && p > 0 && l > 0) {
                val luasPerKeping = (p / 100.0) * (l / 100.0)
                KebutuhanBeliMaterial(
                    komponen = JenisKomponen.LANTAI,
                    namaMaterial = item.namaMaterial,
                    jumlahBeli = bulatkanAtas(kuantitasAman, luasDenganCadangan / luasPerKeping),
                    satuanBeli = "keping",
                    keteranganRumus = "Ukuran ${p}×${l} cm",
                    termasukCadangan = true,
                )
            } else {
                fallbackM2(item, luasDenganCadangan)
            }
        }
    }

    private fun hitungAtap(
        item: RincianKomponen,
        namaLower: String,
        kuantitasAman: Double,
        luasDenganCadangan: Double,
    ): KebutuhanBeliMaterial = when {
        namaLower.contains("metal") -> KebutuhanBeliMaterial(
            komponen = JenisKomponen.ATAP,
            namaMaterial = item.namaMaterial,
            jumlahBeli = bulatkanAtas(kuantitasAman, luasDenganCadangan * 1.62),
            satuanBeli = "lembar",
            keteranganRumus = "1,62 lembar/m²",
            termasukCadangan = true,
        )
        namaLower.contains("beton") -> KebutuhanBeliMaterial(
            komponen = JenisKomponen.ATAP,
            namaMaterial = item.namaMaterial,
            jumlahBeli = bulatkanAtas(kuantitasAman, luasDenganCadangan * 11.0),
            satuanBeli = "buah",
            keteranganRumus = "11 buah/m²",
            termasukCadangan = true,
        )
        namaLower.contains("keramik") -> KebutuhanBeliMaterial(
            komponen = JenisKomponen.ATAP,
            namaMaterial = item.namaMaterial,
            jumlahBeli = bulatkanAtas(kuantitasAman, luasDenganCadangan * 14.5),
            satuanBeli = "buah",
            keteranganRumus = "14,5 buah/m²",
            termasukCadangan = true,
        )
        else -> fallbackM2(item, luasDenganCadangan)
    }

    private fun bulatkanAtas(kuantitasAman: Double, nilai: Double): Long =
        if (kuantitasAman <= 0.0) 0L else ceil(nilai).toLong()

    private fun fallbackM2(
        item: RincianKomponen,
        luasDenganCadangan: Double,
    ): KebutuhanBeliMaterial = KebutuhanBeliMaterial(
        komponen = item.komponen,
        namaMaterial = item.namaMaterial,
        jumlahBeli = null,
        satuanBeli = "m²",
        luasFallbackM2 = luasDenganCadangan,
        keteranganRumus = "Satuan beli toko belum tersedia",
        termasukCadangan = true,
    )
}
