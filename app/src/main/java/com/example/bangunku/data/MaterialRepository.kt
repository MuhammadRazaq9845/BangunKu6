package com.example.bangunku.data

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

sealed interface HasilAksiAdmin {
    data object Berhasil : HasilAksiAdmin
    data class Gagal(val pesan: String) : HasilAksiAdmin
}

class MaterialRepository(
    private val dao: MaterialDao,
    private val firestore: FirebaseFirestore? = null,
) {
    fun semuaMaterial(): Flow<List<MaterialEntity>> {
        val fs = firestore ?: return dao.semuaMaterial()
        return callbackFlow {
            val registration = fs.collection(KOLEKSI_MATERIALS)
                .addSnapshotListener { snapshot, error ->
                    if (error != null || snapshot == null) return@addSnapshotListener
                    val daftar = snapshot.documents
                        .mapNotNull { doc -> FirestoreMapper.materialDariMap(doc.id, doc.data) }
                        .sortedWith(compareBy<MaterialEntity>({ it.komponen.ordinal }, { it.nama.lowercase() }))
                    trySend(daftar)
                    launch(Dispatchers.IO) {
                        sinkronSemuaKeDaoLokal(daftar)
                    }
                }
            awaitClose { registration.remove() }
        }
    }

    fun materialPerKomponen(komponen: JenisKomponen): Flow<List<MaterialEntity>> {
        if (firestore == null) return dao.materialPerKomponen(komponen)
        return semuaMaterial().map { list -> list.filter { it.komponen == komponen } }
    }

    suspend fun ubahHarga(id: Long, harga: Long) {
        if (firestore == null) {
            dao.ubahHarga(id, harga)
        } else {
            perbaruiHarga(id, harga)
        }
    }

    suspend fun tambahMaterial(
        nama: String,
        komponen: JenisKomponen,
        hargaSatuan: Long,
    ): HasilAksiAdmin = withContext(Dispatchers.IO) {
        val namaBersih = nama.trim()
        val satuan = if (komponen == JenisKomponen.PINTU || komponen == JenisKomponen.JENDELA) {
            SatuanHarga.UNIT
        } else {
            SatuanHarga.M2
        }
        val fs = firestore
        if (fs == null) {
            if (dao.hitungNamaSama(komponen, namaBersih) > 0) {
                return@withContext HasilAksiAdmin.Gagal(
                    "Material dengan nama tersebut sudah ada pada komponen ini",
                )
            }
            dao.sisipkan(
                MaterialEntity(
                    nama = namaBersih,
                    komponen = komponen,
                    satuan = satuan,
                    hargaSatuan = hargaSatuan,
                    tanggalHarga = System.currentTimeMillis(),
                ),
            )
            return@withContext HasilAksiAdmin.Berhasil
        }

        try {
            val snapshot = fs.collection(KOLEKSI_MATERIALS).get().await()
            val semua = snapshot.documents.mapNotNull { doc ->
                FirestoreMapper.materialDariMap(doc.id, doc.data)
            }
            if (semua.any { it.komponen == komponen && it.nama.equals(namaBersih, ignoreCase = true) }) {
                return@withContext HasilAksiAdmin.Gagal(
                    "Material dengan nama tersebut sudah ada pada komponen ini",
                )
            }

            val id = System.currentTimeMillis()
            val baru = MaterialEntity(
                id = id,
                nama = namaBersih,
                komponen = komponen,
                satuan = satuan,
                hargaSatuan = hargaSatuan,
                tanggalHarga = id,
            )
            fs.collection(KOLEKSI_MATERIALS)
                .document(id.toString())
                .set(FirestoreMapper.materialKeMap(baru))
                .await()
            sinkronSatuKeDaoLokal(baru)
            HasilAksiAdmin.Berhasil
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            HasilAksiAdmin.Gagal("Gagal menambah material. Periksa koneksi internet Anda.")
        }
    }

    suspend fun perbaruiHarga(id: Long, hargaBaru: Long): HasilAksiAdmin = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val fs = firestore
        if (fs == null) {
            dao.ubahHargaDenganTanggal(id, hargaBaru, now)
            return@withContext HasilAksiAdmin.Berhasil
        }

        try {
            val docRef = fs.collection(KOLEKSI_MATERIALS).document(id.toString())
            val snapshot = docRef.get().await()
            val existing = FirestoreMapper.materialDariMap(snapshot.id, snapshot.data)
                ?: return@withContext HasilAksiAdmin.Gagal("Material tidak ditemukan")

            docRef.update(
                mapOf(
                    "hargaSatuan" to hargaBaru,
                    "tanggalHarga" to now,
                ),
            ).await()
            sinkronSatuKeDaoLokal(existing.copy(hargaSatuan = hargaBaru, tanggalHarga = now))
            HasilAksiAdmin.Berhasil
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            HasilAksiAdmin.Gagal("Gagal memperbarui harga material. Periksa koneksi internet Anda.")
        }
    }

    suspend fun perbaruiMaterial(
        id: Long,
        namaBaru: String,
        hargaBaru: Long,
    ): HasilAksiAdmin = withContext(Dispatchers.IO) {
        val namaBersih = namaBaru.trim()
        val now = System.currentTimeMillis()
        val fs = firestore
        if (fs == null) {
            val mat = dao.materialSync(id)
                ?: return@withContext HasilAksiAdmin.Gagal("Material tidak ditemukan")
            if (dao.hitungNamaSamaLain(mat.komponen, namaBersih, id) > 0) {
                return@withContext HasilAksiAdmin.Gagal(
                    "Material dengan nama tersebut sudah ada pada komponen ini",
                )
            }
            dao.ubahNamaDanHarga(id, namaBersih, hargaBaru, now)
            return@withContext HasilAksiAdmin.Berhasil
        }

        try {
            val snapshot = fs.collection(KOLEKSI_MATERIALS).get().await()
            val semua = snapshot.documents.mapNotNull { doc ->
                FirestoreMapper.materialDariMap(doc.id, doc.data)
            }
            val mat = semua.firstOrNull { it.id == id }
                ?: return@withContext HasilAksiAdmin.Gagal("Material tidak ditemukan")
            if (semua.any { it.id != id && it.komponen == mat.komponen && it.nama.equals(namaBersih, ignoreCase = true) }) {
                return@withContext HasilAksiAdmin.Gagal(
                    "Material dengan nama tersebut sudah ada pada komponen ini",
                )
            }

            fs.collection(KOLEKSI_MATERIALS)
                .document(id.toString())
                .update(
                    mapOf(
                        "nama" to namaBersih,
                        "hargaSatuan" to hargaBaru,
                        "tanggalHarga" to now,
                    ),
                )
                .await()
            sinkronSatuKeDaoLokal(mat.copy(nama = namaBersih, hargaSatuan = hargaBaru, tanggalHarga = now))
            HasilAksiAdmin.Berhasil
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            HasilAksiAdmin.Gagal("Gagal memperbarui material. Periksa koneksi internet Anda.")
        }
    }

    suspend fun hapusMaterial(id: Long): HasilAksiAdmin = withContext(Dispatchers.IO) {
        val fs = firestore
        if (fs == null) {
            val mat = dao.materialSync(id)
                ?: return@withContext HasilAksiAdmin.Gagal("Material tidak ditemukan")
            if (dao.hitungPerKomponen(mat.komponen) <= 1) {
                return@withContext HasilAksiAdmin.Gagal(
                    "Minimal harus ada 1 material untuk komponen ${mat.komponen.name.lowercase()}",
                )
            }
            if (dao.hitungPemakaianDiProyek(id) > 0) {
                return@withContext HasilAksiAdmin.Gagal(
                    "Material sedang digunakan oleh proyek dan tidak dapat dihapus",
                )
            }
            dao.hapus(id)
            return@withContext HasilAksiAdmin.Berhasil
        }

        try {
            val snapshot = fs.collection(KOLEKSI_MATERIALS).get().await()
            val semua = snapshot.documents.mapNotNull { doc ->
                FirestoreMapper.materialDariMap(doc.id, doc.data)
            }
            val mat = semua.firstOrNull { it.id == id }
                ?: return@withContext HasilAksiAdmin.Gagal("Material tidak ditemukan")
            if (semua.count { it.komponen == mat.komponen } <= 1) {
                return@withContext HasilAksiAdmin.Gagal(
                    "Minimal harus ada 1 material untuk komponen ${mat.komponen.name.lowercase()}",
                )
            }

            fs.collection(KOLEKSI_MATERIALS).document(id.toString()).delete().await()
            runCatching { dao.hapus(id) }
            HasilAksiAdmin.Berhasil
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            HasilAksiAdmin.Gagal("Gagal menghapus material. Periksa koneksi internet Anda.")
        }
    }

    private suspend fun sinkronSemuaKeDaoLokal(daftar: List<MaterialEntity>) {
        daftar.forEach { sinkronSatuKeDaoLokal(it) }
    }

    private suspend fun sinkronSatuKeDaoLokal(mat: MaterialEntity) {
        val ada = dao.materialSync(mat.id)
        if (ada != null) {
            runCatching { dao.ubahNamaDanHarga(mat.id, mat.nama, mat.hargaSatuan, mat.tanggalHarga) }
        } else {
            runCatching { dao.sisipkan(mat) }
        }
    }

    companion object {
        private const val KOLEKSI_MATERIALS = "materials"
    }
}
