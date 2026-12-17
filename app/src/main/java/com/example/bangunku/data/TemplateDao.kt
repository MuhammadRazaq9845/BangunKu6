package com.example.bangunku.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface TemplateDao {
    @Query("SELECT * FROM template ORDER BY luasM2")
    fun semuaTemplate(): Flow<List<TemplateEntity>>

    @Transaction
    @Query("SELECT * FROM template ORDER BY luasM2")
    fun semuaTemplateDenganDenah(): Flow<List<TemplateDenganDenah>>

    @Query("SELECT * FROM template WHERE id = :id")
    fun template(id: Long): Flow<TemplateEntity?>

    @Query("SELECT * FROM template WHERE id = :id")
    suspend fun templateSync(id: Long): TemplateEntity?

    @Insert
    suspend fun sisipkan(template: TemplateEntity): Long

    @Query("SELECT COUNT(*) FROM template WHERE LOWER(nama) = LOWER(:nama)")
    suspend fun hitungNamaSama(nama: String): Int

    @Query("SELECT COUNT(*) FROM template WHERE LOWER(nama) = LOWER(:nama) AND id != :kecualiId")
    suspend fun hitungNamaSamaLain(nama: String, kecualiId: Long): Int

    @Query("UPDATE template SET nama = :nama WHERE id = :id")
    suspend fun ubahNama(id: Long, nama: String)

    @Query("UPDATE template SET luasM2 = :luasM2 WHERE id = :id")
    suspend fun ubahLuas(id: Long, luasM2: Double)

    @Query("DELETE FROM template WHERE id = :id")
    suspend fun hapus(id: Long)
}
