package com.example.bangunku.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MaterialDao {
    @Query("SELECT * FROM material ORDER BY komponen, nama")
    fun semuaMaterial(): Flow<List<MaterialEntity>>

    @Query("SELECT * FROM material WHERE komponen = :komponen ORDER BY nama")
    fun materialPerKomponen(komponen: JenisKomponen): Flow<List<MaterialEntity>>

    // Pengecualian aturan "baca = Flow": ini pembacaan sekali jalan untuk pemeriksaan
    // data awal di dalam transaksi, bukan untuk diamati UI.
    @Query("SELECT COUNT(*) FROM material")
    suspend fun hitung(): Int

    @Insert
    suspend fun sisipkanSemua(daftar: List<MaterialEntity>)

    @Query("UPDATE material SET hargaSatuan = :harga WHERE id = :id")
    suspend fun ubahHarga(id: Long, harga: Long)

    @Insert
    suspend fun sisipkan(material: MaterialEntity): Long

    @Query("UPDATE material SET hargaSatuan = :harga, tanggalHarga = :tanggalHarga WHERE id = :id")
    suspend fun ubahHargaDenganTanggal(id: Long, harga: Long, tanggalHarga: Long)

    @Query("DELETE FROM material WHERE id = :id")
    suspend fun hapus(id: Long)

    @Query("SELECT COUNT(*) FROM material WHERE komponen = :komponen")
    suspend fun hitungPerKomponen(komponen: JenisKomponen): Int

    @Query("SELECT COUNT(*) FROM material WHERE komponen = :komponen AND LOWER(nama) = LOWER(:nama)")
    suspend fun hitungNamaSama(komponen: JenisKomponen, nama: String): Int

    @Query("SELECT COUNT(*) FROM material WHERE komponen = :komponen AND LOWER(nama) = LOWER(:nama) AND id != :kecualiId")
    suspend fun hitungNamaSamaLain(komponen: JenisKomponen, nama: String, kecualiId: Long): Int

    @Query("UPDATE material SET nama = :nama, hargaSatuan = :harga, tanggalHarga = :tanggalHarga WHERE id = :id")
    suspend fun ubahNamaDanHarga(id: Long, nama: String, harga: Long, tanggalHarga: Long)

    @Query("SELECT COUNT(*) FROM pilihan_material WHERE materialId = :materialId")
    suspend fun hitungPemakaianDiProyek(materialId: Long): Int

    @Query("SELECT * FROM material WHERE id = :id")
    suspend fun materialSync(id: Long): MaterialEntity?
}
