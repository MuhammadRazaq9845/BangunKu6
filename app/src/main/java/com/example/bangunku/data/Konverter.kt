package com.example.bangunku.data

import androidx.room.TypeConverter

/**
 * Enum disimpan sebagai String (nama konstanta), bukan ordinal, supaya urutan enum
 * boleh berubah tanpa merusak data yang sudah tersimpan.
 */
class Konverter {
    @TypeConverter fun peranKeString(nilai: Peran): String = nilai.name
    @TypeConverter fun stringKePeran(nilai: String): Peran = Peran.valueOf(nilai)

    @TypeConverter fun komponenKeString(nilai: JenisKomponen): String = nilai.name
    @TypeConverter fun stringKeKomponen(nilai: String): JenisKomponen = JenisKomponen.valueOf(nilai)

    @TypeConverter fun satuanKeString(nilai: SatuanHarga): String = nilai.name
    @TypeConverter fun stringKeSatuan(nilai: String): SatuanHarga = SatuanHarga.valueOf(nilai)

    @TypeConverter fun ruanganKeString(nilai: JenisRuangan): String = nilai.name
    @TypeConverter fun stringKeRuangan(nilai: String): JenisRuangan = JenisRuangan.valueOf(nilai)
}
