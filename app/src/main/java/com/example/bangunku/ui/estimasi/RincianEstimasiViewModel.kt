package com.example.bangunku.ui.estimasi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.bangunku.data.DenahRepository
import com.example.bangunku.data.MaterialRepository
import com.example.bangunku.data.PilihanDefault
import com.example.bangunku.data.ProyekRepository
import com.example.bangunku.domain.Denah
import com.example.bangunku.domain.HasilEstimasi
import com.example.bangunku.domain.KalkulatorEstimasi
import com.example.bangunku.domain.KebutuhanBeliMaterial
import com.example.bangunku.domain.KonversiSatuanMaterial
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

data class DetailPerhitungan(
    val jumlahDinding: Int,
    val luasDindingKotor: Double,
    val luasBukaanPintu: Double,
    val luasBukaanJendela: Double,
    val luasDindingBersih: Double,
    val jumlahPintu: Int,
    val jumlahJendela: Int,
    val jumlahRuangan: Int,
    val luasLantai: Double,
    val sudutAtap: Double,
    val cosSudutAtap: Double,
    val luasAtap: Double,
)

fun hitungDetailPerhitungan(denah: Denah): DetailPerhitungan {
    val pintuPerDinding = denah.pintu.groupBy { it.dindingId }
    val jendelaPerDinding = denah.jendela.groupBy { it.dindingId }
    val luasDindingKotor = denah.dinding.sumOf { it.panjang * it.tinggi }
    val luasBukaanPintu = denah.pintu.sumOf { it.luas }
    val luasBukaanJendela = denah.jendela.sumOf { it.luas }
    val luasDindingBersih = denah.dinding.sumOf { d ->
        val bruto = d.panjang * d.tinggi
        val bukaan = pintuPerDinding[d.id].orEmpty().sumOf { it.luas } +
            jendelaPerDinding[d.id].orEmpty().sumOf { it.luas }
        (bruto - bukaan).coerceAtLeast(0.0)
    }
    val luasLantai = denah.ruangan.sumOf { it.luas }
    val sudut = denah.sudutAtap
    val cosSudut = kotlin.math.cos(Math.toRadians(sudut))
    val luasAtap = if (cosSudut != 0.0) luasLantai / cosSudut else luasLantai

    return DetailPerhitungan(
        jumlahDinding = denah.dinding.size,
        luasDindingKotor = luasDindingKotor,
        luasBukaanPintu = luasBukaanPintu,
        luasBukaanJendela = luasBukaanJendela,
        luasDindingBersih = luasDindingBersih,
        jumlahPintu = denah.pintu.size,
        jumlahJendela = denah.jendela.size,
        jumlahRuangan = denah.ruangan.size,
        luasLantai = luasLantai,
        sudutAtap = sudut,
        cosSudutAtap = cosSudut,
        luasAtap = luasAtap,
    )
}

data class RincianEstimasiUiState(
    val sedangMemuat: Boolean = true,
    val namaProyek: String = "",
    val hasil: HasilEstimasi? = null,
    val ringkasanAnggaran: RingkasanAnggaran? = null,
    val denahKosong: Boolean = false,
    val detailPerhitungan: DetailPerhitungan? = null,
    val kebutuhanBeli: List<KebutuhanBeliMaterial> = emptyList(),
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
            val denahDomain = denah.keDomain()
            val pilihanMap = PilihanDefault.bangun(material, pdp.pilihan)
            val hasil = if (pilihanMap != null) {
                runCatching {
                    KalkulatorEstimasi.hitung(
                        denahDomain,
                        pilihanMap,
                        pdp.proyek.faktorCadangan,
                    )
                }.getOrNull()
            } else {
                null
            }
            val detailPerhitungan = if (hasil != null) {
                hitungDetailPerhitungan(denahDomain)
            } else {
                null
            }
            val anggaran = pdp.proyek.anggaran
            val ringkasanAnggaran = if (anggaran != null && hasil != null) {
                hitungRingkasanAnggaran(anggaran, hasil.totalBiaya)
            } else {
                null
            }
            val kebutuhanBeli = if (hasil != null) {
                KonversiSatuanMaterial.hitungSemua(hasil)
            } else {
                emptyList()
            }
            RincianEstimasiUiState(
                sedangMemuat = false,
                namaProyek = pdp.proyek.namaProyek,
                hasil = hasil,
                ringkasanAnggaran = ringkasanAnggaran,
                denahKosong = denah.ruangan.isEmpty(),
                detailPerhitungan = detailPerhitungan,
                kebutuhanBeli = kebutuhanBeli,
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
