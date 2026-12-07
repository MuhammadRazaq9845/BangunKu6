package com.example.bangunku.data

import androidx.room.Embedded
import androidx.room.Relation

/** Satu denah beserta seluruh anaknya. Dibaca lewat DenahDao.denahLengkap(). */
data class DenahLengkap(
    @Embedded val denah: DenahEntity,
    @Relation(parentColumn = "id", entityColumn = "denahId")
    val ruangan: List<RuanganEntity>,
    @Relation(parentColumn = "id", entityColumn = "denahId")
    val dinding: List<DindingEntity>,
    @Relation(parentColumn = "id", entityColumn = "denahId")
    val pintu: List<PintuEntity>,
    @Relation(parentColumn = "id", entityColumn = "denahId")
    val jendela: List<JendelaEntity>,
)

/**
 * Proyek + pilihan materialnya (id saja). Rincian harga dihitung KalkulatorEstimasi di tahap
 * lain, jadi di sini belum ada join ke tabel material.
 */
data class ProyekDenganPilihan(
    @Embedded val proyek: ProyekEntity,
    @Relation(parentColumn = "id", entityColumn = "proyekId")
    val pilihan: List<PilihanMaterialEntity>,
)
