package com.example.bangunku.ui.estimasi

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bangunku.BangunKuApp
import com.example.bangunku.data.JenisKomponen
import com.example.bangunku.data.SatuanHarga
import com.example.bangunku.data.ValidasiForm
import com.example.bangunku.domain.HasilEstimasi
import com.example.bangunku.domain.RincianKomponen
import com.example.bangunku.ui.components.BangunKuTopBar
import com.example.bangunku.ui.components.PrimaryButton
import com.example.bangunku.ui.theme.BangunKuTheme
import com.example.bangunku.util.formatMeter
import com.example.bangunku.util.formatRupiah
import com.example.bangunku.util.label
import kotlin.math.roundToLong

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RincianEstimasiScreen(
    proyekId: Long,
    namaProyekSaatIni: String = "Proyek Saya",
    onSimpanClick: (String) -> Unit,
    onUbahDenahClick: () -> Unit = {},
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit = {},
) {
    val context = LocalContext.current
    val app = try {
        context.applicationContext as? BangunKuApp
    } catch (_: Exception) {
        null
    }

    val viewModel: RincianEstimasiViewModel? = if (app != null) {
        viewModel(
            key = "rincian_estimasi_$proyekId",
            factory = RincianEstimasiViewModel.pabrik(
                proyekRepository = app.proyekRepository,
                denahRepository = app.denahRepository,
                materialRepository = app.materialRepository,
                proyekId = proyekId,
            ),
        )
    } else {
        null
    }

    val uiState: RincianEstimasiUiState = if (viewModel != null) {
        viewModel.uiState.collectAsState().value
    } else {
        previewUiState()
    }

    var dialogSimpanTampil by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            BangunKuTopBar(
                title = "Rincian Estimasi",
                onBackClick = onBackClick,
            )
        },
        bottomBar = {
            Surface(
                tonalElevation = 8.dp,
                shadowElevation = 8.dp,
                color = MaterialTheme.colorScheme.surface,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedButton(
                        onClick = onUbahDenahClick,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp),
                    ) {
                        Text(
                            text = "Ubah Denah",
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    }
                    PrimaryButton(
                        text = "Simpan Proyek",
                        onClick = { dialogSimpanTampil = true },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        },
        modifier = modifier,
    ) { innerPadding ->
        when {
            uiState.sedangMemuat -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            }

            uiState.hasil == null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Estimasi belum dapat dihitung.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            else -> {
                val hasil = uiState.hasil
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (uiState.denahKosong) {
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "Denah belum memiliki ruangan. Total estimasi saat ini Rp 0.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(12.dp),
                            )
                        }
                    }

                    TabelRincianEstimasi(hasil = hasil)

                    uiState.ringkasanAnggaran?.let { ringkasan ->
                        KartuPerbandinganAnggaran(ringkasan = ringkasan)
                    }

                    Text(
                        text = "Perkiraan awal, bukan pengganti RAB kontraktor.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }

    if (dialogSimpanTampil) {
        DialogSimpanProyek(
            namaAwal = uiState.namaProyek.ifBlank { namaProyekSaatIni },
            onDismiss = { dialogSimpanTampil = false },
            onSimpan = { namaBaru ->
                dialogSimpanTampil = false
                viewModel?.sinkronTotalEstimasi()
                onSimpanClick(namaBaru)
            },
        )
    }
}

@Composable
private fun TabelRincianEstimasi(hasil: HasilEstimasi) {
    Card(
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Komponen",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1.5f),
                )
                Text(
                    text = "Ukuran",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.End,
                    modifier = Modifier.weight(0.9f),
                )
                Text(
                    text = "Harga",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.End,
                    modifier = Modifier.weight(1.0f),
                )
                Text(
                    text = "Biaya",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.End,
                    modifier = Modifier.weight(1.1f),
                )
            }

            // Rincian per komponen
            hasil.rincian.forEachIndexed { index, item ->
                if (index > 0) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Column(modifier = Modifier.weight(1.5f)) {
                        Text(
                            text = item.komponen.label(),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = item.namaMaterial,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text(
                        text = "${formatMeter(item.kuantitas)} ${item.satuan.label()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(0.9f),
                    )
                    Text(
                        text = formatRupiah(item.hargaSatuan),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(1.0f),
                    )
                    Text(
                        text = formatRupiah(item.subtotal),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(1.1f),
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Subtotal
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Subtotal",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = formatRupiah(hasil.subtotal),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Faktor cadangan
            val persenCadangan = (hasil.faktorCadangan * 100.0).roundToLong()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Faktor cadangan $persenCadangan%",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = formatRupiah(biayaCadangan(hasil)),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            // Total estimasi
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Total estimasi",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Text(
                    text = formatRupiah(hasil.totalBiaya),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@Composable
private fun KartuPerbandinganAnggaran(ringkasan: RingkasanAnggaran) {
    val containerColor = if (ringkasan.melebihi) {
        MaterialTheme.colorScheme.errorContainer
    } else {
        MaterialTheme.colorScheme.secondaryContainer
    }
    val contentColor = if (ringkasan.melebihi) {
        MaterialTheme.colorScheme.onErrorContainer
    } else {
        MaterialTheme.colorScheme.onSecondaryContainer
    }

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Anggaran",
                    style = MaterialTheme.typography.bodyMedium,
                    color = contentColor,
                )
                Text(
                    text = formatRupiah(ringkasan.anggaran),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = contentColor,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                when {
                    ringkasan.melebihi -> {
                        Text(
                            text = "Melebihi anggaran",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                        )
                        Text(
                            text = "+ ${formatRupiah(-ringkasan.selisih)}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }

                    ringkasan.selisih == 0L -> {
                        Text(
                            text = "Sesuai anggaran",
                            style = MaterialTheme.typography.bodyMedium,
                            color = contentColor,
                        )
                        Text(
                            text = formatRupiah(0L),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = contentColor,
                        )
                    }

                    else -> {
                        Text(
                            text = "Sisa anggaran",
                            style = MaterialTheme.typography.bodyMedium,
                            color = contentColor,
                        )
                        Text(
                            text = formatRupiah(ringkasan.selisih),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = contentColor,
                        )
                    }
                }
            }
        }
    }
}

private fun previewUiState(): RincianEstimasiUiState {
    val rincian = listOf(
        RincianKomponen(
            komponen = JenisKomponen.DINDING,
            namaMaterial = "Bata merah 1/2 batu",
            kuantitas = 110.5,
            satuan = SatuanHarga.M2,
            hargaSatuan = 63_000L,
            subtotal = 6_961_500L,
        ),
        RincianKomponen(
            komponen = JenisKomponen.PINTU,
            namaMaterial = "Pintu kayu standar",
            kuantitas = 4.0,
            satuan = SatuanHarga.UNIT,
            hargaSatuan = 750_000L,
            subtotal = 3_000_000L,
        ),
        RincianKomponen(
            komponen = JenisKomponen.JENDELA,
            namaMaterial = "Jendela aluminium 60x120",
            kuantitas = 5.0,
            satuan = SatuanHarga.UNIT,
            hargaSatuan = 420_000L,
            subtotal = 2_100_000L,
        ),
        RincianKomponen(
            komponen = JenisKomponen.LANTAI,
            namaMaterial = "Keramik 40x40 standar",
            kuantitas = 36.0,
            satuan = SatuanHarga.M2,
            hargaSatuan = 55_000L,
            subtotal = 1_980_000L,
        ),
        RincianKomponen(
            komponen = JenisKomponen.ATAP,
            namaMaterial = "Genteng metal pasir",
            kuantitas = 41.57,
            satuan = SatuanHarga.M2,
            hargaSatuan = 43_787L,
            subtotal = 1_820_248L,
        ),
    )
    val hasil = HasilEstimasi(
        rincian = rincian,
        subtotal = 15_861_748L,
        faktorCadangan = 0.05,
        totalBiaya = 16_654_835L,
    )
    return RincianEstimasiUiState(
        sedangMemuat = false,
        namaProyek = "Rumah Tipe 36",
        hasil = hasil,
        ringkasanAnggaran = hitungRingkasanAnggaran(
            anggaran = 20_000_000L,
            totalBiaya = hasil.totalBiaya,
        ),
        denahKosong = false,
    )
}

@Composable
private fun DialogSimpanProyek(
    namaAwal: String,
    onDismiss: () -> Unit,
    onSimpan: (String) -> Unit,
) {
    var namaInput by remember { mutableStateOf(namaAwal) }
    var namaError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Simpan Proyek") },
        text = {
            Column {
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
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val err = ValidasiForm.validasiNamaProyek(namaInput)
                    namaError = err
                    if (err == null) {
                        onSimpan(namaInput.trim())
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

@Preview(showBackground = true)
@Composable
fun RincianEstimasiScreenPreview() {
    BangunKuTheme {
        RincianEstimasiScreen(
            proyekId = 1L,
            onSimpanClick = {},
        )
    }
}
