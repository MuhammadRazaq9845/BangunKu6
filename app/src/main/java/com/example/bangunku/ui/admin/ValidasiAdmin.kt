package com.example.bangunku.ui.admin

import com.example.bangunku.data.JenisKomponen
import com.example.bangunku.data.SatuanHarga

object ValidasiAdmin {

    fun satuanUntuk(komponen: JenisKomponen): SatuanHarga = when (komponen) {
        JenisKomponen.PINTU, JenisKomponen.JENDELA -> SatuanHarga.UNIT
        JenisKomponen.DINDING, JenisKomponen.LANTAI, JenisKomponen.ATAP -> SatuanHarga.M2
    }

    fun validasiNamaMaterial(input: String): String? {
        val bersih = input.trim()
        return when {
            bersih.isEmpty() -> "Nama material wajib diisi"
            bersih.length > 80 -> "Nama material maksimal 80 karakter"
            else -> null
        }
    }

    fun validasiHarga(input: String): Pair<Long?, String?> {
        val bersih = input.trim().replace(".", "").replace(" ", "")
        if (bersih.isEmpty()) {
            return null to "Harga wajib diisi"
        }
        val nilai = bersih.toLongOrNull()
            ?: return null to "Harga harus berupa angka bulat"
        if (nilai <= 0L) {
            return null to "Harga harus lebih dari 0"
        }
        return nilai to null
    }

    fun validasiNamaTemplate(input: String): String? {
        val bersih = input.trim()
        return when {
            bersih.isEmpty() -> "Nama template wajib diisi"
            bersih.length > 50 -> "Nama template maksimal 50 karakter"
            else -> null
        }
    }

    fun validasiUkuranTemplate(input: String, label: String): Pair<Double?, String?> {
        val bersih = input.trim().replace(",", ".")
        if (bersih.isEmpty()) {
            return null to "$label wajib diisi"
        }
        val nilai = bersih.toDoubleOrNull()
            ?: return null to "$label harus berupa angka"
        if (nilai <= 0.0 || nilai > 30.0) {
            return null to "$label harus > 0 dan <= 30 m"
        }
        return nilai to null
    }
}
