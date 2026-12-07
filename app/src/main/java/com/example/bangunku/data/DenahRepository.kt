package com.example.bangunku.data

class DenahRepository(private val dao: DenahDao) {
    fun denahLengkap(id: Long) = dao.denahLengkap(id)
    suspend fun hapusDenah(id: Long) = dao.hapusDenah(id)
}
