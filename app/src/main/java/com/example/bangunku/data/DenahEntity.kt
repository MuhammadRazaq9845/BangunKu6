package com.example.bangunku.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "denah")
data class DenahEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sudutAtap: Double = 30.0,
)
