package com.example.bangunku.domain

import com.example.bangunku.data.JenisKomponen
import com.example.bangunku.data.SatuanHarga

data class PilihanMaterial(
    val nama: String,
    val satuan: SatuanHarga,
    val hargaSatuan: Long,
)

data class AsumsiRab(
    val faktorCadangan: Double = 0.05,
    val overheadPersen: Double = 0.0,
    val pajakPersen: Double = 0.0,
    val faktorAtap: Double = 1.0,
) {
    init {
        require(faktorCadangan >= 0.0) { "faktorCadangan tidak boleh negatif: $faktorCadangan" }
    }
}

data class RincianKomponen(
    val komponen: JenisKomponen,
    val namaMaterial: String,
    val kuantitas: Double,
    val satuan: SatuanHarga,
    val hargaSatuan: Long,
    val subtotal: Long,
)

data class HasilEstimasi(
    val rincian: List<RincianKomponen>,
    val subtotal: Long,
    val faktorCadangan: Double = 0.05,
    val totalBiaya: Long,
) {
    val jumlahMaterial: Long get() = subtotal
    val total: Long get() = totalBiaya
    val overhead: Long get() = 0L
    val pajak: Long get() = 0L
}
