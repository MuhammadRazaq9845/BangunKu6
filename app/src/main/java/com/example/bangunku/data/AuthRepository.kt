package com.example.bangunku.data

import android.database.sqlite.SQLiteConstraintException
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await

data class PenggunaAktif(
    val uid: String,
    val idLokal: Long,
    val nama: String,
    val email: String,
    val peran: Peran,
)

sealed interface HasilDaftar {
    data class Sukses(val pengguna: PenggunaAktif) : HasilDaftar
    data object EmailSudahAda : HasilDaftar
    data class Gagal(val pesan: String) : HasilDaftar
}

sealed interface HasilMasuk {
    data class Sukses(val pengguna: PenggunaAktif) : HasilMasuk
    data object KredensialSalah : HasilMasuk
    data class Gagal(val pesan: String) : HasilMasuk
}

/** Pemetaan murni antara dokumen Firestore `users/{uid}` dan [PenggunaAktif]. */
object ProfilPenggunaMapper {
    fun petakanPeran(roleMentah: String?): Peran =
        if (roleMentah?.trim()?.uppercase() == "ADMIN") Peran.ADMIN else Peran.PELANGGAN

    fun keDokumenFirestore(
        nama: String,
        email: String,
        peran: Peran,
        createdAt: Long,
    ): Map<String, Any> = mapOf(
        "nama" to nama,
        "email" to email,
        "role" to peran.name,
        "createdAt" to createdAt,
    )

    fun dariDokumenFirestore(
        uid: String,
        idLokal: Long,
        data: Map<String, Any?>?,
        emailFallback: String,
    ): PenggunaAktif {
        val email = (data?.get("email") as? String)?.trim()?.takeIf { it.isNotEmpty() }
            ?: emailFallback
        val nama = (data?.get("nama") as? String)?.trim()?.takeIf { it.isNotEmpty() }
            ?: emailFallback.substringBefore("@")
        val peran = petakanPeran(data?.get("role") as? String)
        return PenggunaAktif(
            uid = uid,
            idLokal = idLokal,
            nama = nama,
            email = email,
            peran = peran,
        )
    }
}

