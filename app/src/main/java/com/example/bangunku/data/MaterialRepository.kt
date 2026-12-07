package com.example.bangunku.data

class MaterialRepository(private val dao: MaterialDao) {
    fun semuaMaterial() = dao.semuaMaterial()
    fun materialPerKomponen(komponen: JenisKomponen) = dao.materialPerKomponen(komponen)
    suspend fun ubahHarga(id: Long, harga: Long) = dao.ubahHarga(id, harga)
}
