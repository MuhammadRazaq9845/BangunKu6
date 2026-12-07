package com.example.bangunku.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface DenahDao {
    // @Transaction wajib agar keempat @Relation dibaca dalam satu snapshot yang konsisten.
    @Transaction
    @Query("SELECT * FROM denah WHERE id = :id")
    fun denahLengkap(id: Long): Flow<DenahLengkap?>

    @Insert
    suspend fun sisipkanDenah(denah: DenahEntity): Long

    @Insert
    suspend fun sisipkanRuangan(daftar: List<RuanganEntity>)

    /** Mengembalikan id baru sesuai urutan masukan, dipakai untuk menautkan pintu/jendela. */
    @Insert
    suspend fun sisipkanDinding(daftar: List<DindingEntity>): List<Long>

    @Insert
    suspend fun sisipkanPintu(daftar: List<PintuEntity>)

    @Insert
    suspend fun sisipkanJendela(daftar: List<JendelaEntity>)

    /** Anak-anaknya ikut terhapus lewat ON DELETE CASCADE. */
    @Query("DELETE FROM denah WHERE id = :id")
    suspend fun hapusDenah(id: Long)
}
