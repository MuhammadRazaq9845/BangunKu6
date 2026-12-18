package com.example.bangunku.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.bangunku.data.ProyekItem
import com.example.bangunku.data.ProyekRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class BerandaViewModel(
    private val proyekRepository: ProyekRepository,
    private val penggunaUid: String,
) : ViewModel() {

    val daftarProyek: StateFlow<List<ProyekItem>> =
        proyekRepository.proyekMilikUid(penggunaUid)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    suspend fun buatProyek(nama: String, anggaran: Long?): Long {
        return proyekRepository.buatProyekUntukUid(penggunaUid, nama, anggaran)
    }

    fun duplikasiProyek(idProyek: Long, onSelesai: () -> Unit) {
        viewModelScope.launch {
            val idBaru = proyekRepository.duplikasiProyek(idProyek)
            if (idBaru > 0) {
                onSelesai()
            }
        }
    }

    fun hapusProyek(idProyek: Long) {
        viewModelScope.launch {
            proyekRepository.hapusProyek(idProyek)
        }
    }

    companion object {
        fun pabrik(repository: ProyekRepository, penggunaUid: String) = viewModelFactory {
            initializer { BerandaViewModel(repository, penggunaUid) }
        }
    }
}
