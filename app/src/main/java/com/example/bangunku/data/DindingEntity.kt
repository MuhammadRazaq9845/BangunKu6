package com.example.bangunku.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** Segmen dinding dari (x1, y1) ke (x2, y2), dalam meter. */
@Entity(
    tableName = "dinding",
    foreignKeys = [
        ForeignKey(
            entity = DenahEntity::class,
            parentColumns = ["id"],
            childColumns = ["denahId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("denahId")],
)
data class DindingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val denahId: Long,
    val x1: Double,
    val y1: Double,
    val x2: Double,
    val y2: Double,
    val tebal: Double = 0.15,
    val tinggi: Double = 3.0,
)
