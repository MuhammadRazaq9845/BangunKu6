package com.example.bangunku.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface DenahDao {
    @Transaction
    @Query("SELECT * FROM denah WHERE id = :id")
    fun denahLengkap(id: Long): Flow<DenahLengkap?>

    @Insert
    suspend fun sisipkanDenah(denah: DenahEntity): Long

    @Insert
    suspend fun sisipkanRuangan(daftar: List<RuanganEntity>)

    @Insert
    suspend fun sisipkanSatuRuangan(ruangan: RuanganEntity): Long

    @Update
    suspend fun perbaruiRuangan(ruangan: RuanganEntity)

    @Query("DELETE FROM ruangan WHERE id = :id")
    suspend fun hapusRuangan(id: Long)

    @Insert
    suspend fun sisipkanDinding(daftar: List<DindingEntity>): List<Long>

    @Insert
    suspend fun sisipkanPintu(daftar: List<PintuEntity>)

    @Insert
    suspend fun sisipkanJendela(daftar: List<JendelaEntity>)

    @Query("DELETE FROM ruangan WHERE denahId = :denahId")
    suspend fun hapusRuanganByDenah(denahId: Long)

    @Query("DELETE FROM dinding WHERE denahId = :denahId")
    suspend fun hapusDindingByDenah(denahId: Long)

    @Query("DELETE FROM pintu WHERE denahId = :denahId")
    suspend fun hapusPintuByDenah(denahId: Long)

    @Query("DELETE FROM jendela WHERE denahId = :denahId")
    suspend fun hapusJendelaByDenah(denahId: Long)

    @Transaction
    suspend fun bersihkanDenah(denahId: Long) {
        hapusPintuByDenah(denahId)
        hapusJendelaByDenah(denahId)
        hapusDindingByDenah(denahId)
        hapusRuanganByDenah(denahId)
    }

    @Query("DELETE FROM denah WHERE id = :id")
    suspend fun hapusDenah(id: Long)
}
