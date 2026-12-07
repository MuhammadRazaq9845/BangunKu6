package com.example.bangunku.ui.material

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.bangunku.data.JenisKomponen
import com.example.bangunku.data.MaterialEntity
import com.example.bangunku.data.MaterialRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class PilihMaterialViewModel(repository: MaterialRepository) : ViewModel() {

    /**
     * Material dikelompokkan per komponen, urutan kelompok mengikuti urutan enum
     * (bukan urutan alfabet). Kelompok kosong dibuang. Kosong total = data awal belum masuk.
     */
    val daftarPerKomponen: StateFlow<List<Pair<JenisKomponen, List<MaterialEntity>>>> =
        repository.semuaMaterial()
            .map { semua ->
                JenisKomponen.entries
                    .map { komponen -> komponen to semua.filter { it.komponen == komponen } }
                    .filter { (_, daftar) -> daftar.isNotEmpty() }
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    companion object {
        fun pabrik(repository: MaterialRepository) = viewModelFactory {
            initializer { PilihMaterialViewModel(repository) }
        }
    }
}
