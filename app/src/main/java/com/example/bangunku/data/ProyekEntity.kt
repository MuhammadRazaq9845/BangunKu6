package com.example.bangunku.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "proyek",
    foreignKeys = [
        ForeignKey(
            entity = PenggunaEntity::class,
            parentColumns = ["id"],
            childColumns = ["idPengguna"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = DenahEntity::class,
            parentColumns = ["id"],
            childColumns = ["denahId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("idPengguna"), Index("denahId")],
)
data class ProyekEntity(
    @PrimaryKey(autoGenerate = true) val idProyek: Long = 0,
    val idPengguna: Long,
    val namaProyek: String,
    val denahId: Long,
    val faktorCadangan: Double = 0.05,
    val tanggalDibuat: Long = System.currentTimeMillis(),
    val tanggalUbah: Long = System.currentTimeMillis(),
    val anggaran: Long? = null,
    val totalEstimasi: Long = 0,
)
