package com.example.bangunku.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** Kata sandi sengaja TIDAK disimpan di sini; cara penyimpanannya diputuskan di tahap 4. */
@Entity(tableName = "pengguna", indices = [Index(value = ["email"], unique = true)])
data class PenggunaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nama: String,
    val email: String,
    val peran: Peran,
)
