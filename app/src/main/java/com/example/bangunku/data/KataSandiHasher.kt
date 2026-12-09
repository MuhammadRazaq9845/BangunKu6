package com.example.bangunku.data

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Hash kata sandi dengan PBKDF2WithHmacSHA256 + salt acak per pengguna.
 *
 * Format string yang disimpan di kolom kataSandi (dipisah tanda dolar):
 *   pbkdf2_sha256$<iterasi>$<salt hex>$<hash hex>
 * Contoh: pbkdf2_sha256$120000$a1b2...$9f8e...
 *
 * Kata sandi asli tidak pernah disimpan atau di-log.
 * Pakai hex (bukan Base64) supaya jalan juga di unit test JVM.
 */
object KataSandiHasher {
    private const val ALGORITMA = "PBKDF2WithHmacSHA256"
    private const val PENANDA = "pbkdf2_sha256"
    private const val PEMISAH = "\$"
    private const val ITERASI = 120_000
    private const val UKURAN_SALT_BYTE = 16
    private const val UKURAN_HASH_BIT = 256

    private val acak = SecureRandom()

    /** Membuat string "penanda$iterasi$salt$hash" dengan salt baru setiap dipanggil. */
    fun hash(kataSandi: String): String {
        val salt = ByteArray(UKURAN_SALT_BYTE).also { acak.nextBytes(it) }
        val hash = turunkan(kataSandi, salt, ITERASI, UKURAN_HASH_BIT)
        return listOf(PENANDA, ITERASI.toString(), keHex(salt), keHex(hash))
            .joinToString(PEMISAH)
    }

    /** True kalau kata sandi cocok. Format rusak = false (tidak pernah crash). */
    fun verifikasi(kataSandi: String, tersimpan: String): Boolean {
        val bagian = tersimpan.split(PEMISAH)
        if (bagian.size != 4 || bagian[0] != PENANDA) return false
        val iterasi = bagian[1].toIntOrNull()?.takeIf { it > 0 } ?: return false
        val salt = dariHex(bagian[2]) ?: return false
        val hashTersimpan = dariHex(bagian[3]) ?: return false
        if (salt.isEmpty() || hashTersimpan.isEmpty()) return false

        val hashBaru = turunkan(kataSandi, salt, iterasi, hashTersimpan.size * 8)
        // Perbandingan waktu konstan (tidak berhenti di byte pertama yang beda).
        return MessageDigest.isEqual(hashTersimpan, hashBaru)
    }

    private fun turunkan(kataSandi: String, salt: ByteArray, iterasi: Int, ukuranBit: Int): ByteArray {
        val spec = PBEKeySpec(kataSandi.toCharArray(), salt, iterasi, ukuranBit)
        try {
            return SecretKeyFactory.getInstance(ALGORITMA).generateSecret(spec).encoded
        } finally {
            spec.clearPassword() // hapus salinan kata sandi dari memori
        }
    }

    private fun keHex(bytes: ByteArray): String =
        bytes.joinToString("") { "%02x".format(it) }

    private fun dariHex(teks: String): ByteArray? {
        if (teks.length % 2 != 0) return null
        return try {
            ByteArray(teks.length / 2) { i ->
                teks.substring(i * 2, i * 2 + 2).toInt(16).toByte()
            }
        } catch (e: NumberFormatException) {
            null
        }
    }
}