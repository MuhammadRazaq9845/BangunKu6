package com.example.bangunku.ui.material

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.bangunku.data.DenahLengkap
import com.example.bangunku.data.DenahRepository
import com.example.bangunku.data.JenisKomponen
import com.example.bangunku.data.MaterialEntity
import com.example.bangunku.data.MaterialRepository
import com.example.bangunku.data.PilihanDefault
import com.example.bangunku.data.PilihanMaterialEntity
import com.example.bangunku.data.ProyekRepository
import com.example.bangunku.domain.HasilEstimasi
import com.example.bangunku.domain.KalkulatorEstimasi
import com.example.bangunku.domain.keDomain
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PilihMaterialViewModel(
    private val materialRepository: MaterialRepository,
    private val proyekRepository: ProyekRepository,
    private val denahRepository: DenahRepository,
    val proyekId: Long,
) : ViewModel() {

    /**
     * Material dikelompokkan per komponen, urutan kelompok mengikuti urutan enum
     * (bukan urutan alfabet). Kelompok kosong dibuang. Kosong total = data awal belum masuk.
     */
    val daftarPerKomponen: StateFlow<List<Pair<JenisKomponen, List<MaterialEntity>>>> =
        materialRepository.semuaMaterial()
            .map { semua ->
                JenisKomponen.entries
                    .map { komponen -> komponen to semua.filter { it.komponen == komponen } }
                    .filter { (_, daftar) -> daftar.isNotEmpty() }
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val denahLengkap: StateFlow<DenahLengkap?> =
        proyekRepository.proyek(proyekId).flatMapLatest { proyek ->
            if (proyek != null) denahRepository.denahLengkap(proyek.denahId) else flowOf(null)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val pilihanTerpilih: StateFlow<Map<JenisKomponen, Long>> =
        combine(
            materialRepository.semuaMaterial(),
            proyekRepository.proyekDenganPilihan(proyekId),
        ) { material, pdp ->
            PilihanDefault.idTerpilih(material, pdp?.pilihan.orEmpty())
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    val estimasi: StateFlow<HasilEstimasi?> =
        combine(
            denahLengkap,
            materialRepository.semuaMaterial(),
            proyekRepository.proyekDenganPilihan(proyekId),
        ) { denah, material, pdp ->
            if (denah == null) return@combine null
            val pilihanMap = PilihanDefault.bangun(material, pdp?.pilihan.orEmpty()) ?: return@combine null
            val faktorCadangan = pdp?.proyek?.faktorCadangan ?: 0.05
            runCatching {
                KalkulatorEstimasi.hitung(denah.keDomain(), pilihanMap, faktorCadangan)
            }.getOrNull()
        }
            .flowOn(Dispatchers.Default)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun pilihMaterial(komponen: JenisKomponen, materialId: Long) {
        viewModelScope.launch {
            proyekRepository.simpanPilihan(
                PilihanMaterialEntity(
                    proyekId = proyekId,
                    komponen = komponen,
                    materialId = materialId,
                ),
            )
            val pdp = proyekRepository.proyekDenganPilihan(proyekId).first() ?: return@launch
            val material = materialRepository.semuaMaterial().first()
            val denah = denahRepository.denahLengkap(pdp.proyek.denahId).first() ?: return@launch
            val pilihanMap = PilihanDefault.bangun(material, pdp.pilihan) ?: return@launch
            val hasil = runCatching {
                KalkulatorEstimasi.hitung(denah.keDomain(), pilihanMap, pdp.proyek.faktorCadangan)
            }.getOrNull() ?: return@launch
            proyekRepository.ubahTotalEstimasi(proyekId, hasil.totalBiaya)
        }
    }

    fun sinkronTotalEstimasi() {
        viewModelScope.launch {
            estimasi.value?.let {
                proyekRepository.ubahTotalEstimasi(proyekId, it.totalBiaya)
            }
        }
    }

    companion object {
        fun pabrik(
            materialRepository: MaterialRepository,
            proyekRepository: ProyekRepository,
            denahRepository: DenahRepository,
            proyekId: Long,
        ) = viewModelFactory {
            initializer {
                PilihMaterialViewModel(
                    materialRepository = materialRepository,
                    proyekRepository = proyekRepository,
                    denahRepository = denahRepository,
                    proyekId = proyekId,
                )
            }
        }
    }
}
