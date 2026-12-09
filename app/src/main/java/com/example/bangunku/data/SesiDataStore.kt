package com.example.bangunku.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

// Satu-satunya instance DataStore "sesi" untuk seluruh aplikasi (delegate ini harus top-level).
internal val Context.dataStoreSesi: DataStore<Preferences> by preferencesDataStore(name = "sesi")

/** Isi sesi: siapa yang sedang login dan perannya. */
data class Sesi(val penggunaId: Long, val peran: Peran)

/** Menyimpan sesi login supaya pengguna tetap masuk setelah aplikasi ditutup. */
class SesiDataStore(private val dataStore: DataStore<Preferences>) {

    val sesi: Flow<Sesi?> = dataStore.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { prefs ->
            val id = prefs[KUNCI_ID]
            val peran = prefs[KUNCI_PERAN]?.let { runCatching { Peran.valueOf(it) }.getOrNull() }
            if (id != null && peran != null) Sesi(id, peran) else null
        }

    suspend fun simpan(penggunaId: Long, peran: Peran) {
        dataStore.edit {
            it[KUNCI_ID] = penggunaId
            it[KUNCI_PERAN] = peran.name
        }
    }

    suspend fun hapus() {
        dataStore.edit { it.clear() }
    }

    private companion object {
        val KUNCI_ID = longPreferencesKey("pengguna_id")
        val KUNCI_PERAN = stringPreferencesKey("peran")
    }
}