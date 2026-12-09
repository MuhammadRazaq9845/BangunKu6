package com.example.bangunku.ui.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.bangunku.data.ProyekItem
import com.example.bangunku.data.RuanganEntity
import com.example.bangunku.data.ValidasiForm
import com.example.bangunku.ui.components.BangunKuTopBar
import com.example.bangunku.ui.components.EmptyState
import com.example.bangunku.ui.theme.BangunKuTheme
import com.example.bangunku.util.formatRupiah
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BerandaScreen(
    nama: String,
    peran: String,
    daftarProyek: List<ProyekItem>,
    onBuatProyekClick: (nama: String, anggaran: Long?) -> Unit,
    onProyekClick: (Long) -> Unit,
    onDuplikasiProyek: (Long) -> Unit,
    onHapusProyek: (Long) -> Unit,
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    var dialogProyekBaruTampil by remember { mutableStateOf(false) }
    var proyekUntukDihapus by remember { mutableStateOf<ProyekItem?>(null) }

    Scaffold(
        topBar = {
            BangunKuTopBar(
                title = "BangunKu",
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
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { dialogProyekBaruTampil = true },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Proyek Baru") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        modifier = modifier,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
        ) {
            Text(
                text = "Halo, $nama",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = peran,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
            )

            Spacer(Modifier.height(16.dp))

            if (daftarProyek.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    EmptyState(
                        title = "Belum ada proyek",
                        description = "Mulai buat rencana estimasi biaya rumah pertama Anda dengan menekan tombol Proyek Baru di bawah.",
                        icon = Icons.Default.Home,
                    )
                }
            } else {
                Text(
                    text = "Daftar Proyek Tersimpan",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(vertical = 8.dp),
                )
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(daftarProyek, key = { it.idProyek }) { proyek ->
                        KartuProyek(
                            proyek = proyek,
                            onClick = { onProyekClick(proyek.idProyek) },
                            onDuplikasi = { onDuplikasiProyek(proyek.idProyek) },
                            onHapus = { proyekUntukDihapus = proyek },
                        )
                    }
                }
            }
        }
    }

    // Dialog Proyek Baru
    if (dialogProyekBaruTampil) {
        DialogProyekBaru(
            onDismiss = { dialogProyekBaruTampil = false },
            onBuat = { namaProyek, anggaran ->
                dialogProyekBaruTampil = false
                onBuatProyekClick(namaProyek, anggaran)
            },
        )
    }

    // Dialog Konfirmasi Hapus
    if (proyekUntukDihapus != null) {
        val target = proyekUntukDihapus!!
        AlertDialog(
            onDismissRequest = { proyekUntukDihapus = null },
            title = { Text("Hapus Proyek") },
            text = { Text("Hapus proyek \"${target.namaProyek}\"? Tindakan ini tidak bisa dibatalkan.") },
            confirmButton = {
                Button(
                    onClick = {
                        val id = target.idProyek
                        proyekUntukDihapus = null
                        onHapusProyek(id)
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
                TextButton(onClick = { proyekUntukDihapus = null }) {
                    Text("Batal")
                }
            },
        )
    }
}

@Composable
private fun KartuProyek(
    proyek: ProyekItem,
    onClick: () -> Unit,
    onDuplikasi: () -> Unit,
    onHapus: () -> Unit,
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Miniatur denah Canvas atau Placeholder icon
            if (proyek.ruangan.isNotEmpty()) {
                val primaryColor = MaterialTheme.colorScheme.primary
                val outlineColor = MaterialTheme.colorScheme.outline
                Canvas(modifier = Modifier.size(56.dp)) {
                    val maxW = proyek.ruangan.maxOfOrNull { it.x + it.panjang } ?: 1.0
                    val maxH = proyek.ruangan.maxOfOrNull { it.y + it.lebar } ?: 1.0
                    val scale = size.minDimension / maxOf(maxW, maxH)

                    proyek.ruangan.forEach { r ->
                        drawRect(
                            color = primaryColor.copy(alpha = 0.2f),
                            topLeft = Offset((r.x * scale).toFloat(), (r.y * scale).toFloat()),
                            size = Size((r.panjang * scale).toFloat(), (r.lebar * scale).toFloat()),
                        )
                        drawRect(
                            color = outlineColor,
                            topLeft = Offset((r.x * scale).toFloat(), (r.y * scale).toFloat()),
                            size = Size((r.panjang * scale).toFloat(), (r.lebar * scale).toFloat()),
                            style = Stroke(width = 2f),
                        )
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .background(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(8.dp),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Default.Home,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = proyek.namaProyek,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(4.dp))
                val tanggalStr = formatTanggal(proyek.tanggalUbah)
                Text(
                    text = "Diubah $tanggalStr",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = if (proyek.totalBiaya != null && proyek.totalBiaya > 0) {
                        formatRupiah(proyek.totalBiaya)
                    } else {
                        "Belum dihitung"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            Box {
                IconButton(onClick = { menuExpanded = true }) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "Menu proyek",
                    )
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                ) {
                    DropdownMenuItem(
                        text = { Text("Buka") },
                        onClick = {
                            menuExpanded = false
                            onClick()
                        },
                    )
                    DropdownMenuItem(
                        text = { Text("Duplikat") },
                        onClick = {
                            menuExpanded = false
                            onDuplikasi()
                        },
                    )
                    DropdownMenuItem(
                        text = { Text("Hapus", color = MaterialTheme.colorScheme.error) },
                        onClick = {
                            menuExpanded = false
                            onHapus()
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun DialogProyekBaru(
    onDismiss: () -> Unit,
    onBuat: (nama: String, anggaran: Long?) -> Unit,
) {
    var namaInput by remember { mutableStateOf("") }
    var anggaranInput by remember { mutableStateOf("") }

    var namaError by remember { mutableStateOf<String?>(null) }
    var anggaranError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Proyek Baru") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = namaInput,
                    onValueChange = {
                        namaInput = it
                        namaError = ValidasiForm.validasiNamaProyek(it)
                    },
                    label = { Text("Nama proyek") },
                    isError = namaError != null,
                    supportingText = namaError?.let { { Text(it) } },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = anggaranInput,
                    onValueChange = {
                        if (it.all { c -> c.isDigit() }) {
                            anggaranInput = it
                            anggaranError = ValidasiForm.validasiAnggaran(it)
                        }
                    },
                    label = { Text("Anggaran (opsional)") },
                    isError = anggaranError != null,
                    supportingText = anggaranError?.let { { Text(it) } },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val errNama = ValidasiForm.validasiNamaProyek(namaInput)
                    val errAnggaran = ValidasiForm.validasiAnggaran(anggaranInput)
                    namaError = errNama
                    anggaranError = errAnggaran

                    if (errNama == null && errAnggaran == null) {
                        val anggaranVal = anggaranInput.trim().toLongOrNull()
                        onBuat(namaInput.trim(), anggaranVal)
                    }
                },
            ) {
                Text("Buat")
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
fun formatTanggal(millis: Long): String {
    val formatter = SimpleDateFormat("d MMM yyyy", Locale.forLanguageTag("id-ID"))
    return formatter.format(Date(millis))
}

@Preview(showBackground = true)
@Composable
fun BerandaScreenPreview() {
    BangunKuTheme {
        BerandaScreen(
            nama = "Budi Santoso",
            peran = "Pelanggan",
            daftarProyek = listOf(
                ProyekItem(
                    idProyek = 1L,
                    namaProyek = "Rumah Tipe 36",
                    tanggalUbah = System.currentTimeMillis(),
                    anggaran = 200_000_000L,
                    totalBiaya = 17_434_415L,
                ),
            ),
            onBuatProyekClick = { _, _ -> },
            onProyekClick = {},
            onDuplikasiProyek = {},
            onHapusProyek = {},
            onLogoutClick = {},
        )
    }
}
