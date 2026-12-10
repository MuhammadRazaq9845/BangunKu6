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
            val id = dao.sisipkanSatuRuangan(ruangan)
            proyekRepository?.sentuhProyek(proyekId)
            id
        }

    suspend fun perbaruiRuangan(proyekId: Long, ruangan: RuanganEntity) =
        withContext(Dispatchers.IO) {
            dao.perbaruiRuangan(ruangan)
            proyekRepository?.sentuhProyek(proyekId)
        }

    suspend fun hapusRuangan(proyekId: Long, idRuangan: Long) =
        withContext(Dispatchers.IO) {
            dao.hapusRuangan(idRuangan)
            proyekRepository?.sentuhProyek(proyekId)
        }

    suspend fun hapusDenah(id: Long) = dao.hapusDenah(id)
}
