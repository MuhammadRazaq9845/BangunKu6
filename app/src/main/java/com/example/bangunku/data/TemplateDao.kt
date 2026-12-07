package com.example.bangunku.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TemplateDao {
    @Query("SELECT * FROM template ORDER BY luasM2")
    fun semuaTemplate(): Flow<List<TemplateEntity>>

    @Query("SELECT * FROM template WHERE id = :id")
    fun template(id: Long): Flow<TemplateEntity?>

    @Insert
    suspend fun sisipkan(template: TemplateEntity): Long
}
