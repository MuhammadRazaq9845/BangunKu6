package com.example.bangunku.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.bangunku.BangunKuApp
import com.example.bangunku.data.Peran
import com.example.bangunku.ui.admin.AdminScreen
import com.example.bangunku.ui.auth.AuthViewModel
import com.example.bangunku.ui.auth.LoginScreen
import com.example.bangunku.ui.auth.RegistrasiScreen
import com.example.bangunku.ui.auth.StatusSesi
import com.example.bangunku.ui.auth.label
import com.example.bangunku.ui.editor.EditorDenahScreen
import com.example.bangunku.ui.estimasi.RincianEstimasiScreen
import com.example.bangunku.ui.home.BerandaScreen
import com.example.bangunku.ui.home.BerandaViewModel
import com.example.bangunku.ui.material.PilihMaterialScreen
import com.example.bangunku.ui.template.PilihTemplateScreen
import kotlinx.coroutines.launch

private val proyekIdArgument = listOf(
    navArgument(Routes.ARG_PROYEK_ID) { type = NavType.LongType },
)

private fun NavBackStackEntry.proyekId(): Long =
    arguments?.getLong(Routes.ARG_PROYEK_ID) ?: 0L

private fun tujuanUntuk(status: StatusSesi): String = when (status) {
    is StatusSesi.Masuk ->
        if (status.pengguna.peran == Peran.ADMIN) Routes.ADMIN else Routes.BERANDA
    else -> Routes.LOGIN
}

@Composable
fun AppNavHost(
    authViewModel: AuthViewModel,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    val status by authViewModel.statusSesi.collectAsState()
    if (status is StatusSesi.Memeriksa) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    } else {
        AppNavGraph(authViewModel, modifier, navController)
    }
}

