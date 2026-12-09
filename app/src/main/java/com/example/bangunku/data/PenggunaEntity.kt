package com.example.bangunku.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Satu baris = satu akun.
 * kataSandi berisi "salt + hash" (format ada di KataSandiHasher), BUKAN kata sandi asli.
 * Email disimpan huruf kecil supaya "Budi@x.com" dan "budi@x.com" dianggap sama.
 */
@Entity(tableName = "pengguna", indices = [Index(value = ["email"], unique = true)])
data class PenggunaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nama: String,
    val email: String,
    val peran: Peran,
    val kataSandi: String,
)