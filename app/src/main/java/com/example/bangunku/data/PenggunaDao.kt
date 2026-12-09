package com.example.bangunku.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PenggunaDao {
    @Query("SELECT * FROM pengguna ORDER BY nama")
    fun semuaPengguna(): Flow<List<PenggunaEntity>>

    /** Sekali ambil (bukan Flow) karena dipakai untuk login dan cek email ganda. */
    @Query("SELECT * FROM pengguna WHERE email = :email LIMIT 1")
    suspend fun cariByEmail(email: String): PenggunaEntity?

    /** Dipakai untuk memulihkan sesi: apakah pengguna dari sesi masih ada? */
    @Query("SELECT * FROM pengguna WHERE id = :id LIMIT 1")
    suspend fun cariById(id: Long): PenggunaEntity?

    /** Dipakai untuk mengecek apakah akun admin awal perlu dibuat. */
    @Query("SELECT COUNT(*) FROM pengguna WHERE peran = :peran")
    suspend fun hitungByPeran(peran: Peran): Int

    /** Gagal (exception) bila email sudah dipakai, karena email unik. */
    @Insert
    suspend fun sisipkan(pengguna: PenggunaEntity): Long
}