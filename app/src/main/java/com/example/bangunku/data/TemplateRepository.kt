package com.example.bangunku.data

import androidx.room.withTransaction
import java.math.BigDecimal
import java.math.RoundingMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

class TemplateRepository(
    private val db: BangunKuDatabase,
) {
    private val templateDao = db.templateDao()
    private val denahDao = db.denahDao()
    private val proyekDao = db.proyekDao()

    fun semuaTemplate(): Flow<List<TemplateEntity>> = templateDao.semuaTemplate()

    fun semuaTemplateDenganDenah(): Flow<List<TemplateDenganDenah>> = templateDao.semuaTemplateDenganDenah()

    fun template(id: Long): Flow<TemplateEntity?> = templateDao.template(id)

    suspend fun terapkanKeProyek(proyekId: Long, idTemplate: Long) = withContext(Dispatchers.IO) {
        db.withTransaction {
            val proyek = proyekDao.proyekSync(proyekId) ?: return@withTransaction
            val template = templateDao.templateSync(idTemplate) ?: return@withTransaction

            val targetDenahId = proyek.denahId
            val templateDenahLengkap = denahDao.denahLengkap(template.denahId).first() ?: return@withTransaction

            denahDao.bersihkanDenah(targetDenahId)

            if (templateDenahLengkap.ruangan.isNotEmpty()) {
                denahDao.sisipkanRuangan(
                    templateDenahLengkap.ruangan.map { it.copy(id = 0, denahId = targetDenahId) },
                )
            }

            if (templateDenahLengkap.dinding.isNotEmpty()) {
                val newDindingIds = denahDao.sisipkanDinding(
                    templateDenahLengkap.dinding.map { it.copy(id = 0, denahId = targetDenahId) },
                )
                val dindingMap = templateDenahLengkap.dinding.map { it.id }.zip(newDindingIds).toMap()

                if (templateDenahLengkap.pintu.isNotEmpty()) {
                    denahDao.sisipkanPintu(
                        templateDenahLengkap.pintu.map {
                            it.copy(
                                id = 0,
                                denahId = targetDenahId,
                                dindingId = dindingMap.getValue(it.dindingId),
                            )
                        },
                    )
                }

                if (templateDenahLengkap.jendela.isNotEmpty()) {
                    denahDao.sisipkanJendela(
                        templateDenahLengkap.jendela.map {
                            it.copy(
                                id = 0,
                                denahId = targetDenahId,
                                dindingId = dindingMap.getValue(it.dindingId),
                            )
                        },
                    )
                }
            }

            proyekDao.sentuhProyek(proyekId, System.currentTimeMillis())
        }
    }

    suspend fun terapkanDenahKosong(proyekId: Long) = withContext(Dispatchers.IO) {
        db.withTransaction {
            val proyek = proyekDao.proyekSync(proyekId) ?: return@withTransaction
            denahDao.bersihkanDenah(proyek.denahId)
            proyekDao.sentuhProyek(proyekId, System.currentTimeMillis())
        }
    }

    suspend fun tambahTemplateSederhana(
        nama: String,
        panjang: Double,
        lebar: Double,
    ): HasilAksiAdmin = withContext(Dispatchers.IO) {
        db.withTransaction {
            val namaBersih = nama.trim()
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
            val luasM2 = BigDecimal.valueOf(panjang)
                .multiply(BigDecimal.valueOf(lebar))
                .setScale(2, RoundingMode.HALF_UP)
                .toDouble()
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

    suspend fun tambahTemplateDariSalinan(
        nama: String,
        idTemplateAsal: Long,
    ): HasilAksiAdmin = withContext(Dispatchers.IO) {
        db.withTransaction {
            val namaBersih = nama.trim()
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

            if (denahAsal.ruangan.isNotEmpty()) {
                denahDao.sisipkanRuangan(
                    denahAsal.ruangan.map { it.copy(id = 0, denahId = denahBaruId) },
                )
            }

            if (denahAsal.dinding.isNotEmpty()) {
                val newDindingIds = denahDao.sisipkanDinding(
                    denahAsal.dinding.map { it.copy(id = 0, denahId = denahBaruId) },
                )
                val dindingMap = denahAsal.dinding.map { it.id }.zip(newDindingIds).toMap()

                if (denahAsal.pintu.isNotEmpty()) {
                    denahDao.sisipkanPintu(
                        denahAsal.pintu.map {
                            it.copy(
                                id = 0,
                                denahId = denahBaruId,
                                dindingId = dindingMap.getValue(it.dindingId),
                            )
                        },
                    )
                }

                if (denahAsal.jendela.isNotEmpty()) {
                    denahDao.sisipkanJendela(
                        denahAsal.jendela.map {
                            it.copy(
                                id = 0,
                                denahId = denahBaruId,
                                dindingId = dindingMap.getValue(it.dindingId),
                            )
                        },
                    )
                }
            }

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

    suspend fun ubahNamaTemplate(
        id: Long,
        namaBaru: String,
    ): HasilAksiAdmin = withContext(Dispatchers.IO) {
        val namaBersih = namaBaru.trim()
        if (templateDao.templateSync(id) == null) {
            return@withContext HasilAksiAdmin.Gagal("Template tidak ditemukan")
        }
        if (templateDao.hitungNamaSamaLain(namaBersih, id) > 0) {
            return@withContext HasilAksiAdmin.Gagal("Template dengan nama tersebut sudah ada")
        }
        templateDao.ubahNama(id, namaBersih)
        HasilAksiAdmin.Berhasil
    }

    suspend fun perbaruiLuasDariDenah(idTemplate: Long) = withContext(Dispatchers.IO) {
        val template = templateDao.templateSync(idTemplate) ?: return@withContext
        val denah = denahDao.denahLengkapSekali(template.denahId) ?: return@withContext
        val totalLuas = BigDecimal.valueOf(denah.ruangan.sumOf { it.panjang * it.lebar })
            .setScale(2, RoundingMode.HALF_UP)
            .toDouble()
        templateDao.ubahLuas(idTemplate, totalLuas)
    }

    suspend fun hapusTemplate(id: Long): HasilAksiAdmin = withContext(Dispatchers.IO) {
        db.withTransaction {
            val template = templateDao.templateSync(id)
                ?: return@withTransaction HasilAksiAdmin.Gagal("Template tidak ditemukan")
            templateDao.hapus(id)
            denahDao.hapusDenah(template.denahId)
            HasilAksiAdmin.Berhasil
        }
    }
}
