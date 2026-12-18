package com.example.bangunku.data

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class DenahRepository(
    private val dao: DenahDao,
    private val proyekRepository: ProyekRepository? = null,
    private val firestore: FirebaseFirestore? = null,
) {
    fun denahLengkap(id: Long): Flow<DenahLengkap?> = dao.denahLengkap(id)

    fun denahProyek(proyekId: Long): Flow<DenahLengkap?> {
        if (firestore != null && proyekRepository != null) {
            return proyekRepository.denahProyek(proyekId)
        }
        return dao.denahLengkap(proyekId)
    }

    suspend fun sisipkanSatuRuangan(proyekId: Long, ruangan: RuanganEntity): Long =
        withContext(Dispatchers.IO) {
            val fs = firestore
            if (fs != null && proyekId > 0L) {
                val denah = bacaDenahProyek(fs, proyekId) ?: return@withContext 0L
                val idBaru = (denah.ruangan.maxOfOrNull { it.id } ?: 0L) + 1L
                val ruanganBaru = ruangan.copy(id = idBaru, denahId = proyekId)
                val denahDenganRuanganBaru = denah.copy(ruangan = denah.ruangan + ruanganBaru)
                val hasil = SinkronDinding.hitung(denahDenganRuanganBaru)
                val denahFinal = FirestoreMapper.terapkanHasilSinkron(denahDenganRuanganBaru, hasil)
                simpanDenahProyek(fs, proyekId, denahFinal)
                return@withContext idBaru
            }
            val id = dao.sisipkanRuanganLaluSinkron(ruangan)
            if (proyekId > 0L) proyekRepository?.sentuhProyek(proyekId)
            id
        }

    suspend fun perbaruiRuangan(proyekId: Long, ruangan: RuanganEntity) =
        withContext(Dispatchers.IO) {
            val fs = firestore
            if (fs != null && proyekId > 0L) {
                val denah = bacaDenahProyek(fs, proyekId) ?: return@withContext
                val ruanganLama = denah.ruangan.firstOrNull { it.id == ruangan.id }
                val ruanganTerbaru = denah.ruangan.map {
                    if (it.id == ruangan.id) ruangan.copy(denahId = proyekId) else it
                }
                val denahBaru = denah.copy(ruangan = ruanganTerbaru)
                val hasil = SinkronDinding.hitung(denahBaru, ruanganLama)
                val denahFinal = FirestoreMapper.terapkanHasilSinkron(denahBaru, hasil)
                simpanDenahProyek(fs, proyekId, denahFinal)
                return@withContext
            }
            dao.perbaruiRuanganLaluSinkron(ruangan)
            if (proyekId > 0L) proyekRepository?.sentuhProyek(proyekId)
        }

    suspend fun hapusRuangan(proyekId: Long, idRuangan: Long) =
        withContext(Dispatchers.IO) {
            val fs = firestore
            if (fs != null && proyekId > 0L) {
                val denah = bacaDenahProyek(fs, proyekId) ?: return@withContext
                val denahBaru = denah.copy(ruangan = denah.ruangan.filterNot { it.id == idRuangan })
                val hasil = SinkronDinding.hitung(denahBaru)
                val denahFinal = FirestoreMapper.terapkanHasilSinkron(denahBaru, hasil)
                simpanDenahProyek(fs, proyekId, denahFinal)
                return@withContext
            }
            dao.hapusRuanganLaluSinkron(idRuangan)
            if (proyekId > 0L) proyekRepository?.sentuhProyek(proyekId)
        }

    suspend fun sinkronJikaPerlu(denahId: Long) =
        withContext(Dispatchers.IO) {
            val fs = firestore
            if (fs != null) {
                val denahProyek = bacaDenahProyek(fs, denahId)
                if (denahProyek != null) {
                    val hasil = SinkronDinding.hitung(denahProyek)
                    if (!SinkronDinding.samaDenganTersimpan(denahProyek, hasil)) {
                        val denahFinal = FirestoreMapper.terapkanHasilSinkron(denahProyek, hasil)
                        simpanDenahProyek(fs, denahId, denahFinal)
                    }
                    return@withContext
                }
            }
            val denah = dao.denahLengkapSekali(denahId) ?: return@withContext
            val hasil = SinkronDinding.hitung(denah)
            if (!SinkronDinding.samaDenganTersimpan(denah, hasil)) {
                dao.terapkanSinkron(denahId, hasil)
            }
        }

    suspend fun ubahDinding(proyekId: Long, idDinding: Long, tebal: Double, tinggi: Double) =
        withContext(Dispatchers.IO) {
            val fs = firestore
            if (fs != null && proyekId > 0L) {
                val denah = bacaDenahProyek(fs, proyekId) ?: return@withContext
                val dindingBaru = denah.dinding.map {
                    if (it.id == idDinding) it.copy(tebal = tebal, tinggi = tinggi) else it
                }
                simpanDenahProyek(fs, proyekId, denah.copy(dinding = dindingBaru))
                return@withContext
            }
            dao.ubahDinding(idDinding, tebal, tinggi)
            if (proyekId > 0L) proyekRepository?.sentuhProyek(proyekId)
        }

    suspend fun ubahSemuaDinding(proyekId: Long, denahId: Long, tebal: Double, tinggi: Double) =
        withContext(Dispatchers.IO) {
            val fs = firestore
            if (fs != null && proyekId > 0L) {
                val denah = bacaDenahProyek(fs, proyekId) ?: return@withContext
                val dindingBaru = denah.dinding.map { it.copy(tebal = tebal, tinggi = tinggi) }
                simpanDenahProyek(fs, proyekId, denah.copy(dinding = dindingBaru))
                return@withContext
            }
            dao.ubahSemuaDinding(denahId, tebal, tinggi)
            if (proyekId > 0L) proyekRepository?.sentuhProyek(proyekId)
        }

    suspend fun tambahPintu(proyekId: Long, pintu: PintuEntity): Long =
        withContext(Dispatchers.IO) {
            val fs = firestore
            if (fs != null && proyekId > 0L) {
                val denah = bacaDenahProyek(fs, proyekId) ?: return@withContext 0L
                val idBaru = (denah.pintu.maxOfOrNull { it.id } ?: 0L) + 1L
                val pintuBaru = pintu.copy(id = idBaru, denahId = proyekId)
                simpanDenahProyek(fs, proyekId, denah.copy(pintu = denah.pintu + pintuBaru))
                return@withContext idBaru
            }
            val id = dao.sisipkanSatuPintu(pintu)
            if (proyekId > 0L) proyekRepository?.sentuhProyek(proyekId)
            id
        }

    suspend fun ubahPintu(proyekId: Long, pintu: PintuEntity) =
        withContext(Dispatchers.IO) {
            val fs = firestore
            if (fs != null && proyekId > 0L) {
                val denah = bacaDenahProyek(fs, proyekId) ?: return@withContext
                val pintuBaru = denah.pintu.map {
                    if (it.id == pintu.id) pintu.copy(denahId = proyekId) else it
                }
                simpanDenahProyek(fs, proyekId, denah.copy(pintu = pintuBaru))
                return@withContext
            }
            dao.perbaruiPintu(pintu)
            if (proyekId > 0L) proyekRepository?.sentuhProyek(proyekId)
        }

    suspend fun hapusPintu(proyekId: Long, idPintu: Long) =
        withContext(Dispatchers.IO) {
            val fs = firestore
            if (fs != null && proyekId > 0L) {
                val denah = bacaDenahProyek(fs, proyekId) ?: return@withContext
                simpanDenahProyek(fs, proyekId, denah.copy(pintu = denah.pintu.filterNot { it.id == idPintu }))
                return@withContext
            }
            dao.hapusPintu(idPintu)
            if (proyekId > 0L) proyekRepository?.sentuhProyek(proyekId)
        }

    suspend fun tambahJendela(proyekId: Long, jendela: JendelaEntity): Long =
        withContext(Dispatchers.IO) {
            val fs = firestore
            if (fs != null && proyekId > 0L) {
                val denah = bacaDenahProyek(fs, proyekId) ?: return@withContext 0L
                val idBaru = (denah.jendela.maxOfOrNull { it.id } ?: 0L) + 1L
                val jendelaBaru = jendela.copy(id = idBaru, denahId = proyekId)
                simpanDenahProyek(fs, proyekId, denah.copy(jendela = denah.jendela + jendelaBaru))
                return@withContext idBaru
            }
            val id = dao.sisipkanSatuJendela(jendela)
            if (proyekId > 0L) proyekRepository?.sentuhProyek(proyekId)
            id
        }

    suspend fun ubahJendela(proyekId: Long, jendela: JendelaEntity) =
        withContext(Dispatchers.IO) {
            val fs = firestore
            if (fs != null && proyekId > 0L) {
                val denah = bacaDenahProyek(fs, proyekId) ?: return@withContext
                val jendelaBaru = denah.jendela.map {
                    if (it.id == jendela.id) jendela.copy(denahId = proyekId) else it
                }
                simpanDenahProyek(fs, proyekId, denah.copy(jendela = jendelaBaru))
                return@withContext
            }
            dao.perbaruiJendela(jendela)
            if (proyekId > 0L) proyekRepository?.sentuhProyek(proyekId)
        }

    suspend fun hapusJendela(proyekId: Long, idJendela: Long) =
        withContext(Dispatchers.IO) {
            val fs = firestore
            if (fs != null && proyekId > 0L) {
                val denah = bacaDenahProyek(fs, proyekId) ?: return@withContext
                simpanDenahProyek(fs, proyekId, denah.copy(jendela = denah.jendela.filterNot { it.id == idJendela }))
                return@withContext
            }
            dao.hapusJendela(idJendela)
            if (proyekId > 0L) proyekRepository?.sentuhProyek(proyekId)
        }

    suspend fun hapusDenah(id: Long) = dao.hapusDenah(id)

    private suspend fun bacaDenahProyek(fs: FirebaseFirestore, proyekId: Long): DenahLengkap? {
        val snapshot = fs.collection(KOLEKSI_PROJECTS).document(proyekId.toString()).get().await()
        if (!snapshot.exists()) return null
        return FirestoreMapper.proyekDariMap(snapshot.id, snapshot.data)?.denah
    }

    private suspend fun simpanDenahProyek(
        fs: FirebaseFirestore,
        proyekId: Long,
        denah: DenahLengkap,
    ) {
        fs.collection(KOLEKSI_PROJECTS)
            .document(proyekId.toString())
            .update(
                mapOf(
                    "denah" to FirestoreMapper.denahKeMap(denah),
                    "tanggalUbah" to System.currentTimeMillis(),
                ),
            )
            .await()
    }

    companion object {
        private const val KOLEKSI_PROJECTS = "projects"
    }
}
