package com.example.bangunku.data

import android.database.sqlite.SQLiteConstraintException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

// hanya untuk tugas kuliah, ganti untuk produksi
object AkunAdminAwal {
    const val NAMA = "Administrator"
    const val EMAIL = "admin@bangunku.local"
    const val KATA_SANDI = "admin123"
}

sealed interface HasilDaftar {
    data class Sukses(val pengguna: PenggunaEntity) : HasilDaftar
    data object EmailSudahAda : HasilDaftar
}

/** Semua urusan akun: registrasi, login, logout, dan sesi. UI tidak menyentuh DAO langsung. */
class AuthRepository(
    private val penggunaDao: PenggunaDao,
    private val sesiDataStore: SesiDataStore,
) {
    /** Buat akun admin awal kalau belum ada admin sama sekali. Aman dipanggil berulang. */
    suspend fun pastikanAdminAwal() {
        if (penggunaDao.hitungByPeran(Peran.ADMIN) > 0) return
        penggunaDao.sisipkan(
            PenggunaEntity(
                nama = AkunAdminAwal.NAMA,
                email = AkunAdminAwal.EMAIL,
                peran = Peran.ADMIN,
                kataSandi = hashDiLatarBelakang(AkunAdminAwal.KATA_SANDI),
            ),
        )
    }

    /** Registrasi selalu berperan PELANGGAN; fungsi ini sengaja tidak menerima parameter peran. */
    suspend fun daftar(nama: String, email: String, kataSandi: String): HasilDaftar {
        val emailBersih = bersihkanEmail(email)
        if (penggunaDao.cariByEmail(emailBersih) != null) return HasilDaftar.EmailSudahAda

        val baru = PenggunaEntity(
            nama = nama.trim(),
            email = emailBersih,
            peran = Peran.PELANGGAN,
            kataSandi = hashDiLatarBelakang(kataSandi),
        )
        val id = try {
            penggunaDao.sisipkan(baru)
        } catch (e: SQLiteConstraintException) {
            return HasilDaftar.EmailSudahAda // email keburu dipakai di antara cek dan simpan
        }
        sesiDataStore.simpan(id, baru.peran)
        return HasilDaftar.Sukses(baru.copy(id = id))
    }

    /** Mengembalikan pengguna kalau cocok, null kalau salah (tanpa membocorkan mana yang salah). */
    suspend fun masuk(email: String, kataSandi: String): PenggunaEntity? {
        val pengguna = penggunaDao.cariByEmail(bersihkanEmail(email))
        // Kalau email tidak ada, tetap hitung hash palsu supaya waktunya mirip
        // (penyerang tidak bisa menebak email terdaftar dari kecepatan respons).
        val cocok = withContext(Dispatchers.Default) {
            KataSandiHasher.verifikasi(kataSandi, pengguna?.kataSandi ?: hashPalsu)
        }
        if (pengguna == null || !cocok) return null
        sesiDataStore.simpan(pengguna.id, pengguna.peran)
        return pengguna
    }

    suspend fun keluar() {
        sesiDataStore.hapus()
    }

    /**
     * Dipanggil saat aplikasi dibuka. Mengembalikan pengguna kalau sesi ada DAN
     * pengguna masih ada di database; kalau tidak, sesi dihapus dan hasilnya null.
     * Peran diambil dari database (sumber yang benar), bukan dari DataStore.
     */
    suspend fun pulihkanSesi(): PenggunaEntity? {
        val sesi = sesiDataStore.sesi.first() ?: return null
        val pengguna = penggunaDao.cariById(sesi.penggunaId)
        if (pengguna == null) sesiDataStore.hapus()
        return pengguna
    }

    private fun bersihkanEmail(email: String) = email.trim().lowercase()

    // Hash itu berat (ratusan ms), jadi jangan di thread utama.
    private suspend fun hashDiLatarBelakang(kataSandi: String): String =
        withContext(Dispatchers.Default) { KataSandiHasher.hash(kataSandi) }

    private val hashPalsu: String by lazy { KataSandiHasher.hash("kata-sandi-palsu") }
}