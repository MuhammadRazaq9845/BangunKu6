package com.example.bangunku.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PenggunaDao {
    @Query("SELECT * FROM pengguna ORDER BY nama")
    fun semuaPengguna(): Flow<List<PenggunaEntity>>

    @Query("SELECT * FROM pengguna WHERE email = :email LIMIT 1")
    fun cariByEmail(email: String): Flow<PenggunaEntity?>

    /** Gagal (exception) bila email sudah dipakai, karena email unik. */
    @Insert
    suspend fun sisipkan(pengguna: PenggunaEntity): Long
}
