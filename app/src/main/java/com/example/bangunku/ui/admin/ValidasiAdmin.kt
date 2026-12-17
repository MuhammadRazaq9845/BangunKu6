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
}
