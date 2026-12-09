package com.example.bangunku.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class KataSandiHasherTest {

    @Test
    fun hashLaluVerifikasi_kataSandiBenar_diterima() {
        val hash = KataSandiHasher.hash("rahasia123")
        assertTrue(KataSandiHasher.verifikasi("rahasia123", hash))
    }

    @Test
    fun kataSandiSalah_ditolak() {
        val hash = KataSandiHasher.hash("rahasia123")
        assertFalse(KataSandiHasher.verifikasi("rahasia124", hash))
        assertFalse(KataSandiHasher.verifikasi("", hash))
    }

    @Test
    fun duaHashDariKataSandiSama_berbeda_karenaSalt() {
        val a = KataSandiHasher.hash("rahasia123")
        val b = KataSandiHasher.hash("rahasia123")
        assertNotEquals(a, b)
        // Walau beda, keduanya tetap bisa diverifikasi.
        assertTrue(KataSandiHasher.verifikasi("rahasia123", a))
        assertTrue(KataSandiHasher.verifikasi("rahasia123", b))
    }

    @Test
    fun formatHash_jelas_danTidakMemuatKataSandiAsli() {
        val hash = KataSandiHasher.hash("rahasia123")
        val bagian = hash.split("\$")
        assertEquals(4, bagian.size)
        assertEquals("pbkdf2_sha256", bagian[0])
        assertFalse(hash.contains("rahasia123"))
    }

    @Test
    fun formatRusak_ditolakTanpaCrash() {
        assertFalse(KataSandiHasher.verifikasi("x", "rusak"))
        assertFalse(KataSandiHasher.verifikasi("x", ""))
        assertFalse(KataSandiHasher.verifikasi("x", "pbkdf2_sha256\$abc\$zz\$yy"))
    }
}