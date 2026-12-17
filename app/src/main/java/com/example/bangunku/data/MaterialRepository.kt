package com.example.bangunku.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

sealed interface HasilAksiAdmin {
    data object Berhasil : HasilAksiAdmin
    data class Gagal(val pesan: String) : HasilAksiAdmin
}

class MaterialRepository(private val dao: MaterialDao) {
    fun semuaMaterial() = dao.semuaMaterial()
    fun materialPerKomponen(komponen: JenisKomponen) = dao.materialPerKomponen(komponen)
    suspend fun ubahHarga(id: Long, harga: Long) = dao.ubahHarga(id, harga)

    suspend fun tambahMaterial(
        nama: String,
        komponen: JenisKomponen,
        hargaSatuan: Long,
    ): HasilAksiAdmin = withContext(Dispatchers.IO) {
        val namaBersih = nama.trim()
        if (dao.hitungNamaSama(komponen, namaBersih) > 0) {
            return@withContext HasilAksiAdmin.Gagal(
                "Material dengan nama tersebut sudah ada pada komponen ini",
            )
        }
        val satuan = if (komponen == JenisKomponen.PINTU || komponen == JenisKomponen.JENDELA) {
            SatuanHarga.UNIT
        } else {
            SatuanHarga.M2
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
        HasilAksiAdmin.Berhasil
    }

    suspend fun perbaruiHarga(id: Long, hargaBaru: Long): HasilAksiAdmin = withContext(Dispatchers.IO) {
        dao.ubahHargaDenganTanggal(id, hargaBaru, System.currentTimeMillis())
        HasilAksiAdmin.Berhasil
    }

    suspend fun perbaruiMaterial(
        id: Long,
        namaBaru: String,
        hargaBaru: Long,
    ): HasilAksiAdmin = withContext(Dispatchers.IO) {
        val mat = dao.materialSync(id)
            ?: return@withContext HasilAksiAdmin.Gagal("Material tidak ditemukan")
        val namaBersih = namaBaru.trim()
        if (dao.hitungNamaSamaLain(mat.komponen, namaBersih, id) > 0) {
            return@withContext HasilAksiAdmin.Gagal(
                "Material dengan nama tersebut sudah ada pada komponen ini",
            )
        }
        dao.ubahNamaDanHarga(id, namaBersih, hargaBaru, System.currentTimeMillis())
        HasilAksiAdmin.Berhasil
    }

    suspend fun hapusMaterial(id: Long): HasilAksiAdmin = withContext(Dispatchers.IO) {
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
        HasilAksiAdmin.Berhasil
    }
}
