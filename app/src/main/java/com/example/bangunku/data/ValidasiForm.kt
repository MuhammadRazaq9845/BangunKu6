package com.example.bangunku.data

/**
 * Aturan validasi form registrasi. Fungsi murni (tanpa Android) supaya mudah dites.
 * Setiap fungsi mengembalikan pesan error, atau null kalau isinya valid.
 */
object ValidasiForm {
    const val PANJANG_MIN_KATA_SANDI = 6

    // Bukan android.util.Patterns, supaya bisa dites di JVM.
    private val POLA_EMAIL = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)+$")

    fun validasiNama(nama: String): String? =
        if (nama.isBlank()) "Nama wajib diisi" else null

    fun validasiEmail(email: String): String? {
        val bersih = email.trim()
        return when {
            bersih.isEmpty() -> "Email wajib diisi"
            !POLA_EMAIL.matches(bersih) -> "Format email tidak benar"
            else -> null
        }
    }

    fun validasiKataSandi(kataSandi: String): String? = when {
        kataSandi.isEmpty() -> "Kata sandi wajib diisi"
        kataSandi.length < PANJANG_MIN_KATA_SANDI ->
            "Kata sandi minimal $PANJANG_MIN_KATA_SANDI karakter"
        else -> null
    }

    fun validasiUlangiKataSandi(kataSandi: String, ulangi: String): String? = when {
        ulangi.isEmpty() -> "Ulangi kata sandi wajib diisi"
        ulangi != kataSandi -> "Kata sandi tidak sama"
        else -> null
    }

    fun validasiNamaProyek(nama: String): String? {
        val bersih = nama.trim()
        return when {
            bersih.isEmpty() -> "Nama proyek wajib diisi"
            bersih.length > 50 -> "Nama proyek maksimal 50 karakter"
            else -> null
        }
    }

    fun validasiAnggaran(anggaranStr: String): String? {
        val bersih = anggaranStr.trim()
        if (bersih.isEmpty()) return null
        val nilai = bersih.toLongOrNull()
        return when {
            nilai == null -> "Anggaran harus berupa angka"
            nilai <= 0 -> "Anggaran harus lebih dari 0"
            else -> null
        }
    }
}