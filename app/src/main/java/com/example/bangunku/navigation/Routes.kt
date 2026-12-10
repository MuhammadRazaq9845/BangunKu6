package com.example.bangunku.navigation

object Routes {
    const val LOGIN = "login"
    const val REGISTRASI = "registrasi"
    const val BERANDA = "beranda"
    const val PILIH_TEMPLATE = "pilih_template"
    const val EDITOR_DENAH = "editor_denah"
    const val PILIH_MATERIAL = "pilih_material"
    const val RINCIAN_ESTIMASI = "rincian_estimasi"
    const val ADMIN = "admin"

    const val ARG_PROYEK_ID = "proyekId"

    const val PILIH_TEMPLATE_POLA = "$PILIH_TEMPLATE/{$ARG_PROYEK_ID}"
    const val EDITOR_DENAH_POLA = "$EDITOR_DENAH/{$ARG_PROYEK_ID}"
    const val PILIH_MATERIAL_POLA = "$PILIH_MATERIAL/{$ARG_PROYEK_ID}"
    const val RINCIAN_ESTIMASI_POLA = "$RINCIAN_ESTIMASI/{$ARG_PROYEK_ID}"

    fun pilihTemplate(proyekId: Long) = "$PILIH_TEMPLATE/$proyekId"
    fun editorDenah(proyekId: Long) = "$EDITOR_DENAH/$proyekId"
    fun pilihMaterial(proyekId: Long) = "$PILIH_MATERIAL/$proyekId"
    fun rincianEstimasi(proyekId: Long) = "$RINCIAN_ESTIMASI/$proyekId"
}
