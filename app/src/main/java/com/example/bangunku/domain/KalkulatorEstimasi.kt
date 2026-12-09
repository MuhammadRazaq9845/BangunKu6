package com.example.bangunku.domain

import com.example.bangunku.data.JenisKomponen
import com.example.bangunku.data.SatuanHarga
import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.cos

object KalkulatorEstimasi {

    private val URUTAN = listOf(
        JenisKomponen.DINDING,
        JenisKomponen.PINTU,
        JenisKomponen.JENDELA,
        JenisKomponen.LANTAI,
        JenisKomponen.ATAP,
    )

    fun hitung(
        denah: Denah,
        pilihan: Map<JenisKomponen, PilihanMaterial>,
        faktorCadangan: Double = 0.05,
    ): HasilEstimasi {
        require(faktorCadangan >= 0.0) { "faktorCadangan tidak boleh negatif: $faktorCadangan" }

        val kurang = URUTAN.filter { it !in pilihan }
        require(kurang.isEmpty()) {
            "Material belum dipilih untuk komponen: ${kurang.joinToString(", ")}"
        }

        denah.ruangan.forEach {
            require(it.panjang > 0.0 && it.lebar > 0.0) {
                "Ukuran ruangan '${it.nama}' harus lebih dari nol: ${it.panjang} x ${it.lebar}"
            }
        }
        denah.dinding.forEach {
            require(it.panjang > 0.0 && it.tinggi > 0.0) {
                "Ukuran dinding ${it.id} harus lebih dari nol: panjang=${it.panjang}, tinggi=${it.tinggi}"
            }
        }
        denah.pintu.forEach {
            require(it.lebar > 0.0 && it.tinggi > 0.0) {
                "Ukuran pintu ${it.id} harus lebih dari nol: ${it.lebar} x ${it.tinggi}"
            }
        }
        denah.jendela.forEach {
            require(it.lebar > 0.0 && it.tinggi > 0.0) {
                "Ukuran jendela ${it.id} harus lebih dari nol: ${it.lebar} x ${it.tinggi}"
            }
        }

        val kuantitas = hitungKuantitas(denah)

        val rincian = URUTAN.map { komponen ->
            val material = pilihan.getValue(komponen)
            val expectedSatuan = satuanUntuk(komponen)
            require(material.satuan == expectedSatuan) {
                "Satuan material '${material.nama}' (${material.satuan}) tidak cocok untuk " +
                    "$komponen, seharusnya $expectedSatuan"
            }
            val q = kuantitas.getValue(komponen)
            RincianKomponen(
                komponen = komponen,
                namaMaterial = material.nama,
                kuantitas = q,
                satuan = material.satuan,
                hargaSatuan = material.hargaSatuan,
                subtotal = kaliUang(q, material.hargaSatuan),
            )
        }

        val subtotal = rincian.sumOf { it.subtotal }
        val totalBiaya = kaliUang(1.0 + faktorCadangan, subtotal)

        return HasilEstimasi(
            rincian = rincian,
            subtotal = subtotal,
            faktorCadangan = faktorCadangan,
            totalBiaya = totalBiaya,
        )
    }

    fun hitung(
        denah: Denah,
        pilihan: Map<JenisKomponen, PilihanMaterial>,
        asumsi: AsumsiRab,
    ): HasilEstimasi = hitung(denah, pilihan, asumsi.faktorCadangan)

    private fun satuanUntuk(komponen: JenisKomponen): SatuanHarga = when (komponen) {
        JenisKomponen.DINDING -> SatuanHarga.M2
        JenisKomponen.LANTAI -> SatuanHarga.M2
        JenisKomponen.ATAP -> SatuanHarga.M2
        JenisKomponen.PINTU -> SatuanHarga.UNIT
        JenisKomponen.JENDELA -> SatuanHarga.UNIT
    }

    private fun hitungKuantitas(denah: Denah): Map<JenisKomponen, Double> {
        val idDinding = denah.dinding.map { it.id }.toSet()
        denah.pintu.forEach {
            require(it.dindingId in idDinding) { "Pintu ${it.id} merujuk dinding ${it.dindingId} yang tidak ada" }
        }
        denah.jendela.forEach {
            require(it.dindingId in idDinding) { "Jendela ${it.id} merujuk dinding ${it.dindingId} yang tidak ada" }
        }

        val pintuPerDinding = denah.pintu.groupBy { it.dindingId }
        val jendelaPerDinding = denah.jendela.groupBy { it.dindingId }

        val luasDindingBersih = denah.dinding.sumOf { d ->
            val bruto = d.panjang * d.tinggi
            val bukaan = pintuPerDinding[d.id].orEmpty().sumOf { it.luas } +
                jendelaPerDinding[d.id].orEmpty().sumOf { it.luas }
            (bruto - bukaan).coerceAtLeast(0.0)
        }

        val luasLantai = denah.ruangan.sumOf { it.luas }

        val sudutRadian = Math.toRadians(denah.sudutAtap)
        val cosSudut = cos(sudutRadian)
        val luasAtap = if (cosSudut != 0.0) luasLantai / cosSudut else luasLantai

        return mapOf(
            JenisKomponen.DINDING to luasDindingBersih,
            JenisKomponen.PINTU to denah.pintu.size.toDouble(),
            JenisKomponen.JENDELA to denah.jendela.size.toDouble(),
            JenisKomponen.LANTAI to luasLantai,
            JenisKomponen.ATAP to luasAtap,
        )
    }

    internal fun kaliUang(kuantitas: Double, hargaSatuan: Long): Long =
        BigDecimal.valueOf(kuantitas).setScale(6, RoundingMode.HALF_UP)
            .multiply(BigDecimal.valueOf(hargaSatuan))
            .setScale(0, RoundingMode.HALF_UP)
            .toLong()

    internal fun persenDari(jumlah: Long, persen: Double): Long =
        BigDecimal.valueOf(jumlah).multiply(BigDecimal.valueOf(persen))
            .movePointLeft(2)
            .setScale(0, RoundingMode.HALF_UP)
            .toLong()
}
