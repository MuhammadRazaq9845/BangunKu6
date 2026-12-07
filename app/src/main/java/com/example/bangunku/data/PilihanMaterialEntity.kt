package com.example.bangunku.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

/**
 * Satu proyek memilih tepat satu material per komponen (kunci gabungan proyekId + komponen).
 * Kolom proyekId sudah terindeks sebagai awalan primary key, jadi hanya materialId yang
 * perlu indeks tambahan.
 */
@Entity(
    tableName = "pilihan_material",
    primaryKeys = ["proyekId", "komponen"],
    foreignKeys = [
        ForeignKey(
            entity = ProyekEntity::class,
            parentColumns = ["id"],
            childColumns = ["proyekId"],
            onDelete = ForeignKey.CASCADE,
        ),
        // RESTRICT: material yang sedang dipakai proyek tidak boleh dihapus admin begitu saja.
        ForeignKey(
            entity = MaterialEntity::class,
            parentColumns = ["id"],
            childColumns = ["materialId"],
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    indices = [Index("materialId")],
)
data class PilihanMaterialEntity(
    val proyekId: Long,
    val komponen: JenisKomponen,
    val materialId: Long,
)