/** Semua urusan akun: registrasi, login, logout, dan sesi menggunakan Firebase Auth + Firestore. */
class AuthRepository(
    private val firebaseAuth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
    private val penggunaDao: PenggunaDao,
) {
    /** Registrasi selalu berperan PELANGGAN; fungsi ini sengaja tidak menerima parameter peran. */
    suspend fun daftar(nama: String, email: String, kataSandi: String): HasilDaftar {
        val emailBersih = bersihkanEmail(email)
        val namaBersih = nama.trim()

        val uid = try {
            val hasilAuth = firebaseAuth
                .createUserWithEmailAndPassword(emailBersih, kataSandi)
                .await()
            hasilAuth.user?.uid ?: return HasilDaftar.Gagal("Gagal mendaftar. Coba lagi.")
        } catch (e: CancellationException) {
            throw e
        } catch (_: FirebaseAuthUserCollisionException) {
            return HasilDaftar.EmailSudahAda
        } catch (_: FirebaseNetworkException) {
            return HasilDaftar.Gagal("Tidak ada koneksi internet. Periksa jaringan Anda.")
        } catch (_: FirebaseAuthWeakPasswordException) {
            return HasilDaftar.Gagal("Kata sandi terlalu lemah (minimal 6 karakter).")
        } catch (_: FirebaseAuthInvalidCredentialsException) {
            return HasilDaftar.Gagal("Format email tidak valid.")
        } catch (_: Exception) {
            return HasilDaftar.Gagal("Gagal mendaftar. Coba lagi.")
        }

        try {
            firestore.collection(KOLEKSI_USERS)
                .document(uid)
                .set(
                    ProfilPenggunaMapper.keDokumenFirestore(
                        nama = namaBersih,
                        email = emailBersih,
                        peran = Peran.PELANGGAN,
                        createdAt = System.currentTimeMillis(),
                    ),
                )
                .await()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            firebaseAuth.signOut()
            return HasilDaftar.Gagal("Gagal menyimpan profil pengguna. Coba lagi.")
        }

        val idLokal = sinkronPenggunaLokal(namaBersih, emailBersih, Peran.PELANGGAN)
        return HasilDaftar.Sukses(
            PenggunaAktif(
                uid = uid,
                idLokal = idLokal,
                nama = namaBersih,
                email = emailBersih,
                peran = Peran.PELANGGAN,
            ),
        )
    }

    /** Masuk menggunakan Firebase Auth lalu memuat (atau membuat default) profil di Firestore. */
    suspend fun masuk(email: String, kataSandi: String): HasilMasuk {
        val emailBersih = bersihkanEmail(email)

        val user = try {
            firebaseAuth
                .signInWithEmailAndPassword(emailBersih, kataSandi)
                .await()
                .user ?: return HasilMasuk.Gagal("Gagal masuk. Coba lagi.")
        } catch (e: CancellationException) {
            throw e
        } catch (_: FirebaseAuthInvalidCredentialsException) {
            return HasilMasuk.KredensialSalah
        } catch (_: FirebaseAuthInvalidUserException) {
            return HasilMasuk.KredensialSalah
        } catch (_: FirebaseNetworkException) {
            return HasilMasuk.Gagal("Tidak ada koneksi internet. Periksa jaringan Anda.")
        } catch (_: Exception) {
            return HasilMasuk.Gagal("Gagal masuk. Coba lagi.")
        }

        val emailFallback = user.email?.trim()?.lowercase()?.takeIf { it.isNotEmpty() } ?: emailBersih
        val docRef = firestore.collection(KOLEKSI_USERS).document(user.uid)

        val dataProfil: Map<String, Any?> = try {
            val snapshot = docRef.get().await()
            if (snapshot.exists()) {
                snapshot.data.orEmpty()
            } else {
                val namaDefault = user.displayName?.trim()?.takeIf { it.isNotEmpty() }
                    ?: emailFallback.substringBefore("@")
                val dokumenDefault = ProfilPenggunaMapper.keDokumenFirestore(
                    nama = namaDefault,
                    email = emailFallback,
                    peran = Peran.PELANGGAN,
                    createdAt = System.currentTimeMillis(),
                )
                docRef.set(dokumenDefault).await()
                dokumenDefault
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: FirebaseNetworkException) {
            return HasilMasuk.Gagal("Tidak ada koneksi internet. Periksa jaringan Anda.")
        } catch (_: Exception) {
            return HasilMasuk.Gagal("Gagal masuk. Coba lagi.")
        }

        val profilSementara = ProfilPenggunaMapper.dariDokumenFirestore(
            uid = user.uid,
            idLokal = 0L,
            data = dataProfil,
            emailFallback = emailFallback,
        )
        val idLokal = sinkronPenggunaLokal(
            nama = profilSementara.nama,
            email = profilSementara.email,
            peran = profilSementara.peran,
        )
        return HasilMasuk.Sukses(profilSementara.copy(idLokal = idLokal))
    }

    /** Dipanggil saat aplikasi dibuka untuk memulihkan sesi Firebase Auth yang masih aktif. */
    suspend fun pulihkanSesi(): PenggunaAktif? {
        val user = firebaseAuth.currentUser ?: return null
        return try {
            val snapshot = firestore.collection(KOLEKSI_USERS)
                .document(user.uid)
                .get()
                .await()
            val emailFallback = user.email?.trim()?.lowercase().orEmpty()
            val profilSementara = ProfilPenggunaMapper.dariDokumenFirestore(
                uid = user.uid,
                idLokal = 0L,
                data = snapshot.data,
                emailFallback = emailFallback,
            )
            val idLokal = sinkronPenggunaLokal(
                nama = profilSementara.nama,
                email = profilSementara.email,
                peran = profilSementara.peran,
            )
            profilSementara.copy(idLokal = idLokal)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }
    }

    fun keluar() {
        firebaseAuth.signOut()
    }

    private suspend fun sinkronPenggunaLokal(nama: String, email: String, peran: Peran): Long {
        val emailBersih = bersihkanEmail(email)
        val ada = penggunaDao.cariByEmail(emailBersih)
        if (ada != null) return ada.id
        return try {
            penggunaDao.sisipkan(
                PenggunaEntity(
                    nama = nama,
                    email = emailBersih,
                    peran = peran,
                    kataSandi = "",
                ),
            )
        } catch (_: SQLiteConstraintException) {
            penggunaDao.cariByEmail(emailBersih)?.id
                ?: throw IllegalStateException("Gagal menyinkronkan pengguna lokal untuk $emailBersih")
        }
    }

    private fun bersihkanEmail(email: String) = email.trim().lowercase()

    companion object {
        private const val KOLEKSI_USERS = "users"
    }
}
