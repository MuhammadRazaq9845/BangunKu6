package com.example.bangunku.ui.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bangunku.BangunKuApp
import com.example.bangunku.data.HasilAksiAdmin
import com.example.bangunku.data.JenisKomponen
import com.example.bangunku.data.MaterialEntity
import com.example.bangunku.data.SatuanHarga
import com.example.bangunku.data.TemplateDenganDenah
import com.example.bangunku.data.TemplateEntity
import com.example.bangunku.ui.components.BangunKuTopBar
import com.example.bangunku.ui.theme.BangunKuTheme
import com.example.bangunku.util.formatMeter
import com.example.bangunku.util.hargaBerformat
import com.example.bangunku.util.label
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(
    nama: String,
    peran: String,
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier,
    onEditDenahTemplate: (Long) -> Unit = {},
) {
    val context = LocalContext.current
    val app = context.applicationContext as? BangunKuApp
    val viewModel: AdminViewModel? = if (app != null) {
        viewModel(
            factory = AdminViewModel.pabrik(
                app.materialRepository,
                app.templateRepository,
            ),
        )
    } else {
        null
    }

    val daftarTemplate: List<TemplateDenganDenah> = if (viewModel != null) {
        val state by viewModel.daftarTemplate.collectAsState()
        state
    } else {
        contohTemplatePreview()
    }

    val daftarMaterialMentah: List<MaterialEntity> = if (viewModel != null) {
        val state by viewModel.daftarMaterial.collectAsState()
        state
    } else {
        contohMaterialPreview()
    }

    val daftarMaterial = remember(daftarMaterialMentah) {
        daftarMaterialMentah.sortedWith(
            compareBy<MaterialEntity> { it.komponen.ordinal }
                .thenBy { it.nama.lowercase() },
        )
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Template", "Material")
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var dialogTambahTampil by remember { mutableStateOf(false) }
    var materialUntukUbahHarga by remember { mutableStateOf<MaterialEntity?>(null) }
    var materialUntukDihapus by remember { mutableStateOf<MaterialEntity?>(null) }

    var dialogTambahTemplateTampil by remember { mutableStateOf(false) }
    var templateUntukUbahNama by remember { mutableStateOf<TemplateEntity?>(null) }
    var templateUntukDihapus by remember { mutableStateOf<TemplateEntity?>(null) }

    fun tampilkanSnackbar(pesan: String) {
        scope.launch {
            snackbarHostState.showSnackbar(pesan)
        }
    }

    Scaffold(
        topBar = {
            BangunKuTopBar(
                title = "Admin - $nama ($peran)",
                actions = {
                    IconButton(onClick = onLogoutClick) {
                        Icon(
                            imageVector = Icons.Default.ExitToApp,
                            contentDescription = "Keluar",
                        )
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            if (selectedTab == 0) {
                ExtendedFloatingActionButton(
                    onClick = { dialogTambahTemplateTampil = true },
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    text = { Text("Tambah Template") },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                )
            } else {
                ExtendedFloatingActionButton(
                    onClick = { dialogTambahTampil = true },
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    text = { Text("Tambah Material") },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                )
            }
        },
        modifier = modifier,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary,
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title) },
                    )
                }
            }

            if (selectedTab == 0) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item {
                        Text(
                            text = "Kelola Template Denah",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(Modifier.height(8.dp))
                    }
                    items(daftarTemplate, key = { it.template.id }) { item ->
                        Card(
                            onClick = { onEditDenahTemplate(item.template.id) },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.template.nama,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = "Luas: ${formatMeter(item.template.luasM2)} m² • " +
                                                "${item.ruangan.size} Ruangan • " +
                                                "${item.pintu.size} Pintu • " +
                                                "${item.jendela.size} Jendela",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    IconButton(
                                        onClick = { templateUntukDihapus = item.template },
                                    ) {
                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = "Hapus",
                                            tint = MaterialTheme.colorScheme.error,
                                        )
                                    }
                                }
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    OutlinedButton(
                                        onClick = { onEditDenahTemplate(item.template.id) },
                                    ) {
                                        Text("Edit Denah")
                                    }
                                    TextButton(
                                        onClick = { templateUntukUbahNama = item.template },
                                    ) {
                                        Text("Ubah Nama")
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item {
                        Text(
                            text = "Kelola Daftar Material",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(Modifier.height(8.dp))
                    }
                    items(daftarMaterial, key = { it.id }) { material ->
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = material.nama,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = "${material.komponen.label()} • ${material.hargaBerformat()}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Row {
                                    IconButton(onClick = { materialUntukUbahHarga = material }) {
                                        Icon(
                                            Icons.Default.Edit,
                                            contentDescription = "Ubah",
                                            tint = MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                    IconButton(onClick = { materialUntukDihapus = material }) {
                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = "Hapus",
                                            tint = MaterialTheme.colorScheme.error,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (dialogTambahTampil) {
        DialogTambahMaterial(
            onDismiss = { dialogTambahTampil = false },
            onSimpan = { namaMaterial, komponen, hargaSatuan, onGagal ->
                if (viewModel == null) {
                    dialogTambahTampil = false
                    tampilkanSnackbar("Material ditambahkan")
                } else {
                    viewModel.tambahMaterial(namaMaterial, komponen, hargaSatuan) { hasil ->
                        when (hasil) {
                            is HasilAksiAdmin.Berhasil -> {
                                dialogTambahTampil = false
                                tampilkanSnackbar("Material ditambahkan")
                            }
                            is HasilAksiAdmin.Gagal -> {
                                onGagal(hasil.pesan)
                            }
                        }
                    }
                }
            },
        )
    }

    materialUntukUbahHarga?.let { material ->
        DialogEditMaterial(
            material = material,
            onDismiss = { materialUntukUbahHarga = null },
            onSimpan = { namaBaru, hargaBaru, onGagal ->
                if (viewModel == null) {
                    materialUntukUbahHarga = null
                    tampilkanSnackbar("Material diperbarui")
                } else {
                    viewModel.perbaruiMaterial(material.id, namaBaru, hargaBaru) { hasil ->
                        when (hasil) {
                            is HasilAksiAdmin.Berhasil -> {
                                materialUntukUbahHarga = null
                                tampilkanSnackbar("Material diperbarui")
                            }
                            is HasilAksiAdmin.Gagal -> {
                                onGagal(hasil.pesan)
                            }
                        }
                    }
                }
            },
        )
    }

    materialUntukDihapus?.let { material ->
        AlertDialog(
            onDismissRequest = { materialUntukDihapus = null },
            title = { Text("Hapus Material") },
            text = { Text("Hapus \"${material.nama}\"?") },
            confirmButton = {
                Button(
                    onClick = {
                        materialUntukDihapus = null
                        if (viewModel == null) {
                            tampilkanSnackbar("Material dihapus")
                        } else {
                            viewModel.hapusMaterial(material.id) { hasil ->
                                when (hasil) {
                                    is HasilAksiAdmin.Berhasil -> tampilkanSnackbar("Material dihapus")
                                    is HasilAksiAdmin.Gagal -> tampilkanSnackbar(hasil.pesan)
                                }
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { materialUntukDihapus = null }) {
                    Text("Batal")
                }
            },
        )
    }

    if (dialogTambahTemplateTampil) {
        DialogTambahTemplate(
            daftarTemplate = daftarTemplate,
            onDismiss = { dialogTambahTemplateTampil = false },
            onSimpanSederhana = { namaTemplate, panjang, lebar, onGagal ->
                if (viewModel == null) {
                    dialogTambahTemplateTampil = false
                    tampilkanSnackbar("Template ditambahkan")
                } else {
                    viewModel.tambahTemplateSederhana(namaTemplate, panjang, lebar) { hasil ->
                        when (hasil) {
                            is HasilAksiAdmin.Berhasil -> {
                                dialogTambahTemplateTampil = false
                                tampilkanSnackbar("Template ditambahkan")
                            }
                            is HasilAksiAdmin.Gagal -> onGagal(hasil.pesan)
                        }
                    }
                }
            },
            onSimpanSalinan = { namaTemplate, idAsal, onGagal ->
                if (viewModel == null) {
                    dialogTambahTemplateTampil = false
                    tampilkanSnackbar("Template ditambahkan")
                } else {
                    viewModel.tambahTemplateDariSalinan(namaTemplate, idAsal) { hasil ->
                        when (hasil) {
                            is HasilAksiAdmin.Berhasil -> {
                                dialogTambahTemplateTampil = false
                                tampilkanSnackbar("Template ditambahkan")
                            }
                            is HasilAksiAdmin.Gagal -> onGagal(hasil.pesan)
                        }
                    }
                }
            },
        )
    }

    templateUntukUbahNama?.let { template ->
        DialogUbahNamaTemplate(
            template = template,
            onDismiss = { templateUntukUbahNama = null },
            onSimpan = { namaBaru, onGagal ->
                if (viewModel == null) {
                    templateUntukUbahNama = null
                    tampilkanSnackbar("Template diperbarui")
                } else {
                    viewModel.ubahNamaTemplate(template.id, namaBaru) { hasil ->
                        when (hasil) {
                            is HasilAksiAdmin.Berhasil -> {
                                templateUntukUbahNama = null
                                tampilkanSnackbar("Template diperbarui")
                            }
                            is HasilAksiAdmin.Gagal -> onGagal(hasil.pesan)
                        }
                    }
                }
            },
        )
    }

    templateUntukDihapus?.let { template ->
        AlertDialog(
            onDismissRequest = { templateUntukDihapus = null },
            title = { Text("Hapus Template") },
            text = { Text("Hapus template \"${template.nama}\"?") },
            confirmButton = {
                Button(
                    onClick = {
                        templateUntukDihapus = null
                        if (viewModel == null) {
                            tampilkanSnackbar("Template dihapus")
                        } else {
                            viewModel.hapusTemplate(template.id) { hasil ->
                                when (hasil) {
                                    is HasilAksiAdmin.Berhasil -> tampilkanSnackbar("Template dihapus")
                                    is HasilAksiAdmin.Gagal -> tampilkanSnackbar(hasil.pesan)
                                }
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { templateUntukDihapus = null }) {
                    Text("Batal")
                }
            },
        )
    }
}

@Composable
private fun DialogEditMaterial(
    material: MaterialEntity,
    onDismiss: () -> Unit,
    onSimpan: (namaBaru: String, hargaBaru: Long, onGagal: (String) -> Unit) -> Unit,
) {
    var inputNama by remember(material.id) { mutableStateOf(material.nama) }
    var inputHarga by remember(material.id) { mutableStateOf(material.hargaSatuan.toString()) }
    var errorNama by remember(material.id) { mutableStateOf<String?>(null) }
    var errorHarga by remember(material.id) { mutableStateOf<String?>(null) }
    var errorUmum by remember(material.id) { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Ubah Material") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = inputNama,
                    onValueChange = {
                        inputNama = it
                        errorNama = null
                        errorUmum = null
                    },
                    label = { Text("Nama material") },
                    singleLine = true,
                    isError = errorNama != null,
                    supportingText = errorNama?.let { error -> { Text(error) } },
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(
                    text = "${material.komponen.label()} • Satuan: ${material.satuan.label()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(
                    value = inputHarga,
                    onValueChange = {
                        inputHarga = it
                        errorHarga = null
                        errorUmum = null
                    },
                    label = { Text("Harga satuan (Rp)") },
                    singleLine = true,
                    isError = errorHarga != null,
                    supportingText = errorHarga?.let { error -> { Text(error) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                )
                errorUmum?.let { pesan ->
                    Text(
                        text = pesan,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val errNama = ValidasiAdmin.validasiNamaMaterial(inputNama)
                    val (harga, errHarga) = ValidasiAdmin.validasiHarga(inputHarga)
                    errorNama = errNama
                    errorHarga = errHarga
                    errorUmum = null
                    if (errNama == null && errHarga == null && harga != null) {
                        onSimpan(inputNama.trim(), harga) { pesanGagal ->
                            errorUmum = pesanGagal
                        }
                    }
                },
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DialogTambahMaterial(
    onDismiss: () -> Unit,
    onSimpan: (nama: String, komponen: JenisKomponen, hargaSatuan: Long, onGagal: (String) -> Unit) -> Unit,
) {
    var inputNama by remember { mutableStateOf("") }
    var komponenDipilih by remember { mutableStateOf(JenisKomponen.DINDING) }
    var inputHarga by remember { mutableStateOf("") }
    var errorNama by remember { mutableStateOf<String?>(null) }
    var errorHarga by remember { mutableStateOf<String?>(null) }
    var errorUmum by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tambah Material") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = inputNama,
                    onValueChange = {
                        inputNama = it
                        errorNama = null
                        errorUmum = null
                    },
                    label = { Text("Nama material") },
                    singleLine = true,
                    isError = errorNama != null,
                    supportingText = errorNama?.let { error -> { Text(error) } },
                    modifier = Modifier.fillMaxWidth(),
                )

                Text(
                    text = "Komponen",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    JenisKomponen.entries.forEach { komponen ->
                        FilterChip(
                            selected = komponenDipilih == komponen,
                            onClick = {
                                komponenDipilih = komponen
                                errorUmum = null
                            },
                            label = { Text(komponen.label()) },
                        )
                    }
                }

                Text(
                    text = "Satuan: ${ValidasiAdmin.satuanUntuk(komponenDipilih).label()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                OutlinedTextField(
                    value = inputHarga,
                    onValueChange = {
                        inputHarga = it
                        errorHarga = null
                        errorUmum = null
                    },
                    label = { Text("Harga satuan (Rp)") },
                    singleLine = true,
                    isError = errorHarga != null,
                    supportingText = errorHarga?.let { error -> { Text(error) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                )

                errorUmum?.let { pesan ->
                    Text(
                        text = pesan,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val errNama = ValidasiAdmin.validasiNamaMaterial(inputNama)
                    val (harga, errHarga) = ValidasiAdmin.validasiHarga(inputHarga)
                    errorNama = errNama
                    errorHarga = errHarga
                    errorUmum = null
                    if (errNama == null && errHarga == null && harga != null) {
                        onSimpan(inputNama.trim(), komponenDipilih, harga) { pesanGagal ->
                            errorUmum = pesanGagal
                        }
                    }
                },
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DialogTambahTemplate(
    daftarTemplate: List<TemplateDenganDenah>,
    onDismiss: () -> Unit,
    onSimpanSederhana: (nama: String, panjang: Double, lebar: Double, onGagal: (String) -> Unit) -> Unit,
    onSimpanSalinan: (nama: String, idTemplateAsal: Long, onGagal: (String) -> Unit) -> Unit,
) {
    var inputNama by remember { mutableStateOf("") }
    var salinDariTemplate by remember { mutableStateOf(false) }
    var inputPanjang by remember { mutableStateOf("6") }
    var inputLebar by remember { mutableStateOf("6") }
    var idAsalDipilih by remember(daftarTemplate) {
        mutableStateOf(daftarTemplate.firstOrNull()?.template?.id)
    }
    var errorNama by remember { mutableStateOf<String?>(null) }
    var errorPanjang by remember { mutableStateOf<String?>(null) }
    var errorLebar by remember { mutableStateOf<String?>(null) }
    var errorUmum by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tambah Template") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = inputNama,
                    onValueChange = {
                        inputNama = it
                        errorNama = null
                        errorUmum = null
                    },
                    label = { Text("Nama template") },
                    singleLine = true,
                    isError = errorNama != null,
                    supportingText = errorNama?.let { error -> { Text(error) } },
                    modifier = Modifier.fillMaxWidth(),
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    FilterChip(
                        selected = !salinDariTemplate,
                        onClick = {
                            salinDariTemplate = false
                            errorUmum = null
                        },
                        label = { Text("Ruangan baru") },
                    )
                    if (daftarTemplate.isNotEmpty()) {
                        FilterChip(
                            selected = salinDariTemplate,
                            onClick = {
                                salinDariTemplate = true
                                errorUmum = null
                            },
                            label = { Text("Salin template") },
                        )
                    }
                }

                if (!salinDariTemplate) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        OutlinedTextField(
                            value = inputPanjang,
                            onValueChange = {
                                inputPanjang = it
                                errorPanjang = null
                                errorUmum = null
                            },
                            label = { Text("Panjang (m)") },
                            singleLine = true,
                            isError = errorPanjang != null,
                            supportingText = errorPanjang?.let { error -> { Text(error) } },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = inputLebar,
                            onValueChange = {
                                inputLebar = it
                                errorLebar = null
                                errorUmum = null
                            },
                            label = { Text("Lebar (m)") },
                            singleLine = true,
                            isError = errorLebar != null,
                            supportingText = errorLebar?.let { error -> { Text(error) } },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f),
                        )
                    }
                } else {
                    Text(
                        text = "Template asal",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        daftarTemplate.forEach { item ->
                            FilterChip(
                                selected = idAsalDipilih == item.template.id,
                                onClick = {
                                    idAsalDipilih = item.template.id
                                    errorUmum = null
                                },
                                label = { Text(item.template.nama) },
                            )
                        }
                    }
                }

                errorUmum?.let { pesan ->
                    Text(
                        text = pesan,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val errNama = ValidasiAdmin.validasiNamaTemplate(inputNama)
                    errorNama = errNama
                    errorUmum = null
                    if (!salinDariTemplate) {
                        val (panjang, errPanjang) = ValidasiAdmin.validasiUkuranTemplate(inputPanjang, "Panjang")
                        val (lebar, errLebar) = ValidasiAdmin.validasiUkuranTemplate(inputLebar, "Lebar")
                        errorPanjang = errPanjang
                        errorLebar = errLebar
                        if (errNama == null && errPanjang == null && errLebar == null && panjang != null && lebar != null) {
                            onSimpanSederhana(inputNama.trim(), panjang, lebar) { pesanGagal ->
                                errorUmum = pesanGagal
                            }
                        }
                    } else {
                        val idAsal = idAsalDipilih
                        if (idAsal == null) {
                            errorUmum = "Pilih template asal terlebih dahulu"
                        } else if (errNama == null) {
                            onSimpanSalinan(inputNama.trim(), idAsal) { pesanGagal ->
                                errorUmum = pesanGagal
                            }
                        }
                    }
                },
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        },
    )
}

@Composable
private fun DialogUbahNamaTemplate(
    template: TemplateEntity,
    onDismiss: () -> Unit,
    onSimpan: (namaBaru: String, onGagal: (String) -> Unit) -> Unit,
) {
    var inputNama by remember(template.id) { mutableStateOf(template.nama) }
    var errorNama by remember(template.id) { mutableStateOf<String?>(null) }
    var errorUmum by remember(template.id) { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Ubah Nama Template") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = inputNama,
                    onValueChange = {
                        inputNama = it
                        errorNama = null
                        errorUmum = null
                    },
                    label = { Text("Nama template") },
                    singleLine = true,
                    isError = errorNama != null,
                    supportingText = errorNama?.let { error -> { Text(error) } },
                    modifier = Modifier.fillMaxWidth(),
                )
                errorUmum?.let { pesan ->
                    Text(
                        text = pesan,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val errNama = ValidasiAdmin.validasiNamaTemplate(inputNama)
                    errorNama = errNama
                    errorUmum = null
                    if (errNama == null) {
                        onSimpan(inputNama.trim()) { pesanGagal ->
                            errorUmum = pesanGagal
                        }
                    }
                },
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        },
    )
}

private fun contohTemplatePreview(): List<TemplateDenganDenah> = listOf(
    TemplateDenganDenah(
        template = TemplateEntity(id = 1, nama = "Tipe 36", luasM2 = 36.0, denahId = 1),
        ruangan = emptyList(),
        dinding = emptyList(),
        pintu = emptyList(),
        jendela = emptyList(),
    ),
    TemplateDenganDenah(
        template = TemplateEntity(id = 2, nama = "Tipe 45", luasM2 = 45.0, denahId = 2),
        ruangan = emptyList(),
        dinding = emptyList(),
        pintu = emptyList(),
        jendela = emptyList(),
    ),
)

private fun contohMaterialPreview(): List<MaterialEntity> = listOf(
    MaterialEntity(1, "Bata merah 1/2 batu", JenisKomponen.DINDING, SatuanHarga.M2, 63_000),
    MaterialEntity(2, "Pintu PVC kamar mandi 70x195", JenisKomponen.PINTU, SatuanHarga.UNIT, 450_000),
    MaterialEntity(3, "Keramik lantai 40x40", JenisKomponen.LANTAI, SatuanHarga.M2, 60_000),
)

@Preview(showBackground = true)
@Composable
fun AdminScreenPreview() {
    BangunKuTheme {
        AdminScreen(
            nama = "Administrator",
            peran = "Admin",
            onLogoutClick = {},
        )
    }
}