@Composable
private fun AppNavGraph(
    authViewModel: AuthViewModel,
    modifier: Modifier,
    navController: NavHostController,
) {
    val status by authViewModel.statusSesi.collectAsState()
    val startDestination = remember { tujuanUntuk(status) }
    val context = LocalContext.current
    val app = context.applicationContext as BangunKuApp
    val scope = rememberCoroutineScope()
    val berandaSnackbarHostState = remember { SnackbarHostState() }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier,
    ) {
        composable(Routes.LOGIN) {
            val state by authViewModel.loginState.collectAsState()
            LoginScreen(
                state = state,
                onEmailChange = authViewModel::onLoginEmailChange,
                onKataSandiChange = authViewModel::onLoginKataSandiChange,
                onToggleTampilkan = authViewModel::onToggleTampilkanKataSandi,
                onLoginClick = authViewModel::onLoginClick,
                onDaftarClick = { navController.navigate(Routes.REGISTRASI) },
            )
        }

        composable(Routes.REGISTRASI) {
            val state by authViewModel.registrasiState.collectAsState()
            RegistrasiScreen(
                state = state,
                onNamaChange = authViewModel::onNamaChange,
                onEmailChange = authViewModel::onRegistrasiEmailChange,
                onKataSandiChange = authViewModel::onRegistrasiKataSandiChange,
                onUlangiChange = authViewModel::onUlangiKataSandiChange,
                onDaftarClick = authViewModel::onDaftarClick,
                onMasukClick = { navController.popBackStack() },
            )
        }

        composable(Routes.BERANDA) {
            val s = status
            if (s is StatusSesi.Masuk) {
                val berandaViewModel: BerandaViewModel = viewModel(
                    factory = BerandaViewModel.pabrik(app.proyekRepository, s.pengguna.uid),
                )
                val daftarProyek by berandaViewModel.daftarProyek.collectAsState()

                BerandaScreen(
                    nama = s.pengguna.nama,
                    peran = s.pengguna.peran.label(),
                    daftarProyek = daftarProyek,
                    onBuatProyekClick = { nama, anggaran ->
                        scope.launch {
                            val newId = berandaViewModel.buatProyek(nama, anggaran)
                            navController.navigate(Routes.pilihTemplate(newId))
                        }
                    },
                    onProyekClick = { proyekId ->
                        scope.launch {
                            app.proyekRepository.sentuhProyek(proyekId)
                            navController.navigate(Routes.editorDenah(proyekId))
                        }
                    },
                    onDuplikasiProyek = { idProyek ->
                        berandaViewModel.duplikasiProyek(idProyek) {
                            scope.launch {
                                berandaSnackbarHostState.showSnackbar("Proyek diduplikasi")
                            }
                        }
                    },
                    onHapusProyek = berandaViewModel::hapusProyek,
                    onLogoutClick = authViewModel::keluar,
                    snackbarHostState = berandaSnackbarHostState,
                )
            }
        }

        composable(Routes.PILIH_TEMPLATE_POLA, arguments = proyekIdArgument) { entry ->
            val proyekId = entry.proyekId()
            PilihTemplateScreen(
                proyekId = proyekId,
                onSelesaiPilih = {
                    navController.navigate(Routes.editorDenah(proyekId)) {
                        popUpTo(Routes.PILIH_TEMPLATE_POLA) { inclusive = true }
                    }
                },
                onBackClick = { navController.popBackStack() },
            )
        }

        composable(Routes.EDITOR_DENAH_POLA, arguments = proyekIdArgument) { entry ->
            val proyekId = entry.proyekId()
            EditorDenahScreen(
                proyekId = proyekId,
                onLanjutClick = { navController.navigate(Routes.pilihMaterial(proyekId)) },
                onBackClick = { navController.popBackStack() },
            )
        }

        composable(Routes.PILIH_MATERIAL_POLA, arguments = proyekIdArgument) { entry ->
            val proyekId = entry.proyekId()
            PilihMaterialScreen(
                proyekId = proyekId,
                onLanjutClick = { navController.navigate(Routes.rincianEstimasi(proyekId)) },
                onBackClick = { navController.popBackStack() },
            )
        }

        composable(Routes.RINCIAN_ESTIMASI_POLA, arguments = proyekIdArgument) { entry ->
            val proyekId = entry.proyekId()
            val proyekState by app.proyekRepository.proyek(proyekId).collectAsState(initial = null)
            val namaSaatIni = proyekState?.namaProyek ?: "Proyek Saya"

            RincianEstimasiScreen(
                proyekId = proyekId,
                namaProyekSaatIni = namaSaatIni,
                onSimpanClick = { namaBaru ->
                    scope.launch {
                        app.proyekRepository.simpanProyek(proyekId, namaBaru)
                        navController.popBackStack(Routes.BERANDA, inclusive = false)
                        berandaSnackbarHostState.showSnackbar("Proyek tersimpan")
                    }
                },
                onUbahDenahClick = {
                    navController.popBackStack(Routes.EDITOR_DENAH_POLA, inclusive = false)
                },
                onBackClick = { navController.popBackStack() },
            )
        }

        composable(Routes.ADMIN) {
            val s = status
            if (s is StatusSesi.Masuk && s.pengguna.peran == Peran.ADMIN) {
                AdminScreen(
                    nama = s.pengguna.nama,
                    peran = s.pengguna.peran.label(),
                    onLogoutClick = authViewModel::keluar,
                    onEditDenahTemplate = { templateId ->
                        navController.navigate(Routes.editorTemplate(templateId))
                    },
                )
            }
        }

        composable(
            Routes.EDITOR_TEMPLATE_POLA,
            arguments = listOf(navArgument(Routes.ARG_TEMPLATE_ID) { type = NavType.LongType }),
        ) { entry ->
            val templateId = entry.arguments?.getLong(Routes.ARG_TEMPLATE_ID) ?: 0L
            EditorDenahScreen(
                proyekId = 0L,
                templateId = templateId,
                judul = "Edit Denah Template",
                teksTombolLanjut = "Selesai & Simpan",
                onLanjutClick = { navController.popBackStack() },
                onBackClick = { navController.popBackStack() },
            )
        }
    }

    LaunchedEffect(status) {
        val s = status
        val rute = navController.currentDestination?.route ?: return@LaunchedEffect
        val diHalamanAuth = rute == Routes.LOGIN || rute == Routes.REGISTRASI
        val tujuan = tujuanUntuk(s)

        fun pindahDanKosongkanRiwayat(ke: String) {
            navController.navigate(ke) {
                popUpTo(navController.graph.id) { inclusive = true }
                launchSingleTop = true
            }
        }

        when {
            s is StatusSesi.Masuk && diHalamanAuth -> pindahDanKosongkanRiwayat(tujuan)
            s is StatusSesi.Masuk && rute == Routes.ADMIN && tujuan != Routes.ADMIN ->
                pindahDanKosongkanRiwayat(Routes.BERANDA)
            s !is StatusSesi.Masuk && !diHalamanAuth -> pindahDanKosongkanRiwayat(Routes.LOGIN)
        }
    }
}
