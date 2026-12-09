package com.example.bangunku.data

import androidx.room.withTransaction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class ProyekRepository(
    private val db: BangunKuDatabase,
) {
    private val dao = db.proyekDao()
    private val denahDao = db.denahDao()

    fun proyekMilik(idPengguna: Long): Flow<List<ProyekItem>> =
        dao.proyekMilik(idPengguna).map { list ->
            list.map { pd ->
                ProyekItem(
                    idProyek = pd.proyek.idProyek,
                    namaProyek = pd.proyek.namaProyek,
                    tanggalUbah = pd.proyek.tanggalUbah,
                    anggaran = pd.proyek.anggaran,
                    totalBiaya = if (pd.proyek.totalEstimasi > 0) pd.proyek.totalEstimasi else null,
                    ruangan = pd.ruangan,
                )
            }
        }

    fun proyek(idProyek: Long): Flow<ProyekEntity?> = dao.proyek(idProyek)

    fun proyekDenganPilihan(idProyek: Long): Flow<ProyekDenganPilihan?> = dao.proyekDenganPilihan(idProyek)

    suspend fun buatProyek(idPengguna: Long, namaProyek: String, anggaran: Long? = null): Long =
        withContext(Dispatchers.IO) {
            db.withTransaction {
                val denahId = denahDao.sisipkanDenah(DenahEntity())
                val sekarang = System.currentTimeMillis()
                val proyek = ProyekEntity(
                    idPengguna = idPengguna,
                    namaProyek = namaProyek.trim(),
                    denahId = denahId,
                    tanggalDibuat = sekarang,
                    tanggalUbah = sekarang,
                    anggaran = anggaran,
                )
                dao.sisipkan(proyek)
            }
        }

    suspend fun simpanProyek(idProyek: Long, namaProyek: String) =
        withContext(Dispatchers.IO) {
            dao.perbaruiNamaDanTanggalUbah(idProyek, namaProyek.trim(), System.currentTimeMillis())
        }

    suspend fun sentuhProyek(idProyek: Long) =
        withContext(Dispatchers.IO) {
            dao.sentuhProyek(idProyek, System.currentTimeMillis())
        }

    suspend fun duplikasiProyek(idProyek: Long): Long =
        withContext(Dispatchers.IO) {
            db.withTransaction {
                val asal = dao.proyekSync(idProyek) ?: return@withTransaction 0L
                val newDenahId = denahDao.sisipkanDenah(DenahEntity())

                val denahLengkap = denahDao.denahLengkap(asal.denahId).first()
                if (denahLengkap != null) {
                    // Copy ruangan
                    if (denahLengkap.ruangan.isNotEmpty()) {
                        denahDao.sisipkanRuangan(
                            denahLengkap.ruangan.map { it.copy(id = 0, denahId = newDenahId) },
                        )
                    }

                    // Copy dinding dan catat pemetaan id dinding lama -> baru
                    if (denahLengkap.dinding.isNotEmpty()) {
                        val newDindingIds = denahDao.sisipkanDinding(
                            denahLengkap.dinding.map { it.copy(id = 0, denahId = newDenahId) },
                        )
                        val dindingMap = denahLengkap.dinding.map { it.id }.zip(newDindingIds).toMap()

                        // Copy pintu
                        if (denahLengkap.pintu.isNotEmpty()) {
                            denahDao.sisipkanPintu(
                                denahLengkap.pintu.map {
                                    it.copy(
                                        id = 0,
                                        denahId = newDenahId,
                                        dindingId = dindingMap.getValue(it.dindingId),
                                    )
                                },
                            )
                        }

                        // Copy jendela
                        if (denahLengkap.jendela.isNotEmpty()) {
                            denahDao.sisipkanJendela(
                                denahLengkap.jendela.map {
                                    it.copy(
                                        id = 0,
                                        denahId = newDenahId,
                                        dindingId = dindingMap.getValue(it.dindingId),
                                    )
                                },
                            )
                        }
                    }
                }

                val pilihanLama = dao.pilihanMaterialUntukProyek(idProyek)

                val sekarang = System.currentTimeMillis()
                val newProyekId = dao.sisipkan(
                    ProyekEntity(
                        idPengguna = asal.idPengguna,
                        namaProyek = "${asal.namaProyek} (salinan)",
                        denahId = newDenahId,
                        faktorCadangan = asal.faktorCadangan,
                        tanggalDibuat = sekarang,
                        tanggalUbah = sekarang,
                        anggaran = asal.anggaran,
                        totalEstimasi = asal.totalEstimasi,
                    ),
                )

                pilihanLama.forEach { p ->
                    dao.simpanPilihan(p.copy(proyekId = newProyekId))
                }

                newProyekId
            }
        }

    suspend fun hapusProyek(idProyek: Long) =
        withContext(Dispatchers.IO) {
            db.withTransaction {
                val proyek = dao.proyekSync(idProyek)
                if (proyek != null) {
                    dao.hapusProyek(idProyek)
                    denahDao.hapusDenah(proyek.denahId)
                }
            }
        }

    suspend fun simpanPilihan(pilihan: PilihanMaterialEntity) =
        withContext(Dispatchers.IO) {
            dao.simpanPilihan(pilihan)
        }

    suspend fun ubahTotalEstimasi(idProyek: Long, total: Long) =
        withContext(Dispatchers.IO) {
            dao.ubahTotalEstimasi(idProyek, total, System.currentTimeMillis())
        }
}
