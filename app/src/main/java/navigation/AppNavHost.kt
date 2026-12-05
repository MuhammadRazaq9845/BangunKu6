package com.example.bangunku.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.bangunku.ui.admin.AdminScreen
import com.example.bangunku.ui.auth.LoginScreen
import com.example.bangunku.ui.editor.EditorDenahScreen
import com.example.bangunku.ui.estimasi.RincianEstimasiScreen
import com.example.bangunku.ui.home.BerandaScreen
import com.example.bangunku.ui.material.PilihMaterialScreen
import com.example.bangunku.ui.template.PilihTemplateScreen

// Sementara: modul 2 akan mengganti ini dengan id proyek asli dari Room.
private const val PROYEK_ID_SEMENTARA = 1L

// Tiga rute (editor, material, estimasi) sama-sama menerima argumen proyekId bertipe Long.
private val proyekIdArgument = listOf(
    navArgument(Routes.ARG_PROYEK_ID) { type = NavType.LongType },
)

private fun NavBackStackEntry.proyekId(): Long =
    arguments?.getLong(Routes.ARG_PROYEK_ID) ?: 0L

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    NavHost(
        navController = navController,
        startDestination = Routes.LOGIN,
        modifier = modifier,
    ) {
        composable(Routes.LOGIN) {
            LoginScreen(
                onLoginClick = {
                    // login dihapus dari back stack, jadi tombol back di beranda keluar dari aplikasi
                    navController.navigate(Routes.BERANDA) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
            )
        }

        composable(Routes.BERANDA) {
            BerandaScreen(
                onBuatProyekClick = { navController.navigate(Routes.PILIH_TEMPLATE) },
                onAdminClick = { navController.navigate(Routes.ADMIN) },
            )
        }

        composable(Routes.PILIH_TEMPLATE) {
            PilihTemplateScreen(
                onDenahKosongClick = {
                    navController.navigate(Routes.editorDenah(PROYEK_ID_SEMENTARA))
                },
                onTemplateClick = {
                    navController.navigate(Routes.editorDenah(PROYEK_ID_SEMENTARA))
                },
            )
        }

        composable(Routes.EDITOR_DENAH_POLA, arguments = proyekIdArgument) { entry ->
            val proyekId = entry.proyekId()
            EditorDenahScreen(
                proyekId = proyekId,
                onLanjutClick = { navController.navigate(Routes.pilihMaterial(proyekId)) },
            )
        }

        composable(Routes.PILIH_MATERIAL_POLA, arguments = proyekIdArgument) { entry ->
            val proyekId = entry.proyekId()
            PilihMaterialScreen(
                proyekId = proyekId,
                onLanjutClick = { navController.navigate(Routes.rincianEstimasi(proyekId)) },
            )
        }

        composable(Routes.RINCIAN_ESTIMASI_POLA, arguments = proyekIdArgument) { entry ->
            RincianEstimasiScreen(
                proyekId = entry.proyekId(),
                // "Simpan proyek" nanti jadi dialog; sementara kembali ke beranda.
                onSimpanClick = { navController.popBackStack(Routes.BERANDA, inclusive = false) },
            )
        }

        composable(Routes.ADMIN) {
            AdminScreen(onKembaliClick = { navController.popBackStack() })
        }
    }
}