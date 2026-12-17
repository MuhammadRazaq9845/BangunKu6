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
import com.example.bangunku.data.JendelaEntity
import com.example.bangunku.data.MaterialRepository
import com.example.bangunku.data.PilihanDefault
import com.example.bangunku.data.PintuEntity
import com.example.bangunku.data.ProyekRepository
import com.example.bangunku.data.RuanganEntity
import com.example.bangunku.data.TemplateRepository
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
    private val templateRepository: TemplateRepository? = null,
    val templateId: Long? = null,
) : ViewModel() {

    @OptIn(ExperimentalCoroutinesApi::class)
    val denahLengkap: StateFlow<DenahLengkap?> =
        if (templateId != null && templateRepository != null) {
            templateRepository.template(templateId).flatMapLatest { t ->
                if (t != null) denahRepository.denahLengkap(t.denahId) else flowOf(null)
            }
        } else {
            proyekRepository.proyek(proyekId).flatMapLatest { proyek ->
                if (proyek != null) denahRepository.denahLengkap(proyek.denahId) else flowOf(null)
            }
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
            if (templateId != null) flowOf(null) else proyekRepository.proyekDenganPilihan(proyekId),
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

    var bukaanTerpilih by mutableStateOf<BukaanTerpilih?>(null)
        private set
    var lebarBukaanError by mutableStateOf<String?>(null)
        private set
    var tinggiBukaanError by mutableStateOf<String?>(null)
        private set
    var posisiBukaanError by mutableStateOf<String?>(null)
        private set
    var infoBukaanError by mutableStateOf<String?>(null)
        private set

    fun pilihRuangan(id: Long?) {
        bukaanTerpilih = null
        ruanganTerpilihId = id
        dindingTerpilihId = null
        drafGeser = null
        posisiAwalGeser = null
        bersihkanError()
    }

    fun pilihDinding(id: Long?) {
        bukaanTerpilih = null
        dindingTerpilihId = id
        if (id != null) {
            ruanganTerpilihId = null
            drafGeser = null
            posisiAwalGeser = null
            bersihkanError()
        }
    }

    fun pilihBukaan(jenis: JenisBukaan, id: Long?) {
        if (id == null) {
            bukaanTerpilih = null
        } else {
            bukaanTerpilih = BukaanTerpilih(jenis, id)
            ruanganTerpilihId = null
            dindingTerpilihId = null
            drafGeser = null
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
        lebarBukaanError = null
        tinggiBukaanError = null
        posisiBukaanError = null
        infoBukaanError = null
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

    fun tambahBukaan(jenis: JenisBukaan, idDinding: Long): Boolean {
        val dl = denahLengkap.value ?: return false
        val dinding = dl.dinding.firstOrNull { it.id == idDinding } ?: return false
        val panjangDinding = kotlin.math.hypot(dinding.x2 - dinding.x1, dinding.y2 - dinding.y1)

        val (defLebar, defTinggi) = when (jenis) {
            JenisBukaan.PINTU -> 0.9 to 2.1
            JenisBukaan.JENDELA -> 1.2 to 1.0
        }

        val lebar = ValidasiBukaan.round2(minOf(defLebar, panjangDinding))
        val tinggi = ValidasiBukaan.round2(minOf(defTinggi, dinding.tinggi))

        val bukaanLain = mutableListOf<Pair<Double, Double>>()
        dl.pintu.filter { it.dindingId == idDinding }.forEach { bukaanLain.add(it.posisi to it.lebar) }
        dl.jendela.filter { it.dindingId == idDinding }.forEach { bukaanLain.add(it.posisi to it.lebar) }

        val posisi = ValidasiBukaan.cariPosisiKosong(panjangDinding, lebar, bukaanLain)
        if (posisi == null) {
            infoBukaanError = "Tidak ada ruang kosong di dinding ini"
            return false
        }
        infoBukaanError = null

        viewModelScope.launch {
            val idBaru = when (jenis) {
                JenisBukaan.PINTU -> {
                    denahRepository.tambahPintu(
                        proyekId,
                        PintuEntity(
                            denahId = dl.denah.id,
                            dindingId = idDinding,
                            posisi = posisi,
                            lebar = lebar,
                            tinggi = tinggi,
                        )
                    )
                }
                JenisBukaan.JENDELA -> {
                    denahRepository.tambahJendela(
                        proyekId,
                        JendelaEntity(
                            denahId = dl.denah.id,
                            dindingId = idDinding,
                            posisi = posisi,
                            lebar = lebar,
                            tinggi = tinggi,
                        )
                    )
                }
            }
            pilihBukaan(jenis, idBaru)
        }
        return true
    }

    fun simpanBukaan(
        jenis: JenisBukaan,
        id: Long,
        lebarStr: String,
        tinggiStr: String,
        posisiStr: String,
    ): Boolean {
        val lebar = ValidasiBukaan.parseUkuran(lebarStr)
        val tinggi = ValidasiBukaan.parseUkuran(tinggiStr)
        val posisi = ValidasiBukaan.parseUkuran(posisiStr)

        val dl = denahLengkap.value ?: return false
        val info = when (jenis) {
            JenisBukaan.PINTU -> {
                val pintu = dl.pintu.firstOrNull { it.id == id } ?: return false
                val dinding = dl.dinding.firstOrNull { it.id == pintu.dindingId } ?: return false
                val panjangDinding = kotlin.math.hypot(dinding.x2 - dinding.x1, dinding.y2 - dinding.y1)
                val lain = mutableListOf<Pair<Double, Double>>()
                dl.pintu.filter { it.dindingId == pintu.dindingId && it.id != id }.forEach { lain.add(it.posisi to it.lebar) }
                dl.jendela.filter { it.dindingId == pintu.dindingId }.forEach { lain.add(it.posisi to it.lebar) }
                InfoDinding(pintu.dindingId, panjangDinding, dinding.tinggi, lain)
            }
            JenisBukaan.JENDELA -> {
                val jendela = dl.jendela.firstOrNull { it.id == id } ?: return false
                val dinding = dl.dinding.firstOrNull { it.id == jendela.dindingId } ?: return false
                val panjangDinding = kotlin.math.hypot(dinding.x2 - dinding.x1, dinding.y2 - dinding.y1)
                val lain = mutableListOf<Pair<Double, Double>>()
                dl.pintu.filter { it.dindingId == jendela.dindingId }.forEach { lain.add(it.posisi to it.lebar) }
                dl.jendela.filter { it.dindingId == jendela.dindingId && it.id != id }.forEach { lain.add(it.posisi to it.lebar) }
                InfoDinding(jendela.dindingId, panjangDinding, dinding.tinggi, lain)
            }
        }

        val hasilVal = ValidasiBukaan.periksa(lebar, tinggi, posisi, info.panjangDinding, info.tinggiDinding, info.bukaanLain)
        lebarBukaanError = hasilVal.lebarError
        tinggiBukaanError = hasilVal.tinggiError
        posisiBukaanError = hasilVal.posisiError

        if (!hasilVal.valid || lebar == null || tinggi == null || posisi == null) {
            return false
        }

        when (jenis) {
            JenisBukaan.PINTU -> {
                val pintu = dl.pintu.firstOrNull { it.id == id } ?: return false
                if (pintu.lebar != lebar || pintu.tinggi != tinggi || pintu.posisi != posisi) {
                    viewModelScope.launch {
                        denahRepository.ubahPintu(proyekId, pintu.copy(lebar = lebar, tinggi = tinggi, posisi = posisi))
                    }
                }
            }
            JenisBukaan.JENDELA -> {
                val jendela = dl.jendela.firstOrNull { it.id == id } ?: return false
                if (jendela.lebar != lebar || jendela.tinggi != tinggi || jendela.posisi != posisi) {
                    viewModelScope.launch {
                        denahRepository.ubahJendela(proyekId, jendela.copy(lebar = lebar, tinggi = tinggi, posisi = posisi))
                    }
                }
            }
        }
        return true
    }

    fun hapusBukaan(jenis: JenisBukaan, id: Long) {
        viewModelScope.launch {
            when (jenis) {
                JenisBukaan.PINTU -> denahRepository.hapusPintu(proyekId, id)
                JenisBukaan.JENDELA -> denahRepository.hapusJendela(proyekId, id)
            }
            bukaanTerpilih = null
        }
    }

    fun sinkronLuasTemplate() {
        val id = templateId ?: return
        val repo = templateRepository ?: return
        viewModelScope.launch {
            repo.perbaruiLuasDariDenah(id)
        }
    }

    fun sinkronTotalEstimasi() {
        if (templateId != null || proyekId <= 0L) return
        val total = estimasi.value?.totalBiaya ?: return
        viewModelScope.launch {
            proyekRepository.ubahTotalEstimasi(proyekId, total)
        }
    }

    private data class InfoDinding(
        val dindingId: Long,
        val panjangDinding: Double,
        val tinggiDinding: Double,
        val bukaanLain: List<Pair<Double, Double>>,
    )

    companion object {
        fun pabrik(
            denahRepository: DenahRepository,
            proyekRepository: ProyekRepository,
            materialRepository: MaterialRepository,
            proyekId: Long,
            templateRepository: TemplateRepository? = null,
            templateId: Long? = null,
        ) = viewModelFactory {
            initializer {
                EditorDenahViewModel(
                    denahRepository,
                    proyekRepository,
                    materialRepository,
                    proyekId,
                    templateRepository,
                    templateId,
                )
            }
        }
    }
}
