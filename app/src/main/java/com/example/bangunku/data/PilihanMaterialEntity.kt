package com.example.bangunku.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "pilihan_material",
    primaryKeys = ["proyekId", "komponen"],
    foreignKeys = [
        ForeignKey(
            entity = ProyekEntity::class,
            parentColumns = ["idProyek"],
            childColumns = ["proyekId"],
            onDelete = ForeignKey.CASCADE,
        ),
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
