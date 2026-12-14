package com.example.bangunku.ui.editor

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.bangunku.data.DenahLengkap
import com.example.bangunku.data.DenahRepository
import com.example.bangunku.data.JenisRuangan
import com.example.bangunku.data.MaterialRepository
import com.example.bangunku.data.PilihanDefault
import com.example.bangunku.data.ProyekRepository
import com.example.bangunku.data.RuanganEntity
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
import kotlinx.coroutines.withTimeoutOrNull

class EditorDenahViewModel(
    private val denahRepository: DenahRepository,
    private val proyekRepository: ProyekRepository,
    private val materialRepository: MaterialRepository,
    val proyekId: Long,
) : ViewModel() {

    @OptIn(ExperimentalCoroutinesApi::class)
    val denahLengkap: StateFlow<DenahLengkap?> =
        proyekRepository.proyek(proyekId).flatMapLatest { proyek ->
            if (proyek != null) denahRepository.denahLengkap(proyek.denahId) else flowOf(null)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val daftarTumpangTindih: StateFlow<Set<Long>> =
        denahLengkap.map { dl ->
            if (dl != null) {
                GeometriRuangan.cariDaftarTumpangTindih(dl.ruangan.map { it.keDomain() })
            } else {
                emptySet()
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    val estimasi: StateFlow<HasilEstimasi?> =
        combine(
            denahLengkap,
            materialRepository.semuaMaterial(),
            proyekRepository.proyekDenganPilihan(proyekId),
        ) { denah, material, pdp ->
            if (denah == null) return@combine null
            val pilihanList = pdp?.pilihan ?: emptyList()
            val pilihanMap = PilihanDefault.bangun(material, pilihanList) ?: return@combine null
            runCatching {
                KalkulatorEstimasi.hitung(denah.keDomain(), pilihanMap, 0.05)
            }.getOrNull()
        }
            .flowOn(Dispatchers.Default)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    var ruanganTerpilihId by mutableStateOf<Long?>(null)
        private set

    var dindingTerpilihId by mutableStateOf<Long?>(null)
        private set

    var drafGeser by mutableStateOf<Pair<Double, Double>?>(null)
        private set

    private var posisiAwalGeser: Pair<Double, Double>? = null

    var namaError by mutableStateOf<String?>(null)
        private set
    var panjangError by mutableStateOf<String?>(null)
        private set
    var lebarError by mutableStateOf<String?>(null)
        private set
    var xError by mutableStateOf<String?>(null)
        private set
    var yError by mutableStateOf<String?>(null)
        private set
    var jarakError by mutableStateOf<String?>(null)
        private set

    var tebalError by mutableStateOf<String?>(null)
        private set
    var tinggiError by mutableStateOf<String?>(null)
        private set

    fun pilihRuangan(id: Long?) {
        ruanganTerpilihId = id
        dindingTerpilihId = null
        drafGeser = null
        posisiAwalGeser = null
        bersihkanError()
    }

    fun pilihDinding(id: Long?) {
        dindingTerpilihId = id
        if (id != null) {
            ruanganTerpilihId = null
            drafGeser = null
            posisiAwalGeser = null
            bersihkanError()
        }
    }

    fun bersihkanError() {
        namaError = null
        panjangError = null
        lebarError = null
        xError = null
        yError = null
        jarakError = null
        tebalError = null
        tinggiError = null
    }

    fun tambahRuangan(jenis: JenisRuangan) {
        viewModelScope.launch {
            val dl = denahLengkap.value ?: return@launch
            val sejenis = dl.ruangan.count { it.jenis == jenis }
            val (ukuranDefault, namaOtomatis) = GeometriRuangan.ukuranDefaultDanNama(jenis, sejenis)
            val (xKosong, yKosong) = GeometriRuangan.cariTempatKosong(
                dl.ruangan.map { it.keDomain() },
                ukuranDefault.first,
                ukuranDefault.second,
            )

            val baru = RuanganEntity(
                denahId = dl.denah.id,
                nama = namaOtomatis,
                jenis = jenis,
                x = xKosong,
                y = yKosong,
                panjang = ukuranDefault.first,
                lebar = ukuranDefault.second,
            )

            val idBaru = denahRepository.sisipkanSatuRuangan(proyekId, baru)
            pilihRuangan(idBaru)
        }
    }

    fun mulaiGeser(id: Long) {
        val dl = denahLengkap.value ?: return
        val r = dl.ruangan.firstOrNull { it.id == id } ?: return
        posisiAwalGeser = r.x to r.y
    }

    fun geserKe(totalDxMeters: Double, totalDyMeters: Double) {
        val id = ruanganTerpilihId ?: return
        val dl = denahLengkap.value ?: return
        val r = dl.ruangan.firstOrNull { it.id == id } ?: return
        val posAwal = posisiAwalGeser ?: (r.x to r.y)

        val newX = maxOf(0.0, GeometriRuangan.snap(posAwal.first + totalDxMeters, 0.1))
        val newY = maxOf(0.0, GeometriRuangan.snap(posAwal.second + totalDyMeters, 0.1))
        drafGeser = newX to newY
    }

    fun selesaiGeser() {
        val id = ruanganTerpilihId ?: return
        val draf = drafGeser
        posisiAwalGeser = null

        if (draf != null) {
            val dl = denahLengkap.value
            val r = dl?.ruangan?.firstOrNull { it.id == id }
            if (r != null && (draf.first != r.x || draf.second != r.y)) {
                viewModelScope.launch {
                    denahRepository.perbaruiRuangan(proyekId, r.copy(x = draf.first, y = draf.second))
                    withTimeoutOrNull(1500) {
                        denahLengkap.first { lengkap ->
                            val updatedR = lengkap?.ruangan?.firstOrNull { it.id == id }
                            updatedR != null && updatedR.x == draf.first && updatedR.y == draf.second
                        }
                    }
                    if (drafGeser == draf) {
                        drafGeser = null
                    }
                }
            } else {
                drafGeser = null
            }
        } else {
            drafGeser = null
        }
    }

    fun batalGeser() {
        posisiAwalGeser = null
        drafGeser = null
    }

    fun simpanNama(id: Long, namaBaru: String): Boolean {
        val bersih = namaBaru.trim()
        if (bersih.isEmpty()) {
            namaError = "Nama tidak boleh kosong"
            return false
        }
        namaError = null
        val dl = denahLengkap.value ?: return false
        val r = dl.ruangan.firstOrNull { it.id == id } ?: return false
        if (r.nama != bersih) {
            viewModelScope.launch {
                denahRepository.perbaruiRuangan(proyekId, r.copy(nama = bersih))
            }
        }
        return true
    }

    fun simpanUkuran(id: Long, panjangStr: String, lebarStr: String): Boolean {
        var valid = true
        val pVal = GeometriRuangan.parseMeter(panjangStr, izinkanNol = false)
        if (pVal == null || pVal <= 0.0 || pVal > 30.0) {
            panjangError = "Panjang harus > 0 dan <= 30 m"
            valid = false
        } else {
            panjangError = null
        }

        val lVal = GeometriRuangan.parseMeter(lebarStr, izinkanNol = false)
        if (lVal == null || lVal <= 0.0 || lVal > 30.0) {
            lebarError = "Lebar harus > 0 dan <= 30 m"
            valid = false
        } else {
            lebarError = null
        }

        if (!valid || pVal == null || lVal == null) return false

        val dl = denahLengkap.value ?: return false
        val r = dl.ruangan.firstOrNull { it.id == id } ?: return false
        if (r.panjang != pVal || r.lebar != lVal) {
            viewModelScope.launch {
                denahRepository.perbaruiRuangan(proyekId, r.copy(panjang = pVal, lebar = lVal))
            }
        }
        return true
    }

    fun simpanPosisi(id: Long, xStr: String, yStr: String): Boolean {
        var valid = true
        val xVal = GeometriRuangan.parseMeter(xStr, izinkanNol = true)
        if (xVal == null) {
            xError = "Posisi X harus angka >= 0"
            valid = false
        } else {
            xError = null
        }

        val yVal = GeometriRuangan.parseMeter(yStr, izinkanNol = true)
        if (yVal == null) {
            yError = "Posisi Y harus angka >= 0"
            valid = false
        } else {
            yError = null
        }

        if (!valid || xVal == null || yVal == null) return false

        val dl = denahLengkap.value ?: return false
        val r = dl.ruangan.firstOrNull { it.id == id } ?: return false
        if (r.x != xVal || r.y != yVal) {
            viewModelScope.launch {
                denahRepository.perbaruiRuangan(proyekId, r.copy(x = xVal, y = yVal))
            }
        }
        return true
    }

    fun simpanJarakKiri(id: Long, jarakStr: String): Boolean {
        val jVal = GeometriRuangan.parseMeter(jarakStr, izinkanNol = true)
        if (jVal == null) {
            jarakError = "Jarak harus angka >= 0"
            return false
        }
        jarakError = null

        val dl = denahLengkap.value ?: return false
        val r = dl.ruangan.firstOrNull { it.id == id } ?: return false
        val listDomain = dl.ruangan.map { it.keDomain() }
        val xBaru = GeometriRuangan.geserKeJarak(r.keDomain(), listDomain, jVal)
        if (r.x != xBaru) {
            viewModelScope.launch {
                denahRepository.perbaruiRuangan(proyekId, r.copy(x = xBaru))
            }
        }
        return true
    }

    fun hapusRuangan(id: Long) {
        viewModelScope.launch {
            denahRepository.hapusRuangan(proyekId, id)
            if (ruanganTerpilihId == id) {
                pilihRuangan(null)
            }
        }
    }

    fun simpanDinding(id: Long, tebalCmStr: String, tinggiStr: String): Boolean {
        val tVal = ValidasiDinding.parseTebalMeter(tebalCmStr)
        if (tVal == null) {
            tebalError = "Tebal harus 1-50 cm"
        } else {
            tebalError = null
        }

        val tgVal = ValidasiDinding.parseTinggiMeter(tinggiStr)
        if (tgVal == null) {
            tinggiError = "Tinggi harus 1-10 m"
        } else {
            tinggiError = null
        }

        if (tVal == null || tgVal == null) return false

        val dl = denahLengkap.value ?: return false
        val d = dl.dinding.firstOrNull { it.id == id } ?: return false
        if (d.tebal != tVal || d.tinggi != tgVal) {
            viewModelScope.launch {
                denahRepository.ubahDinding(proyekId, id, tVal, tgVal)
            }
        }
        return true
    }

    fun terapkanKeSemuaDinding(tebalCmStr: String, tinggiStr: String): Boolean {
        val tVal = ValidasiDinding.parseTebalMeter(tebalCmStr)
        if (tVal == null) {
            tebalError = "Tebal harus 1-50 cm"
        } else {
            tebalError = null
        }

        val tgVal = ValidasiDinding.parseTinggiMeter(tinggiStr)
        if (tgVal == null) {
            tinggiError = "Tinggi harus 1-10 m"
        } else {
            tinggiError = null
        }

        if (tVal == null || tgVal == null) return false

        val dl = denahLengkap.value ?: return false
        viewModelScope.launch {
            denahRepository.ubahSemuaDinding(proyekId, dl.denah.id, tVal, tgVal)
        }
        return true
    }

    companion object {
        fun pabrik(
            denahRepository: DenahRepository,
            proyekRepository: ProyekRepository,
            materialRepository: MaterialRepository,
            proyekId: Long,
        ) = viewModelFactory {
            initializer {
                EditorDenahViewModel(
                    denahRepository,
                    proyekRepository,
                    materialRepository,
                    proyekId,
                )
            }
        }
    }
}
