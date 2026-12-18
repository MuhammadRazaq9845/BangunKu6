package com.example.bangunku.data

import androidx.room.withTransaction
import com.google.firebase.firestore.FirebaseFirestore
import java.math.BigDecimal
import java.math.RoundingMode
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class TemplateRepository(
    private val db: BangunKuDatabase,
    private val firestore: FirebaseFirestore? = null,
) {
    private val templateDao = db.templateDao()
    private val denahDao = db.denahDao()
    private val proyekDao = db.proyekDao()

    fun semuaTemplate(): Flow<List<TemplateEntity>> {
        if (firestore == null) return templateDao.semuaTemplate()
        return semuaTemplateDenganDenah().map { list -> list.map { it.template } }
    }

    fun semuaTemplateDenganDenah(): Flow<List<TemplateDenganDenah>> {
        val fs = firestore ?: return templateDao.semuaTemplateDenganDenah()
        return callbackFlow {
            val registration = fs.collection(KOLEKSI_TEMPLATES)
                .addSnapshotListener { snapshot, error ->
                    if (error != null || snapshot == null) return@addSnapshotListener
                    val daftar = snapshot.documents
                        .mapNotNull { doc -> FirestoreMapper.templateDariMap(doc.id, doc.data) }
                        .sortedBy { it.template.id }
                    trySend(daftar)
                }
            awaitClose { registration.remove() }
        }
    }

    fun template(id: Long): Flow<TemplateEntity?> {
        if (firestore == null) return templateDao.template(id)
        return semuaTemplateDenganDenah().map { list ->
            val ditemukan = list.firstOrNull { it.template.id == id }
            if (ditemukan != null) {
                withContext(Dispatchers.IO) {
                    sinkronDenahTemplateKeLokal(ditemukan)
                }
            }
            ditemukan?.template
        }
    }

    suspend fun terapkanKeProyek(proyekId: Long, idTemplate: Long) = withContext(Dispatchers.IO) {
        val fs = firestore
        if (fs == null) {
            db.withTransaction {
                val proyek = proyekDao.proyekSync(proyekId) ?: return@withTransaction
                val template = templateDao.templateSync(idTemplate) ?: return@withTransaction

                val targetDenahId = proyek.denahId
                val templateDenahLengkap = denahDao.denahLengkap(template.denahId).first()
                    ?: return@withTransaction

                salinElemenDenah(
                    targetDenahId = targetDenahId,
                    ruangan = templateDenahLengkap.ruangan,
                    dinding = templateDenahLengkap.dinding,
                    pintu = templateDenahLengkap.pintu,
                    jendela = templateDenahLengkap.jendela,
                )
                proyekDao.sentuhProyek(proyekId, System.currentTimeMillis())
            }
            return@withContext
        }

        val doc = fs.collection(KOLEKSI_TEMPLATES).document(idTemplate.toString()).get().await()
        val templateDenganDenah = FirestoreMapper.templateDariMap(doc.id, doc.data) ?: return@withContext

        val denahBaru = DenahLengkap(
            denah = DenahEntity(id = proyekId),
            ruangan = templateDenganDenah.ruangan.map { it.copy(denahId = proyekId) },
            dinding = templateDenganDenah.dinding.map { it.copy(denahId = proyekId) },
            pintu = templateDenganDenah.pintu.map { it.copy(denahId = proyekId) },
            jendela = templateDenganDenah.jendela.map { it.copy(denahId = proyekId) },
        )
        fs.collection(KOLEKSI_PROJECTS)
            .document(proyekId.toString())
            .update(
                mapOf(
                    "denah" to FirestoreMapper.denahKeMap(denahBaru),
                    "tanggalUbah" to System.currentTimeMillis(),
                ),
            )
            .await()
    }

    suspend fun terapkanDenahKosong(proyekId: Long) = withContext(Dispatchers.IO) {
        val fs = firestore
        if (fs == null) {
            db.withTransaction {
                val proyek = proyekDao.proyekSync(proyekId) ?: return@withTransaction
                denahDao.bersihkanDenah(proyek.denahId)
                proyekDao.sentuhProyek(proyekId, System.currentTimeMillis())
            }
            return@withContext
        }
        val denahKosong = DenahLengkap(
            denah = DenahEntity(id = proyekId),
            ruangan = emptyList(),
            dinding = emptyList(),
            pintu = emptyList(),
            jendela = emptyList(),
        )
        fs.collection(KOLEKSI_PROJECTS)
            .document(proyekId.toString())
            .update(
                mapOf(
                    "denah" to FirestoreMapper.denahKeMap(denahKosong),
                    "tanggalUbah" to System.currentTimeMillis(),
                ),
            )
            .await()
    }

    suspend fun tambahTemplateSederhana(
        nama: String,
        panjang: Double,
        lebar: Double,
    ): HasilAksiAdmin = withContext(Dispatchers.IO) {
        val namaBersih = nama.trim()
        val luasM2 = BigDecimal.valueOf(panjang)
            .multiply(BigDecimal.valueOf(lebar))
            .setScale(2, RoundingMode.HALF_UP)
            .toDouble()

        val fs = firestore
        if (fs == null) {
            return@withContext db.withTransaction {
                if (templateDao.hitungNamaSama(namaBersih) > 0) {
                    return@withTransaction HasilAksiAdmin.Gagal(
                        "Template dengan nama tersebut sudah ada",
                    )
                }
                val denahId = denahDao.sisipkanDenah(DenahEntity())
                denahDao.sisipkanRuanganLaluSinkron(
                    RuanganEntity(
                        denahId = denahId,
                        nama = "Ruang Utama",
                        jenis = JenisRuangan.RUANG_TAMU,
                        x = 0.0,
                        y = 0.0,
                        panjang = panjang,
                        lebar = lebar,
                    ),
                )
                templateDao.sisipkan(
                    TemplateEntity(
                        nama = namaBersih,
                        luasM2 = luasM2,
                        denahId = denahId,
                    ),
                )
                HasilAksiAdmin.Berhasil
            }
        }

        try {
            val snapshot = fs.collection(KOLEKSI_TEMPLATES).get().await()
            val semua = snapshot.documents.mapNotNull { doc ->
                FirestoreMapper.templateDariMap(doc.id, doc.data)
            }
            if (semua.any { it.template.nama.equals(namaBersih, ignoreCase = true) }) {
                return@withContext HasilAksiAdmin.Gagal("Template dengan nama tersebut sudah ada")
            }

            val id = System.currentTimeMillis()
            val ruangan = listOf(
                RuanganEntity(
                    id = 1L,
                    denahId = id,
                    nama = "Ruang Utama",
                    jenis = JenisRuangan.RUANG_TAMU,
                    x = 0.0,
                    y = 0.0,
                    panjang = panjang,
                    lebar = lebar,
                ),
            )
            val segmenDinding = DataAwal.bentukDinding(
                listOf(DataAwal.Persegi(x = 0.0, y = 0.0, panjang = panjang, lebar = lebar)),
            )
            val dinding = segmenDinding.mapIndexed { idx, seg ->
                DindingEntity(
                    id = (idx + 1).toLong(),
                    denahId = id,
                    x1 = seg.x1,
                    y1 = seg.y1,
                    x2 = seg.x2,
                    y2 = seg.y2,
                )
            }
            val baru = TemplateDenganDenah(
                template = TemplateEntity(
                    id = id,
                    nama = namaBersih,
                    luasM2 = luasM2,
                    denahId = id,
                ),
                ruangan = ruangan,
                dinding = dinding,
                pintu = emptyList(),
                jendela = emptyList(),
            )
            fs.collection(KOLEKSI_TEMPLATES)
                .document(id.toString())
                .set(FirestoreMapper.templateKeMap(baru))
                .await()
            HasilAksiAdmin.Berhasil
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            HasilAksiAdmin.Gagal("Gagal menambah template. Periksa koneksi internet Anda.")
        }
    }

    suspend fun tambahTemplateDariSalinan(
        nama: String,
        idTemplateAsal: Long,
    ): HasilAksiAdmin = withContext(Dispatchers.IO) {
        val namaBersih = nama.trim()
        val fs = firestore
        if (fs == null) {
            return@withContext db.withTransaction {
                if (templateDao.hitungNamaSama(namaBersih) > 0) {
                    return@withTransaction HasilAksiAdmin.Gagal(
                        "Template dengan nama tersebut sudah ada",
                    )
                }
                val asal = templateDao.templateSync(idTemplateAsal)
                    ?: return@withTransaction HasilAksiAdmin.Gagal("Template asal tidak ditemukan")
                val denahAsal = denahDao.denahLengkapSekali(asal.denahId)
                    ?: return@withTransaction HasilAksiAdmin.Gagal("Denah asal tidak ditemukan")

                val denahBaruId = denahDao.sisipkanDenah(
                    DenahEntity(sudutAtap = denahAsal.denah.sudutAtap),
                )
                salinElemenDenah(
                    targetDenahId = denahBaruId,
                    ruangan = denahAsal.ruangan,
                    dinding = denahAsal.dinding,
                    pintu = denahAsal.pintu,
                    jendela = denahAsal.jendela,
                    bersihkanDulu = false,
                )
                templateDao.sisipkan(
                    TemplateEntity(
                        nama = namaBersih,
                        luasM2 = asal.luasM2,
                        denahId = denahBaruId,
                    ),
                )
                HasilAksiAdmin.Berhasil
            }
        }

        try {
            val snapshot = fs.collection(KOLEKSI_TEMPLATES).get().await()
            val semua = snapshot.documents.mapNotNull { doc ->
                FirestoreMapper.templateDariMap(doc.id, doc.data)
            }
            if (semua.any { it.template.nama.equals(namaBersih, ignoreCase = true) }) {
                return@withContext HasilAksiAdmin.Gagal("Template dengan nama tersebut sudah ada")
            }
            val asal = semua.firstOrNull { it.template.id == idTemplateAsal }
                ?: return@withContext HasilAksiAdmin.Gagal("Template asal tidak ditemukan")

            val idBaru = System.currentTimeMillis()
            val salinan = TemplateDenganDenah(
                template = TemplateEntity(
                    id = idBaru,
                    nama = namaBersih,
                    luasM2 = asal.template.luasM2,
                    denahId = idBaru,
                ),
                ruangan = asal.ruangan.map { it.copy(denahId = idBaru) },
                dinding = asal.dinding.map { it.copy(denahId = idBaru) },
                pintu = asal.pintu.map { it.copy(denahId = idBaru) },
                jendela = asal.jendela.map { it.copy(denahId = idBaru) },
            )
            fs.collection(KOLEKSI_TEMPLATES)
                .document(idBaru.toString())
                .set(FirestoreMapper.templateKeMap(salinan))
                .await()
            HasilAksiAdmin.Berhasil
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            HasilAksiAdmin.Gagal("Gagal menyalin template. Periksa koneksi internet Anda.")
        }
    }

    suspend fun ubahNamaTemplate(
        id: Long,
        namaBaru: String,
    ): HasilAksiAdmin = withContext(Dispatchers.IO) {
        val namaBersih = namaBaru.trim()
        val fs = firestore
        if (fs == null) {
            if (templateDao.templateSync(id) == null) {
                return@withContext HasilAksiAdmin.Gagal("Template tidak ditemukan")
            }
            if (templateDao.hitungNamaSamaLain(namaBersih, id) > 0) {
                return@withContext HasilAksiAdmin.Gagal("Template dengan nama tersebut sudah ada")
            }
            templateDao.ubahNama(id, namaBersih)
            return@withContext HasilAksiAdmin.Berhasil
        }

        try {
            val snapshot = fs.collection(KOLEKSI_TEMPLATES).get().await()
            val semua = snapshot.documents.mapNotNull { doc ->
                FirestoreMapper.templateDariMap(doc.id, doc.data)
            }
            if (semua.none { it.template.id == id }) {
                return@withContext HasilAksiAdmin.Gagal("Template tidak ditemukan")
            }
            if (semua.any { it.template.id != id && it.template.nama.equals(namaBersih, ignoreCase = true) }) {
                return@withContext HasilAksiAdmin.Gagal("Template dengan nama tersebut sudah ada")
            }

            fs.collection(KOLEKSI_TEMPLATES)
                .document(id.toString())
                .update("nama", namaBersih)
                .await()
            HasilAksiAdmin.Berhasil
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            HasilAksiAdmin.Gagal("Gagal mengubah nama template. Periksa koneksi internet Anda.")
        }
    }

    suspend fun perbaruiLuasDariDenah(idTemplate: Long) = withContext(Dispatchers.IO) {
        val fs = firestore
        if (fs == null) {
            val template = templateDao.templateSync(idTemplate) ?: return@withContext
            val denah = denahDao.denahLengkapSekali(template.denahId) ?: return@withContext
            val totalLuas = BigDecimal.valueOf(denah.ruangan.sumOf { it.panjang * it.lebar })
                .setScale(2, RoundingMode.HALF_UP)
                .toDouble()
            templateDao.ubahLuas(idTemplate, totalLuas)
            return@withContext
        }

        val denah = denahDao.denahLengkapSekali(idTemplate) ?: return@withContext
        val totalLuas = BigDecimal.valueOf(denah.ruangan.sumOf { it.panjang * it.lebar })
            .setScale(2, RoundingMode.HALF_UP)
            .toDouble()
        try {
            fs.collection(KOLEKSI_TEMPLATES)
                .document(idTemplate.toString())
                .update(
                    mapOf(
                        "luasM2" to totalLuas,
                        "denah" to FirestoreMapper.denahKeMap(denah),
                    ),
                )
                .await()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Abaikan kegagalan unggah sementara agar editor tidak crash.
        }
    }

    suspend fun hapusTemplate(id: Long): HasilAksiAdmin = withContext(Dispatchers.IO) {
        val fs = firestore
        if (fs == null) {
            return@withContext db.withTransaction {
                val template = templateDao.templateSync(id)
                    ?: return@withTransaction HasilAksiAdmin.Gagal("Template tidak ditemukan")
                templateDao.hapus(id)
                denahDao.hapusDenah(template.denahId)
                HasilAksiAdmin.Berhasil
            }
        }

        try {
            val docRef = fs.collection(KOLEKSI_TEMPLATES).document(id.toString())
            val snapshot = docRef.get().await()
            if (!snapshot.exists()) {
                return@withContext HasilAksiAdmin.Gagal("Template tidak ditemukan")
            }
            docRef.delete().await()
            runCatching { denahDao.hapusDenah(id) }
            HasilAksiAdmin.Berhasil
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            HasilAksiAdmin.Gagal("Gagal menghapus template. Periksa koneksi internet Anda.")
        }
    }

    private suspend fun sinkronDenahTemplateKeLokal(templateDenganDenah: TemplateDenganDenah) {
        val denahId = templateDenganDenah.template.id
        db.withTransaction {
            if (denahDao.denahLengkapSekali(denahId) != null) return@withTransaction
            denahDao.sisipkanDenah(DenahEntity(id = denahId))
            salinElemenDenah(
                targetDenahId = denahId,
                ruangan = templateDenganDenah.ruangan,
                dinding = templateDenganDenah.dinding,
                pintu = templateDenganDenah.pintu,
                jendela = templateDenganDenah.jendela,
                bersihkanDulu = false,
            )
        }
    }

    private suspend fun salinElemenDenah(
        targetDenahId: Long,
        ruangan: List<RuanganEntity>,
        dinding: List<DindingEntity>,
        pintu: List<PintuEntity>,
        jendela: List<JendelaEntity>,
        bersihkanDulu: Boolean = true,
    ) {
        if (bersihkanDulu) {
            denahDao.bersihkanDenah(targetDenahId)
        }

        if (ruangan.isNotEmpty()) {
            denahDao.sisipkanRuangan(
                ruangan.map { it.copy(id = 0, denahId = targetDenahId) },
            )
        }

        if (dinding.isNotEmpty()) {
            val newDindingIds = denahDao.sisipkanDinding(
                dinding.map { it.copy(id = 0, denahId = targetDenahId) },
            )
            val dindingMap = dinding.map { it.id }.zip(newDindingIds).toMap()

            if (pintu.isNotEmpty()) {
                val pintuValid = pintu.mapNotNull { p ->
                    val dindingBaruId = dindingMap[p.dindingId] ?: return@mapNotNull null
                    p.copy(id = 0, denahId = targetDenahId, dindingId = dindingBaruId)
                }
                if (pintuValid.isNotEmpty()) {
                    denahDao.sisipkanPintu(pintuValid)
                }
            }

            if (jendela.isNotEmpty()) {
                val jendelaValid = jendela.mapNotNull { j ->
                    val dindingBaruId = dindingMap[j.dindingId] ?: return@mapNotNull null
                    j.copy(id = 0, denahId = targetDenahId, dindingId = dindingBaruId)
                }
                if (jendelaValid.isNotEmpty()) {
                    denahDao.sisipkanJendela(jendelaValid)
                }
            }
        }
    }

    companion object {
        private const val KOLEKSI_TEMPLATES = "templates"
        private const val KOLEKSI_PROJECTS = "projects"
    }
}
