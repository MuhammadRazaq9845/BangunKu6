package com.example.bangunku.data

import androidx.room.withTransaction
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class ProyekRepository(
    private val db: BangunKuDatabase,
    private val firestore: FirebaseFirestore? = null,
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

    fun proyekMilikUid(penggunaUid: String): Flow<List<ProyekItem>> {
        val fs = firestore ?: return flowOf(emptyList())
        return callbackFlow {
            val registration = fs.collection(KOLEKSI_PROJECTS)
                .whereEqualTo("penggunaUid", penggunaUid)
                .addSnapshotListener { snapshot, error ->
                    if (error != null || snapshot == null) return@addSnapshotListener
                    val daftar = snapshot.documents
                        .mapNotNull { doc -> FirestoreMapper.proyekDariMap(doc.id, doc.data) }
                        .sortedByDescending { it.proyek.tanggalUbah }
                        .map { dok ->
                            ProyekItem(
                                idProyek = dok.proyek.idProyek,
                                namaProyek = dok.proyek.namaProyek,
                                tanggalUbah = dok.proyek.tanggalUbah,
                                anggaran = dok.proyek.anggaran,
                                totalBiaya = if (dok.proyek.totalEstimasi > 0) dok.proyek.totalEstimasi else null,
                                ruangan = dok.denah.ruangan,
                            )
                        }
                    trySend(daftar)
                }
            awaitClose { registration.remove() }
        }
    }

    fun proyek(idProyek: Long): Flow<ProyekEntity?> {
        val fs = firestore ?: return dao.proyek(idProyek)
        return proyekDokumen(fs, idProyek).map { it?.proyek }
    }

    fun proyekDenganPilihan(idProyek: Long): Flow<ProyekDenganPilihan?> {
        val fs = firestore ?: return dao.proyekDenganPilihan(idProyek)
        return proyekDokumen(fs, idProyek).map { dok ->
            dok?.let { ProyekDenganPilihan(it.proyek, it.pilihan) }
        }
    }

    fun denahProyek(idProyek: Long): Flow<DenahLengkap?> {
        val fs = firestore ?: return dao.proyek(idProyek).map { null }
        return proyekDokumen(fs, idProyek).map { it?.denah }
    }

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

    suspend fun buatProyekUntukUid(
        penggunaUid: String,
        namaProyek: String,
        anggaran: Long? = null,
    ): Long = withContext(Dispatchers.IO) {
        val fs = firestore ?: return@withContext 0L
        val idProyek = System.currentTimeMillis()
        val dok = ProyekDokumenFirestore(
            proyek = ProyekEntity(
                idProyek = idProyek,
                idPengguna = 0L,
                namaProyek = namaProyek.trim(),
                denahId = idProyek,
                tanggalDibuat = idProyek,
                tanggalUbah = idProyek,
                anggaran = anggaran,
                totalEstimasi = 0L,
            ),
            penggunaUid = penggunaUid,
            pilihan = emptyList(),
            denah = DenahLengkap(
                denah = DenahEntity(id = idProyek),
                ruangan = emptyList(),
                dinding = emptyList(),
                pintu = emptyList(),
                jendela = emptyList(),
            ),
        )
        fs.collection(KOLEKSI_PROJECTS)
            .document(idProyek.toString())
            .set(FirestoreMapper.proyekKeMap(dok))
            .await()
        idProyek
    }

    suspend fun simpanProyek(idProyek: Long, namaProyek: String) =
        withContext(Dispatchers.IO) {
            val fs = firestore
            val sekarang = System.currentTimeMillis()
            if (fs == null) {
                dao.perbaruiNamaDanTanggalUbah(idProyek, namaProyek.trim(), sekarang)
                return@withContext
            }
            fs.collection(KOLEKSI_PROJECTS)
                .document(idProyek.toString())
                .update(
                    mapOf(
                        "namaProyek" to namaProyek.trim(),
                        "tanggalUbah" to sekarang,
                    ),
                )
                .await()
        }

    suspend fun sentuhProyek(idProyek: Long) =
        withContext(Dispatchers.IO) {
            val fs = firestore
            val sekarang = System.currentTimeMillis()
            if (fs == null) {
                dao.sentuhProyek(idProyek, sekarang)
                return@withContext
            }
            fs.collection(KOLEKSI_PROJECTS)
                .document(idProyek.toString())
                .update("tanggalUbah", sekarang)
                .await()
        }

    suspend fun duplikasiProyek(idProyek: Long): Long =
        withContext(Dispatchers.IO) {
            val fs = firestore
            if (fs == null) {
                return@withContext db.withTransaction {
                    val asal = dao.proyekSync(idProyek) ?: return@withTransaction 0L
                    val newDenahId = denahDao.sisipkanDenah(DenahEntity())

                    val denahLengkap = denahDao.denahLengkap(asal.denahId).first()
                    if (denahLengkap != null) {
                        if (denahLengkap.ruangan.isNotEmpty()) {
                            denahDao.sisipkanRuangan(
                                denahLengkap.ruangan.map { it.copy(id = 0, denahId = newDenahId) },
                            )
                        }

                        if (denahLengkap.dinding.isNotEmpty()) {
                            val newDindingIds = denahDao.sisipkanDinding(
                                denahLengkap.dinding.map { it.copy(id = 0, denahId = newDenahId) },
                            )
                            val dindingMap = denahLengkap.dinding.map { it.id }.zip(newDindingIds).toMap()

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

            val snapshot = fs.collection(KOLEKSI_PROJECTS).document(idProyek.toString()).get().await()
            val asal = FirestoreMapper.proyekDariMap(snapshot.id, snapshot.data) ?: return@withContext 0L
            val idBaru = System.currentTimeMillis()
            val salinan = ProyekDokumenFirestore(
                proyek = asal.proyek.copy(
                    idProyek = idBaru,
                    namaProyek = "${asal.proyek.namaProyek} (salinan)",
                    denahId = idBaru,
                    tanggalDibuat = idBaru,
                    tanggalUbah = idBaru,
                ),
                penggunaUid = asal.penggunaUid,
                pilihan = asal.pilihan.map { it.copy(proyekId = idBaru) },
                denah = asal.denah.copy(
                    denah = asal.denah.denah.copy(id = idBaru),
                    ruangan = asal.denah.ruangan.map { it.copy(denahId = idBaru) },
                    dinding = asal.denah.dinding.map { it.copy(denahId = idBaru) },
                    pintu = asal.denah.pintu.map { it.copy(denahId = idBaru) },
                    jendela = asal.denah.jendela.map { it.copy(denahId = idBaru) },
                ),
            )
            fs.collection(KOLEKSI_PROJECTS)
                .document(idBaru.toString())
                .set(FirestoreMapper.proyekKeMap(salinan))
                .await()
            idBaru
        }

    suspend fun hapusProyek(idProyek: Long) =
        withContext(Dispatchers.IO) {
            val fs = firestore
            if (fs == null) {
                db.withTransaction {
                    val proyek = dao.proyekSync(idProyek)
                    if (proyek != null) {
                        dao.hapusProyek(idProyek)
                        denahDao.hapusDenah(proyek.denahId)
                    }
                }
                return@withContext
            }
            fs.collection(KOLEKSI_PROJECTS)
                .document(idProyek.toString())
                .delete()
                .await()
        }

    suspend fun simpanPilihan(pilihan: PilihanMaterialEntity) =
        withContext(Dispatchers.IO) {
            val fs = firestore
            if (fs == null) {
                dao.simpanPilihan(pilihan)
                return@withContext
            }
            fs.collection(KOLEKSI_PROJECTS)
                .document(pilihan.proyekId.toString())
                .update(
                    mapOf(
                        "pilihanMaterial.${pilihan.komponen.name}" to pilihan.materialId,
                        "tanggalUbah" to System.currentTimeMillis(),
                    ),
                )
                .await()
        }

    suspend fun ubahTotalEstimasi(idProyek: Long, total: Long) =
        withContext(Dispatchers.IO) {
            val fs = firestore
            val sekarang = System.currentTimeMillis()
            if (fs == null) {
                dao.ubahTotalEstimasi(idProyek, total, sekarang)
                return@withContext
            }
            fs.collection(KOLEKSI_PROJECTS)
                .document(idProyek.toString())
                .update(
                    mapOf(
                        "totalEstimasi" to total,
                        "tanggalUbah" to sekarang,
                    ),
                )
                .await()
        }

    suspend fun terapkanDenahKeProyek(idProyek: Long, denah: DenahLengkap) =
        withContext(Dispatchers.IO) {
            val fs = firestore ?: return@withContext
            fs.collection(KOLEKSI_PROJECTS)
                .document(idProyek.toString())
                .update(
                    mapOf(
                        "denah" to FirestoreMapper.denahKeMap(denah),
                        "tanggalUbah" to System.currentTimeMillis(),
                    ),
                )
                .await()
        }

    private fun proyekDokumen(fs: FirebaseFirestore, idProyek: Long): Flow<ProyekDokumenFirestore?> =
        callbackFlow {
            val registration = fs.collection(KOLEKSI_PROJECTS)
                .document(idProyek.toString())
                .addSnapshotListener { snapshot, error ->
                    if (error != null) return@addSnapshotListener
                    val dok = if (snapshot != null && snapshot.exists()) {
                        FirestoreMapper.proyekDariMap(snapshot.id, snapshot.data)
                    } else {
                        null
                    }
                    trySend(dok)
                }
            awaitClose { registration.remove() }
        }

    companion object {
        private const val KOLEKSI_PROJECTS = "projects"
    }
}
