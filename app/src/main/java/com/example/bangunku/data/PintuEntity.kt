package com.example.bangunku.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Pintu menempel pada satu dinding. [posisi] = jarak (meter) dari titik awal dinding
 * (x1, y1) ke TITIK TENGAH bukaan pintu. denahId disimpan juga agar query per denah
 * tidak perlu join lewat dinding.
 */
@Entity(
    tableName = "pintu",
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
data class PintuEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val denahId: Long,
    val dindingId: Long,
    val posisi: Double,
    val lebar: Double = 0.9,
    val tinggi: Double = 2.1,
)
