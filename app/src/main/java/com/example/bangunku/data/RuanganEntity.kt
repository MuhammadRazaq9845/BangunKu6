package com.example.bangunku.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Persegi panjang ruangan. (x, y) = sudut kiri atas, sumbu y ke bawah.
 * panjang = ukuran searah sumbu x, lebar = ukuran searah sumbu y. Semua dalam meter.
 */
@Entity(
    tableName = "ruangan",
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
data class RuanganEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val denahId: Long,
    val nama: String,
    val jenis: JenisRuangan,
    val x: Double,
    val y: Double,
    val panjang: Double,
    val lebar: Double,
    val tebalDinding: Double = 0.15,
    val tinggiDinding: Double = 3.0,
    val jarakKeRuangSebelah: Double = 0.0,
)
