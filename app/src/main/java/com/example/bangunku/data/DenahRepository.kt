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

    suspend fun tambahPintu(proyekId: Long, pintu: PintuEntity): Long =
        withContext(Dispatchers.IO) {
            val id = dao.sisipkanSatuPintu(pintu)
            proyekRepository?.sentuhProyek(proyekId)
            id
        }

    suspend fun ubahPintu(proyekId: Long, pintu: PintuEntity) =
        withContext(Dispatchers.IO) {
            dao.perbaruiPintu(pintu)
            proyekRepository?.sentuhProyek(proyekId)
        }

    suspend fun hapusPintu(proyekId: Long, idPintu: Long) =
        withContext(Dispatchers.IO) {
            dao.hapusPintu(idPintu)
            proyekRepository?.sentuhProyek(proyekId)
        }

    suspend fun tambahJendela(proyekId: Long, jendela: JendelaEntity): Long =
        withContext(Dispatchers.IO) {
            val id = dao.sisipkanSatuJendela(jendela)
            proyekRepository?.sentuhProyek(proyekId)
            id
        }

    suspend fun ubahJendela(proyekId: Long, jendela: JendelaEntity) =
        withContext(Dispatchers.IO) {
            dao.perbaruiJendela(jendela)
            proyekRepository?.sentuhProyek(proyekId)
        }

    suspend fun hapusJendela(proyekId: Long, idJendela: Long) =
        withContext(Dispatchers.IO) {
            dao.hapusJendela(idJendela)
            proyekRepository?.sentuhProyek(proyekId)
        }

    suspend fun hapusDenah(id: Long) = dao.hapusDenah(id)
}
