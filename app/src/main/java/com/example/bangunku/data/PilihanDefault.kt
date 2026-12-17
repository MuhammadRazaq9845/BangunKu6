package com.example.bangunku.data

import com.example.bangunku.domain.PilihanMaterial
import com.example.bangunku.domain.keDomain

object PilihanDefault {

    fun bangun(
        material: List<MaterialEntity>,
        pilihan: List<PilihanMaterialEntity>,
    ): Map<JenisKomponen, PilihanMaterial>? {
        val hasil = mutableMapOf<JenisKomponen, PilihanMaterial>()
        for (komponen in JenisKomponen.entries) {
            val daftarMat = material.filter { it.komponen == komponen }
            if (daftarMat.isEmpty()) return null

            val p = pilihan.find { it.komponen == komponen }
            val matDipilih = if (p != null) {
                daftarMat.find { it.id == p.materialId } ?: daftarMat.minByOrNull { it.id }
            } else {
                daftarMat.minByOrNull { it.id }
            } ?: return null

            hasil[komponen] = matDipilih.keDomain()
        }
        return hasil
    }

    fun idTerpilih(
        material: List<MaterialEntity>,
        pilihan: List<PilihanMaterialEntity>,
    ): Map<JenisKomponen, Long> {
        val hasil = mutableMapOf<JenisKomponen, Long>()
        for (komponen in JenisKomponen.entries) {
            val daftarMat = material.filter { it.komponen == komponen }
            if (daftarMat.isEmpty()) continue

            val p = pilihan.find { it.komponen == komponen }
            hasil[komponen] = if (p != null && daftarMat.any { it.id == p.materialId }) {
                p.materialId
            } else {
                daftarMat.minByOrNull { it.id }!!.id
            }
        }
        return hasil
    }
}
