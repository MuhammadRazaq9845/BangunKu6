package com.example.bangunku.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class DenahRepository(
    private val dao: DenahDao,
    private val proyekRepository: ProyekRepository? = null,
) {
    fun denahLengkap(id: Long) = dao.denahLengkap(id)

    suspend fun sisipkanSatuRuangan(proyekId: Long, ruangan: RuanganEntity): Long =
        withContext(Dispatchers.IO) {
            val id = dao.sisipkanRuanganLaluSinkron(ruangan)
            proyekRepository?.sentuhProyek(proyekId)
            id
        }

    suspend fun perbaruiRuangan(proyekId: Long, ruangan: RuanganEntity) =
        withContext(Dispatchers.IO) {
            dao.perbaruiRuanganLaluSinkron(ruangan)
            proyekRepository?.sentuhProyek(proyekId)
        }

    suspend fun hapusRuangan(proyekId: Long, idRuangan: Long) =
        withContext(Dispatchers.IO) {
            dao.hapusRuanganLaluSinkron(idRuangan)
            proyekRepository?.sentuhProyek(proyekId)
        }

    suspend fun sinkronJikaPerlu(denahId: Long) =
        withContext(Dispatchers.IO) {
            val denah = dao.denahLengkapSekali(denahId) ?: return@withContext
            val hasil = SinkronDinding.hitung(denah)
            if (!SinkronDinding.samaDenganTersimpan(denah, hasil)) {
                dao.terapkanSinkron(denahId, hasil)
            }
        }

    suspend fun ubahDinding(proyekId: Long, idDinding: Long, tebal: Double, tinggi: Double) =
        withContext(Dispatchers.IO) {
            dao.ubahDinding(idDinding, tebal, tinggi)
            proyekRepository?.sentuhProyek(proyekId)
        }

    suspend fun ubahSemuaDinding(proyekId: Long, denahId: Long, tebal: Double, tinggi: Double) =
        withContext(Dispatchers.IO) {
            dao.ubahSemuaDinding(denahId, tebal, tinggi)
            proyekRepository?.sentuhProyek(proyekId)
        }

    suspend fun hapusDenah(id: Long) = dao.hapusDenah(id)
}
