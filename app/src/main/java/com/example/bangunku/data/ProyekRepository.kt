package com.example.bangunku.data

class ProyekRepository(private val dao: ProyekDao) {
    fun proyekMilik(penggunaId: Long) = dao.proyekMilik(penggunaId)
    fun proyek(id: Long) = dao.proyek(id)
    fun proyekDenganPilihan(id: Long) = dao.proyekDenganPilihan(id)
    suspend fun simpanPilihan(pilihan: PilihanMaterialEntity) = dao.simpanPilihan(pilihan)
}
