package com.example.bangunku.ui.template

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.bangunku.data.DenahLengkap
import com.example.bangunku.data.DenahRepository
import com.example.bangunku.data.ProyekRepository
import com.example.bangunku.data.TemplateDenganDenah
import com.example.bangunku.data.TemplateRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn

class PilihTemplateViewModel(
    private val templateRepository: TemplateRepository,
    private val proyekRepository: ProyekRepository,
    private val denahRepository: DenahRepository,
    val proyekId: Long,
) : ViewModel() {

    val daftarTemplate: StateFlow<List<TemplateDenganDenah>> =
        templateRepository.semuaTemplateDenganDenah()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val denahProyek: StateFlow<DenahLengkap?> =
        proyekRepository.proyek(proyekId).flatMapLatest { proyek ->
            if (proyek != null) denahRepository.denahLengkap(proyek.denahId) else flowOf(null)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    var sedangMemuat by mutableStateOf(false)
        private set

    suspend fun terapkanPilihan(idTemplate: Long?): Boolean {
        sedangMemuat = true
        return try {
            if (idTemplate == null) {
                templateRepository.terapkanDenahKosong(proyekId)
            } else {
                templateRepository.terapkanKeProyek(proyekId, idTemplate)
            }
            true
        } catch (e: Exception) {
            false
        } finally {
            sedangMemuat = false
        }
    }

    companion object {
        fun pabrik(
            templateRepository: TemplateRepository,
            proyekRepository: ProyekRepository,
            denahRepository: DenahRepository,
            proyekId: Long,
        ) = viewModelFactory {
            initializer {
                PilihTemplateViewModel(
                    templateRepository,
                    proyekRepository,
                    denahRepository,
                    proyekId,
                )
            }
        }
    }
}
