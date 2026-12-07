package com.example.bangunku.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface ProyekDao {
    @Query("SELECT * FROM proyek WHERE penggunaId = :penggunaId ORDER BY terakhirDiubah DESC")
    fun proyekMilik(penggunaId: Long): Flow<List<ProyekEntity>>

    @Query("SELECT * FROM proyek WHERE id = :id")
    fun proyek(id: Long): Flow<ProyekEntity?>

    @Transaction
    @Query("SELECT * FROM proyek WHERE id = :id")
    fun proyekDenganPilihan(id: Long): Flow<ProyekDenganPilihan?>

    @Insert
    suspend fun sisipkan(proyek: ProyekEntity): Long

    // REPLACE: memilih ulang material untuk komponen yang sama menimpa pilihan lama
    // karena kunci gabungannya (proyekId, komponen).
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun simpanPilihan(pilihan: PilihanMaterialEntity)

    @Query("UPDATE proyek SET totalEstimasi = :total, terakhirDiubah = :waktu WHERE id = :id")
    suspend fun ubahTotalEstimasi(id: Long, total: Long, waktu: Long)

    @Query("DELETE FROM proyek WHERE id = :id")
    suspend fun hapusProyek(id: Long)
}
