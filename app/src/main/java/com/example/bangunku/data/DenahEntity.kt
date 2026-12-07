package com.example.bangunku.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Wadah elemen denah yang dipakai bersama oleh Template dan Proyek. "Pakai template" dan
 * "duplikat proyek" cukup menyalin satu Denah beserta anak-anaknya (ruangan, dinding, dst.).
 */
@Entity(tableName = "denah")
data class DenahEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
)
