package com.example.bangunku.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface ProyekDao {
    @Transaction
    @Query("SELECT * FROM proyek WHERE idPengguna = :idPengguna ORDER BY tanggalUbah DESC")
    fun proyekMilik(idPengguna: Long): Flow<List<ProyekDenganDenah>>

    @Query("SELECT * FROM proyek WHERE idProyek = :idProyek")
    fun proyek(idProyek: Long): Flow<ProyekEntity?>

    @Query("SELECT * FROM proyek WHERE idProyek = :idProyek")
    suspend fun proyekSync(idProyek: Long): ProyekEntity?

    @Transaction
    @Query("SELECT * FROM proyek WHERE idProyek = :idProyek")
    fun proyekDenganPilihan(idProyek: Long): Flow<ProyekDenganPilihan?>

    @Insert
    suspend fun sisipkan(proyek: ProyekEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun simpanPilihan(pilihan: PilihanMaterialEntity)

    @Query("SELECT * FROM pilihan_material WHERE proyekId = :proyekId")
    suspend fun pilihanMaterialUntukProyek(proyekId: Long): List<PilihanMaterialEntity>

    @Query("UPDATE proyek SET namaProyek = :namaProyek, tanggalUbah = :tanggalUbah WHERE idProyek = :idProyek")
    suspend fun perbaruiNamaDanTanggalUbah(idProyek: Long, namaProyek: String, tanggalUbah: Long)

    @Query("UPDATE proyek SET tanggalUbah = :tanggalUbah WHERE idProyek = :idProyek")
    suspend fun sentuhProyek(idProyek: Long, tanggalUbah: Long)

    @Query("UPDATE proyek SET totalEstimasi = :total, tanggalUbah = :waktu WHERE idProyek = :idProyek")
    suspend fun ubahTotalEstimasi(idProyek: Long, total: Long, waktu: Long)

    @Query("DELETE FROM proyek WHERE idProyek = :idProyek")
    suspend fun hapusProyek(idProyek: Long)
}
