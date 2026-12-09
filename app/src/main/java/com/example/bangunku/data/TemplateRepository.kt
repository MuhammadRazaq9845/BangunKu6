package com.example.bangunku.data

import androidx.room.withTransaction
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
}
