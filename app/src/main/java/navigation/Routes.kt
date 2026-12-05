package com.example.bangunku.navigation

// Semua nama rute dikumpulkan di satu tempat supaya tidak ada salah ketik.
object Routes {
    const val LOGIN = "login"
    const val BERANDA = "beranda"
    const val PILIH_TEMPLATE = "pilih_template"
    const val EDITOR_DENAH = "editor_denah"
    const val PILIH_MATERIAL = "pilih_material"
    const val RINCIAN_ESTIMASI = "rincian_estimasi"
    const val ADMIN = "com/example/bangunku/ui/admin"

    const val ARG_PROYEK_ID = "proyekId"

    // Pola rute untuk NavHost, contoh: "editor_denah/{proyekId}"
    const val EDITOR_DENAH_POLA = "$EDITOR_DENAH/{$ARG_PROYEK_ID}"
    const val PILIH_MATERIAL_POLA = "$PILIH_MATERIAL/{$ARG_PROYEK_ID}"
    const val RINCIAN_ESTIMASI_POLA = "$RINCIAN_ESTIMASI/{$ARG_PROYEK_ID}"

    // Rute lengkap dengan nilai argumen, contoh: "editor_denah/1"
    fun editorDenah(proyekId: Long) = "$EDITOR_DENAH/$proyekId"
    fun pilihMaterial(proyekId: Long) = "$PILIH_MATERIAL/$proyekId"
    fun rincianEstimasi(proyekId: Long) = "$RINCIAN_ESTIMASI/$proyekId"
}