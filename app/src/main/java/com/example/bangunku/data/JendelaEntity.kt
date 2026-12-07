package com.example.bangunku.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** Sama seperti pintu: [posisi] = jarak dari titik awal dinding ke titik tengah jendela. */
@Entity(
    tableName = "jendela",
    foreignKeys = [
        ForeignKey(
            entity = DenahEntity::class,
            parentColumns = ["id"],
            childColumns = ["denahId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = DindingEntity::class,
            parentColumns = ["id"],
            childColumns = ["dindingId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("denahId"), Index("dindingId")],
)
data class JendelaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val denahId: Long,
    val dindingId: Long,
    val posisi: Double,
    val lebar: Double = 1.2,
    val tinggi: Double = 1.0,
)
