package com.example.bangunku.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ValidasiFormTest {

    @Test
    fun nama_kosongDitolak_terisiDiterima() {
        assertNotNull(ValidasiForm.validasiNama(""))
        assertNotNull(ValidasiForm.validasiNama("   "))
        assertNull(ValidasiForm.validasiNama("Budi"))
    }

    @Test
    fun email_formatBenarDiterima() {
        assertNull(ValidasiForm.validasiEmail("budi@contoh.com"))
        assertNull(ValidasiForm.validasiEmail("  budi.s+tes@mail.co.id  "))
        assertNull(ValidasiForm.validasiEmail("admin@bangunku.local"))
    }

    @Test
    fun email_formatSalahDitolak() {
        assertEquals("Email wajib diisi", ValidasiForm.validasiEmail(""))
        assertNotNull(ValidasiForm.validasiEmail("budi"))
        assertNotNull(ValidasiForm.validasiEmail("budi@"))
        assertNotNull(ValidasiForm.validasiEmail("budi@contoh"))
        assertNotNull(ValidasiForm.validasiEmail("@contoh.com"))
        assertNotNull(ValidasiForm.validasiEmail("bu di@contoh.com"))
    }

    @Test
    fun kataSandi_minimalEnamKarakter() {
        assertNotNull(ValidasiForm.validasiKataSandi(""))
        assertEquals("Kata sandi minimal 6 karakter", ValidasiForm.validasiKataSandi("12345"))
        assertNull(ValidasiForm.validasiKataSandi("123456"))
        assertNull(ValidasiForm.validasiKataSandi("kata sandi panjang"))
    }

    @Test
    fun ulangiKataSandi_harusSama() {
        assertNull(ValidasiForm.validasiUlangiKataSandi("abcdef", "abcdef"))
        assertEquals("Kata sandi tidak sama", ValidasiForm.validasiUlangiKataSandi("abcdef", "abcdeg"))
        assertNotNull(ValidasiForm.validasiUlangiKataSandi("abcdef", ""))
    }

    @Test
    fun namaProyek_kosongDitolak_terlaluPanjangDitolak_validDiterima() {
        assertEquals("Nama proyek wajib diisi", ValidasiForm.validasiNamaProyek(""))
        assertEquals("Nama proyek wajib diisi", ValidasiForm.validasiNamaProyek("   "))
        assertEquals("Nama proyek maksimal 50 karakter", ValidasiForm.validasiNamaProyek("a".repeat(51)))
        assertNull(ValidasiForm.validasiNamaProyek("Rumah Impian Tipe 36"))
        assertNull(ValidasiForm.validasiNamaProyek("a".repeat(50)))
    }

    @Test
    fun anggaran_kosongDiterima_nolAtauNegatifDitolak_bukanAngkaDitolak_positifDiterima() {
        assertNull(ValidasiForm.validasiAnggaran(""))
        assertNull(ValidasiForm.validasiAnggaran("   "))
        assertEquals("Anggaran harus lebih dari 0", ValidasiForm.validasiAnggaran("0"))
        assertEquals("Anggaran harus lebih dari 0", ValidasiForm.validasiAnggaran("-50000"))
        assertEquals("Anggaran harus berupa angka", ValidasiForm.validasiAnggaran("abc"))
        assertNull(ValidasiForm.validasiAnggaran("150000000"))
    }
}