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
import com.example.bangunku.data.ProyekRepository
import com.example.bangunku.data.RuanganEntity
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class EditorDenahViewModel(
    private val denahRepository: DenahRepository,
    private val proyekRepository: ProyekRepository,
    val proyekId: Long,
) : ViewModel() {

    @OptIn(ExperimentalCoroutinesApi::class)
    val denahLengkap: StateFlow<DenahLengkap?> =
        proyekRepository.proyek(proyekId).flatMapLatest { proyek ->
            if (proyek != null) denahRepository.denahLengkap(proyek.denahId) else flowOf(null)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val daftarTumpangTindih: StateFlow<Set<Long>> =
        denahLengkap.map { dl ->
            if (dl != null) GeometriRuangan.cariDaftarTumpangTindihEntity(dl.ruangan) else emptySet()
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    var ruanganTerpilihId by mutableStateOf<Long?>(null)
        private set

    var drafGeser by mutableStateOf<Pair<Double, Double>?>(null)
        private set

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

    fun pilihRuangan(id: Long?) {
        ruanganTerpilihId = id
        drafGeser = null
        bersihkanError()
    }

    fun bersihkanError() {
        namaError = null
        panjangError = null
        lebarError = null
        xError = null
        yError = null
        jarakError = null
    }

    fun tambahRuangan(jenis: JenisRuangan) {
        viewModelScope.launch {
            val dl = denahLengkap.value ?: return@launch
            val sejenis = dl.ruangan.count { it.jenis == jenis }
            val (ukuranDefault, namaOtomatis) = GeometriRuangan.ukuranDefaultDanNama(jenis, sejenis)
            val (xKosong, yKosong) = GeometriRuangan.cariTempatKosongEntity(
                dl.ruangan,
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

    fun geser(id: Long, dx: Double, dy: Double) {
        val dl = denahLengkap.value ?: return
        val r = dl.ruangan.firstOrNull { it.id == id } ?: return
        val posAwal = drafGeser ?: (r.x to r.y)
        val newX = maxOf(0.0, GeometriRuangan.snap(posAwal.first + dx))
        val newY = maxOf(0.0, GeometriRuangan.snap(posAwal.second + dy))
        drafGeser = newX to newY
    }

    fun selesaiGeser() {
        val id = ruanganTerpilihId ?: return
        val draf = drafGeser ?: return
        val dl = denahLengkap.value ?: return
        val r = dl.ruangan.firstOrNull { it.id == id } ?: return

        drafGeser = null
        if (draf.first != r.x || draf.second != r.y) {
            viewModelScope.launch {
                denahRepository.perbaruiRuangan(proyekId, r.copy(x = draf.first, y = draf.second))
            }
        }
    }

    fun ubahNama(id: Long, namaBaru: String) {
        val bersih = namaBaru.trim()
        if (bersih.isEmpty()) {
            namaError = "Nama tidak boleh kosong"
            return
        }
        namaError = null
        val dl = denahLengkap.value ?: return
        val r = dl.ruangan.firstOrNull { it.id == id } ?: return
        if (r.nama != bersih) {
            viewModelScope.launch {
                denahRepository.perbaruiRuangan(proyekId, r.copy(nama = bersih))
            }
        }
    }

    fun ubahUkuran(id: Long, panjangStr: String, lebarStr: String) {
        var valid = true
        val pVal = GeometriRuangan.parseMeter(panjangStr)
        if (pVal == null || pVal <= 0.0 || pVal > 30.0) {
            panjangError = "Panjang harus 0.1 - 30 m"
            valid = false
        } else {
            panjangError = null
        }

        val lVal = GeometriRuangan.parseMeter(lebarStr)
        if (lVal == null || lVal <= 0.0 || lVal > 30.0) {
            lebarError = "Lebar harus 0.1 - 30 m"
            valid = false
        } else {
            lebarError = null
        }

        if (!valid || pVal == null || lVal == null) return

        val dl = denahLengkap.value ?: return
        val r = dl.ruangan.firstOrNull { it.id == id } ?: return
        if (r.panjang != pVal || r.lebar != lVal) {
            viewModelScope.launch {
                denahRepository.perbaruiRuangan(proyekId, r.copy(panjang = pVal, lebar = lVal))
            }
        }
    }

    fun ubahPosisi(id: Long, xStr: String, yStr: String) {
        var valid = true
        val xVal = GeometriRuangan.parseMeter(xStr)
        if (xVal == null && xStr.trim() != "0" && xStr.trim() != "0.0" && xStr.trim() != "0,0") {
            xError = "Posisi X harus angka >= 0"
            valid = false
        } else {
            xError = null
        }

        val yVal = GeometriRuangan.parseMeter(yStr)
        if (yVal == null && yStr.trim() != "0" && yStr.trim() != "0.0" && yStr.trim() != "0,0") {
            yError = "Posisi Y harus angka >= 0"
            valid = false
        } else {
            yError = null
        }

        val finalX = if (xStr.trim() == "0" || xStr.trim() == "0.0" || xStr.trim() == "0,0") 0.0 else xVal
        val finalY = if (yStr.trim() == "0" || yStr.trim() == "0.0" || yStr.trim() == "0,0") 0.0 else yVal

        if (!valid || finalX == null || finalY == null) return

        val dl = denahLengkap.value ?: return
        val r = dl.ruangan.firstOrNull { it.id == id } ?: return
        if (r.x != finalX || r.y != finalY) {
            viewModelScope.launch {
                denahRepository.perbaruiRuangan(proyekId, r.copy(x = finalX, y = finalY))
            }
        }
    }

    fun ubahJarakKiri(id: Long, jarakStr: String) {
        val jVal = GeometriRuangan.parseMeter(jarakStr)
        if (jVal == null && jarakStr.trim() != "0" && jarakStr.trim() != "0.0" && jarakStr.trim() != "0,0") {
            jarakError = "Jarak harus angka >= 0"
            return
        }
        val finalJarak = if (jarakStr.trim() == "0" || jarakStr.trim() == "0.0" || jarakStr.trim() == "0,0") 0.0 else (jVal ?: return)
        jarakError = null

        val dl = denahLengkap.value ?: return
        val r = dl.ruangan.firstOrNull { it.id == id } ?: return
        val xBaru = GeometriRuangan.geserKeJarakEntity(r, dl.ruangan, finalJarak)
        if (r.x != xBaru) {
            viewModelScope.launch {
                denahRepository.perbaruiRuangan(proyekId, r.copy(x = xBaru))
            }
        }
    }

    fun hapusRuangan(id: Long) {
        viewModelScope.launch {
            denahRepository.hapusRuangan(proyekId, id)
            if (ruanganTerpilihId == id) {
                pilihRuangan(null)
            }
        }
    }

    companion object {
        fun pabrik(
            denahRepository: DenahRepository,
            proyekRepository: ProyekRepository,
            proyekId: Long,
        ) = viewModelFactory {
            initializer {
                EditorDenahViewModel(
                    denahRepository,
                    proyekRepository,
                    proyekId,
                )
            }
        }
    }
}
