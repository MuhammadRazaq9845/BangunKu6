package com.example.bangunku.ui.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.bangunku.data.HasilAksiAdmin
import com.example.bangunku.data.JenisKomponen
import com.example.bangunku.data.MaterialEntity
import com.example.bangunku.data.MaterialRepository
import com.example.bangunku.data.TemplateDenganDenah
import com.example.bangunku.data.TemplateRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AdminViewModel(
    private val materialRepository: MaterialRepository,
    private val templateRepository: TemplateRepository,
) : ViewModel() {

    val daftarTemplate: StateFlow<List<TemplateDenganDenah>> =
        templateRepository.semuaTemplateDenganDenah()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val daftarMaterial: StateFlow<List<MaterialEntity>> =
        materialRepository.semuaMaterial()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun tambahMaterial(
        nama: String,
        komponen: JenisKomponen,
        hargaSatuan: Long,
        onSelesai: (HasilAksiAdmin) -> Unit,
    ) {
        viewModelScope.launch {
            val hasil = materialRepository.tambahMaterial(nama, komponen, hargaSatuan)
            onSelesai(hasil)
        }
    }

    fun perbaruiHarga(
        id: Long,
        hargaBaru: Long,
        onSelesai: (HasilAksiAdmin) -> Unit,
    ) {
        viewModelScope.launch {
            val hasil = materialRepository.perbaruiHarga(id, hargaBaru)
            onSelesai(hasil)
        }
    }

    fun perbaruiMaterial(
        id: Long,
        namaBaru: String,
        hargaBaru: Long,
        onSelesai: (HasilAksiAdmin) -> Unit,
    ) {
        viewModelScope.launch {
            val hasil = materialRepository.perbaruiMaterial(id, namaBaru, hargaBaru)
            onSelesai(hasil)
        }
    }

    fun hapusMaterial(
        id: Long,
        onSelesai: (HasilAksiAdmin) -> Unit,
    ) {
        viewModelScope.launch {
            val hasil = materialRepository.hapusMaterial(id)
            onSelesai(hasil)
        }
    }

    fun tambahTemplateSederhana(
        nama: String,
        panjang: Double,
        lebar: Double,
        onSelesai: (HasilAksiAdmin) -> Unit,
    ) {
        viewModelScope.launch {
            val hasil = templateRepository.tambahTemplateSederhana(nama, panjang, lebar)
            onSelesai(hasil)
        }
    }

    fun tambahTemplateDariSalinan(
        nama: String,
        idTemplateAsal: Long,
        onSelesai: (HasilAksiAdmin) -> Unit,
    ) {
        viewModelScope.launch {
            val hasil = templateRepository.tambahTemplateDariSalinan(nama, idTemplateAsal)
            onSelesai(hasil)
        }
    }

    fun ubahNamaTemplate(
        id: Long,
        namaBaru: String,
        onSelesai: (HasilAksiAdmin) -> Unit,
    ) {
        viewModelScope.launch {
            val hasil = templateRepository.ubahNamaTemplate(id, namaBaru)
            onSelesai(hasil)
        }
    }

    fun hapusTemplate(
        id: Long,
        onSelesai: (HasilAksiAdmin) -> Unit,
    ) {
        viewModelScope.launch {
            val hasil = templateRepository.hapusTemplate(id)
            onSelesai(hasil)
        }
    }

    companion object {
        fun pabrik(
            materialRepository: MaterialRepository,
            templateRepository: TemplateRepository,
        ) = viewModelFactory {
            initializer { AdminViewModel(materialRepository, templateRepository) }
        }
    }
}
