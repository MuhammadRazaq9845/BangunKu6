package com.example.bangunku.data

class PenggunaRepository(private val dao: PenggunaDao) {
    fun semuaPengguna() = dao.semuaPengguna()
    fun cariByEmail(email: String) = dao.cariByEmail(email)
    suspend fun sisipkan(pengguna: PenggunaEntity): Long = dao.sisipkan(pengguna)
}
