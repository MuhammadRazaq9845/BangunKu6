package com.example.bangunku.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface DenahDao {
    @Transaction
    @Query("SELECT * FROM denah WHERE id = :id")
    fun denahLengkap(id: Long): Flow<DenahLengkap?>

    @Insert
    suspend fun sisipkanDenah(denah: DenahEntity): Long

    @Insert
    suspend fun sisipkanRuangan(daftar: List<RuanganEntity>)

    @Insert
    suspend fun sisipkanSatuRuangan(ruangan: RuanganEntity): Long

    @Update
    suspend fun perbaruiRuangan(ruangan: RuanganEntity)

    @Query("DELETE FROM ruangan WHERE id = :id")
    suspend fun hapusRuangan(id: Long)

    @Insert
    suspend fun sisipkanDinding(daftar: List<DindingEntity>): List<Long>

    @Insert
    suspend fun sisipkanPintu(daftar: List<PintuEntity>)

    @Insert
    suspend fun sisipkanSatuPintu(p: PintuEntity): Long

    @Update
    suspend fun perbaruiPintu(p: PintuEntity)

    @Query("DELETE FROM pintu WHERE id = :id")
    suspend fun hapusPintu(id: Long)

    @Insert
    suspend fun sisipkanJendela(daftar: List<JendelaEntity>)

    @Insert
    suspend fun sisipkanSatuJendela(j: JendelaEntity): Long

    @Update
    suspend fun perbaruiJendela(j: JendelaEntity)

    @Query("DELETE FROM jendela WHERE id = :id")
    suspend fun hapusJendela(id: Long)

    @Query("DELETE FROM ruangan WHERE denahId = :denahId")
    suspend fun hapusRuanganByDenah(denahId: Long)

    @Query("DELETE FROM dinding WHERE denahId = :denahId")
    suspend fun hapusDindingByDenah(denahId: Long)

    @Query("DELETE FROM pintu WHERE denahId = :denahId")
    suspend fun hapusPintuByDenah(denahId: Long)

    @Query("DELETE FROM jendela WHERE denahId = :denahId")
    suspend fun hapusJendelaByDenah(denahId: Long)

    @Transaction
    suspend fun bersihkanDenah(denahId: Long) {
        hapusPintuByDenah(denahId)
        hapusJendelaByDenah(denahId)
        hapusDindingByDenah(denahId)
        hapusRuanganByDenah(denahId)
    }

    @Query("DELETE FROM denah WHERE id = :id")
    suspend fun hapusDenah(id: Long)

    @Transaction
    @Query("SELECT * FROM denah WHERE id = :id")
    suspend fun denahLengkapSekali(id: Long): DenahLengkap?

    @Query("SELECT denahId FROM ruangan WHERE id = :id")
    suspend fun denahIdDariRuangan(id: Long): Long?

    @Transaction
    suspend fun terapkanSinkron(denahId: Long, hasil: HasilSinkron) {
        hapusPintuByDenah(denahId)
        hapusJendelaByDenah(denahId)
        hapusDindingByDenah(denahId)

        if (hasil.dinding.isEmpty()) return

        val dindingEntities = hasil.dinding.map { it.copy(id = 0, denahId = denahId) }
        val idDinding = sisipkanDinding(dindingEntities)

        if (hasil.pintu.isNotEmpty()) {
            val pintuEntities = hasil.pintu.map { p ->
                PintuEntity(
                    denahId = denahId,
                    dindingId = idDinding[p.indeksDinding],
                    posisi = p.posisi,
                    lebar = p.lebar,
                    tinggi = p.tinggi,
                )
            }
            sisipkanPintu(pintuEntities)
        }

        if (hasil.jendela.isNotEmpty()) {
            val jendelaEntities = hasil.jendela.map { j ->
                JendelaEntity(
                    denahId = denahId,
                    dindingId = idDinding[j.indeksDinding],
                    posisi = j.posisi,
                    lebar = j.lebar,
                    tinggi = j.tinggi,
                )
            }
            sisipkanJendela(jendelaEntities)
        }
    }

    @Transaction
    suspend fun sisipkanRuanganLaluSinkron(ruangan: RuanganEntity): Long {
        val id = sisipkanSatuRuangan(ruangan)
        val denah = denahLengkapSekali(ruangan.denahId)
        if (denah != null) {
            val hasil = SinkronDinding.hitung(denah)
            terapkanSinkron(ruangan.denahId, hasil)
        }
        return id
    }

    @Transaction
    suspend fun perbaruiRuanganLaluSinkron(ruangan: RuanganEntity) {
        val lama = denahLengkapSekali(ruangan.denahId)?.ruangan?.firstOrNull { it.id == ruangan.id }
        perbaruiRuangan(ruangan)
        val denah = denahLengkapSekali(ruangan.denahId)
        if (denah != null) {
            val hasil = SinkronDinding.hitung(denah, lama)
            terapkanSinkron(ruangan.denahId, hasil)
        }
    }

    @Transaction
    suspend fun hapusRuanganLaluSinkron(idRuangan: Long) {
        val denahId = denahIdDariRuangan(idRuangan) ?: return
        hapusRuangan(idRuangan)
        val denah = denahLengkapSekali(denahId)
        if (denah != null) {
            val hasil = SinkronDinding.hitung(denah)
            terapkanSinkron(denahId, hasil)
        }
    }

    @Query("UPDATE dinding SET tebal = :tebal, tinggi = :tinggi WHERE id = :id")
    suspend fun ubahDinding(id: Long, tebal: Double, tinggi: Double)

    @Query("UPDATE dinding SET tebal = :tebal, tinggi = :tinggi WHERE denahId = :denahId")
    suspend fun ubahSemuaDinding(denahId: Long, tebal: Double, tinggi: Double)
}
