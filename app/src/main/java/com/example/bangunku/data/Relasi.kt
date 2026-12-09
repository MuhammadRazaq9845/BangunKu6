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

/** Proyek + pilihan materialnya. */
data class ProyekDenganPilihan(
    @Embedded val proyek: ProyekEntity,
    @Relation(parentColumn = "idProyek", entityColumn = "proyekId")
    val pilihan: List<PilihanMaterialEntity>,
)

/** Proyek + daftar ruangannya (lewat denahId) untuk menggambar miniatur denah di Beranda. */
data class ProyekDenganDenah(
    @Embedded val proyek: ProyekEntity,
    @Relation(parentColumn = "denahId", entityColumn = "denahId")
    val ruangan: List<RuanganEntity>,
)

/** Template + seluruh elemen denahnya (ruangan, dinding, pintu, jendela). */
data class TemplateDenganDenah(
    @Embedded val template: TemplateEntity,
    @Relation(parentColumn = "denahId", entityColumn = "denahId")
    val ruangan: List<RuanganEntity>,
    @Relation(parentColumn = "denahId", entityColumn = "denahId")
    val dinding: List<DindingEntity>,
    @Relation(parentColumn = "denahId", entityColumn = "denahId")
    val pintu: List<PintuEntity>,
    @Relation(parentColumn = "denahId", entityColumn = "denahId")
    val jendela: List<JendelaEntity>,
)

/** Item proyek gabungan untuk ditampilkan di UI Beranda. */
data class ProyekItem(
    val idProyek: Long,
    val namaProyek: String,
    val tanggalUbah: Long,
    val anggaran: Long?,
    val totalBiaya: Long?,
    val ruangan: List<RuanganEntity> = emptyList(),
)
