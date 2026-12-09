package com.example.bangunku.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "material",
    indices = [Index(value = ["komponen", "nama"], unique = true)],
)
data class MaterialEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nama: String,
    val komponen: JenisKomponen,
    val satuan: SatuanHarga,
    val hargaSatuan: Long,
    val tanggalHarga: Long = System.currentTimeMillis(),
)
