package com.example.bangunku.util

import com.example.bangunku.data.JenisKomponen
import com.example.bangunku.data.MaterialEntity
import com.example.bangunku.data.SatuanHarga
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

private val simbolIndonesia = DecimalFormatSymbols(Locale.forLanguageTag("id-ID")).apply {
    groupingSeparator = '.'
    decimalSeparator = ','
}

/** 1200000 -> "Rp 1.200.000" */
fun formatRupiah(jumlah: Long): String =
    "Rp " + DecimalFormat("#,##0", simbolIndonesia).format(jumlah)

fun SatuanHarga.label(): String = when (this) {
    SatuanHarga.M2 -> "m²"
    SatuanHarga.UNIT -> "unit"
}

/** Contoh: "Rp 63.000 / m²" atau "Rp 450.000 / unit" */
fun MaterialEntity.hargaBerformat(): String = "${formatRupiah(hargaSatuan)} / ${satuan.label()}"

fun JenisKomponen.label(): String = when (this) {
    JenisKomponen.DINDING -> "Dinding"
    JenisKomponen.PINTU -> "Pintu"
    JenisKomponen.JENDELA -> "Jendela"
    JenisKomponen.LANTAI -> "Lantai"
    JenisKomponen.ATAP -> "Atap"
}
