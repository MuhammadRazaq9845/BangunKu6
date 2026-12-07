package com.example.bangunku.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** Nama material boleh sama antar komponen, tetapi unik di dalam satu komponen. */
@Entity(
    tableName = "material",
    indices = [Index(value = ["komponen", "nama"], unique = true)],
)
data class MaterialEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nama: String,
    val komponen: JenisKomponen,
    val satuan: SatuanHarga,
    /** Rupiah bulat per satuan (per m2 atau per m3). */
    val hargaSatuan: Long,
)
