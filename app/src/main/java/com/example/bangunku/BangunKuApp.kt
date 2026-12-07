package com.example.bangunku

import android.app.Application
import androidx.room.Room
import com.example.bangunku.data.BangunKuDatabase
import com.example.bangunku.data.DataAwal
import com.example.bangunku.data.DenahRepository
import com.example.bangunku.data.MaterialRepository
import com.example.bangunku.data.PenggunaRepository
import com.example.bangunku.data.ProyekRepository
import com.example.bangunku.data.TemplateRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Pengganti DI (tanpa Hilt): menyimpan database dan repository secara lazy.
 * Diakses dari UI lewat `LocalContext.current.applicationContext as BangunKuApp`.
 */
class BangunKuApp : Application() {

    private val cakupanAplikasi = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val database: BangunKuDatabase by lazy {
        Room.databaseBuilder(applicationContext, BangunKuDatabase::class.java, "bangunku.db")
            // SEMENTARA, hanya masa pengembangan: skema berubah => semua data dihapus lalu
            // dibuat ulang (dan data awal diisi lagi). Ganti dengan Migration sebelum rilis.
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()
    }

    val penggunaRepository by lazy { PenggunaRepository(database.penggunaDao()) }
    val materialRepository by lazy { MaterialRepository(database.materialDao()) }
    val templateRepository by lazy { TemplateRepository(database.templateDao()) }
    val proyekRepository by lazy { ProyekRepository(database.proyekDao()) }
    val denahRepository by lazy { DenahRepository(database.denahDao()) }

    override fun onCreate() {
        super.onCreate()
        // Pengisian data awal berjalan di latar belakang. UI yang terbuka lebih dulu tidak
        // masalah: Flow Room otomatis mengirim ulang daftar begitu tabel terisi.
        cakupanAplikasi.launch { DataAwal.isiJikaKosong(database) }
    }
}
