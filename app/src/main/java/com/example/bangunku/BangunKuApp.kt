package com.example.bangunku

import android.app.Application
import androidx.room.Room
import com.example.bangunku.data.AuthRepository
import com.example.bangunku.data.BangunKuDatabase
import com.example.bangunku.data.DataAwal
import com.example.bangunku.data.DenahRepository
import com.example.bangunku.data.MaterialRepository
import com.example.bangunku.data.PenggunaRepository
import com.example.bangunku.data.ProyekRepository
import com.example.bangunku.data.SesiDataStore
import com.example.bangunku.data.TemplateRepository
import com.example.bangunku.data.dataStoreSesi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class BangunKuApp : Application() {

    private val cakupanAplikasi = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val database: BangunKuDatabase by lazy {
        Room.databaseBuilder(applicationContext, BangunKuDatabase::class.java, "bangunku.db")
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()
    }

    val penggunaRepository by lazy { PenggunaRepository(database.penggunaDao()) }
    val materialRepository by lazy { MaterialRepository(database.materialDao()) }
    val templateRepository by lazy { TemplateRepository(database) }
    val proyekRepository by lazy { ProyekRepository(database) }
    val denahRepository by lazy { DenahRepository(database.denahDao(), proyekRepository) }

    val sesiDataStore: SesiDataStore by lazy { SesiDataStore(applicationContext.dataStoreSesi) }
    val authRepository: AuthRepository by lazy {
        AuthRepository(database.penggunaDao(), sesiDataStore)
    }

    override fun onCreate() {
        super.onCreate()
        cakupanAplikasi.launch { DataAwal.isiJikaKosong(database) }
    }
}
