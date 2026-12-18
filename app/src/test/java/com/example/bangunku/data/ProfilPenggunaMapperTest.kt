package com.example.bangunku.data

import org.junit.Assert.assertEquals
import org.junit.Test

class ProfilPenggunaMapperTest {

    @Test
    fun petakanPeran_mengenaliAdminDanDefaultPelanggan() {
        assertEquals(Peran.ADMIN, ProfilPenggunaMapper.petakanPeran("ADMIN"))
        assertEquals(Peran.ADMIN, ProfilPenggunaMapper.petakanPeran("admin"))
        assertEquals(Peran.PELANGGAN, ProfilPenggunaMapper.petakanPeran("PELANGGAN"))
        assertEquals(Peran.PELANGGAN, ProfilPenggunaMapper.petakanPeran(""))
        assertEquals(Peran.PELANGGAN, ProfilPenggunaMapper.petakanPeran(null))
        assertEquals(Peran.PELANGGAN, ProfilPenggunaMapper.petakanPeran("LAINNYA"))
    }

    @Test
    fun keDokumenFirestore_menghasilkanKeyDanNilaiYangTepat() {
        val dokumen = ProfilPenggunaMapper.keDokumenFirestore(
            nama = "Budi Santoso",
            email = "budi@example.com",
            peran = Peran.PELANGGAN,
            createdAt = 1_700_000_000_000L,
        )

        assertEquals(4, dokumen.size)
        assertEquals("Budi Santoso", dokumen["nama"])
        assertEquals("budi@example.com", dokumen["email"])
        assertEquals("PELANGGAN", dokumen["role"])
        assertEquals(1_700_000_000_000L, dokumen["createdAt"])
    }

    @Test
    fun dariDokumenFirestore_memetakanDataLengkapAdmin() {
        val pengguna = ProfilPenggunaMapper.dariDokumenFirestore(
            uid = "uid-admin-1",
            idLokal = 10L,
            data = mapOf(
                "nama" to "Admin BangunKu",
                "email" to "admin@bangunku.id",
                "role" to "ADMIN",
            ),
            emailFallback = "fallback@bangunku.id",
        )

        assertEquals(
            PenggunaAktif(
                uid = "uid-admin-1",
                idLokal = 10L,
                nama = "Admin BangunKu",
                email = "admin@bangunku.id",
                peran = Peran.ADMIN,
            ),
            pengguna,
        )
    }

    @Test
    fun dariDokumenFirestore_memetakanDataLengkapPelanggan() {
        val pengguna = ProfilPenggunaMapper.dariDokumenFirestore(
            uid = "uid-user-2",
            idLokal = 22L,
            data = mapOf(
                "nama" to "Siti Rahma",
                "email" to "siti@example.com",
                "role" to "PELANGGAN",
            ),
            emailFallback = "fallback@example.com",
        )

        assertEquals(
            PenggunaAktif(
                uid = "uid-user-2",
                idLokal = 22L,
                nama = "Siti Rahma",
                email = "siti@example.com",
                peran = Peran.PELANGGAN,
            ),
            pengguna,
        )
    }

    @Test
    fun dariDokumenFirestore_dataNullAtauKosongMenggunakanFallbackEmail() {
        val dariNull = ProfilPenggunaMapper.dariDokumenFirestore(
            uid = "uid-3",
            idLokal = 3L,
            data = null,
            emailFallback = "andi.wijaya@example.com",
        )
        assertEquals(
            PenggunaAktif(
                uid = "uid-3",
                idLokal = 3L,
                nama = "andi.wijaya",
                email = "andi.wijaya@example.com",
                peran = Peran.PELANGGAN,
            ),
            dariNull,
        )

        val dariKosong = ProfilPenggunaMapper.dariDokumenFirestore(
            uid = "uid-4",
            idLokal = 4L,
            data = mapOf(
                "nama" to "   ",
                "email" to "",
                "role" to "",
            ),
            emailFallback = "rina@example.com",
        )
        assertEquals(
            PenggunaAktif(
                uid = "uid-4",
                idLokal = 4L,
                nama = "rina",
                email = "rina@example.com",
                peran = Peran.PELANGGAN,
            ),
            dariKosong,
        )
    }
}
