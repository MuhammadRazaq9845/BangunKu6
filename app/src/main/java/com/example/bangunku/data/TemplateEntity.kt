package com.example.bangunku.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "template",
    foreignKeys = [
        ForeignKey(
            entity = DenahEntity::class,
            parentColumns = ["id"],
            childColumns = ["denahId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["nama"], unique = true), Index("denahId")],
)
data class TemplateEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nama: String,
    val luasM2: Double,
    val denahId: Long,
)
