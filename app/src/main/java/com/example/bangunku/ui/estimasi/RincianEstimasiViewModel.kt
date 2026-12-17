package com.example.bangunku.ui.estimasi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.bangunku.data.DenahRepository
import com.example.bangunku.data.MaterialRepository
import com.example.bangunku.data.PilihanDefault
import com.example.bangunku.data.ProyekRepository
import com.example.bangunku.domain.HasilEstimasi
import com.example.bangunku.domain.KalkulatorEstimasi
import com.example.bangunku.domain.keDomain
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class RingkasanAnggaran(
    val anggaran: Long,
    val selisih: Long,
    val melebihi: Boolean,
)

fun hitungRingkasanAnggaran(anggaran: Long, totalBiaya: Long): RingkasanAnggaran {
    val selisih = anggaran - totalBiaya
    return RingkasanAnggaran(
        anggaran = anggaran,
        selisih = selisih,
        melebihi = selisih < 0L,
    )
}

fun biayaCadangan(hasil: HasilEstimasi): Long = hasil.totalBiaya - hasil.subtotal

data class RincianEstimasiUiState(
    val sedangMemuat: Boolean = true,
    val namaProyek: String = "",
    val hasil: HasilEstimasi? = null,
    val ringkasanAnggaran: RingkasanAnggaran? = null,
    val denahKosong: Boolean = false,
)

class RincianEstimasiViewModel(
    private val proyekRepository: ProyekRepository,
    private val denahRepository: DenahRepository,
    private val materialRepository: MaterialRepository,
    val proyekId: Long,
) : ViewModel() {

    @OptIn(ExperimentalCoroutinesApi::class)
    private val denahLengkap =
        proyekRepository.proyek(proyekId).flatMapLatest { proyek ->
            if (proyek != null) denahRepository.denahLengkap(proyek.denahId) else flowOf(null)
        }

    val uiState: StateFlow<RincianEstimasiUiState> =
        combine(
            denahLengkap,
            materialRepository.semuaMaterial(),
            proyekRepository.proyekDenganPilihan(proyekId),
        ) { denah, material, pdp ->
            if (pdp == null || denah == null) {
                return@combine RincianEstimasiUiState(sedangMemuat = true)
            }
            val pilihanMap = PilihanDefault.bangun(material, pdp.pilihan)
            val hasil = if (pilihanMap != null) {
                runCatching {
                    KalkulatorEstimasi.hitung(
                        denah.keDomain(),
                        pilihanMap,
                        pdp.proyek.faktorCadangan,
                    )
                }.getOrNull()
            } else {
                null
            }
            val anggaran = pdp.proyek.anggaran
            val ringkasanAnggaran = if (anggaran != null && hasil != null) {
                hitungRingkasanAnggaran(anggaran, hasil.totalBiaya)
            } else {
                null
            }
            RincianEstimasiUiState(
                sedangMemuat = false,
                namaProyek = pdp.proyek.namaProyek,
                hasil = hasil,
                ringkasanAnggaran = ringkasanAnggaran,
                denahKosong = denah.ruangan.isEmpty(),
            )
        }
            .flowOn(Dispatchers.Default)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = RincianEstimasiUiState(),
            )

    fun sinkronTotalEstimasi() {
        viewModelScope.launch {
            val hasil = uiState.value.hasil ?: return@launch
            proyekRepository.ubahTotalEstimasi(proyekId, hasil.totalBiaya)
        }
    }

    companion object {
        fun pabrik(
            proyekRepository: ProyekRepository,
            denahRepository: DenahRepository,
            materialRepository: MaterialRepository,
            proyekId: Long,
        ) = viewModelFactory {
            initializer {
                RincianEstimasiViewModel(
                    proyekRepository = proyekRepository,
                    denahRepository = denahRepository,
                    materialRepository = materialRepository,
                    proyekId = proyekId,
                )
            }
        }
    }
}
