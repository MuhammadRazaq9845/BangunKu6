package com.example.bangunku.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "proyek",
    foreignKeys = [
        ForeignKey(
            entity = PenggunaEntity::class,
            parentColumns = ["id"],
            childColumns = ["penggunaId"],
            onDelete = ForeignKey.CASCADE,
        ),
        // Tanpa CASCADE: menghapus proyek tidak otomatis menghapus denah (urusan repository).
        // RESTRICT mencegah denah yang masih dipakai proyek terhapus tanpa sengaja.
        ForeignKey(
            entity = DenahEntity::class,
            parentColumns = ["id"],
            childColumns = ["denahId"],
            onDelete = ForeignKey.RESTRICT,
        ),
        // Keputusan desain: templateAsalId hanya jejak asal. Jika admin menghapus template,
        // proyek pelanggan tetap utuh dan kolom ini menjadi NULL.
        ForeignKey(
            entity = TemplateEntity::class,
            parentColumns = ["id"],
            childColumns = ["templateAsalId"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [Index("penggunaId"), Index("denahId"), Index("templateAsalId")],
)
data class ProyekEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val penggunaId: Long,
    val nama: String,
    val denahId: Long,
    val templateAsalId: Long? = null,
    /** Epoch millis. */
    val terakhirDiubah: Long,
    /** Rupiah bulat; dihitung ulang oleh KalkulatorEstimasi (tahap lain). */
    val totalEstimasi: Long = 0,
)
