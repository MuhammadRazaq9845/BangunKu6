package com.example.bangunku.ui.template

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bangunku.BangunKuApp
import com.example.bangunku.data.JenisRuangan
import com.example.bangunku.data.TemplateDenganDenah
import com.example.bangunku.ui.components.BangunKuTopBar
import com.example.bangunku.ui.components.PrimaryButton
import com.example.bangunku.ui.theme.BangunKuTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PilihTemplateScreen(
    proyekId: Long,
    onSelesaiPilih: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val app = context.applicationContext as BangunKuApp
    val viewModel: PilihTemplateViewModel = viewModel(
        factory = PilihTemplateViewModel.pabrik(
            app.templateRepository,
            app.proyekRepository,
            app.denahRepository,
            proyekId,
        ),
    )

    val daftarTemplate by viewModel.daftarTemplate.collectAsState()
    val denahProyek by viewModel.denahProyek.collectAsState()

    // -1 = belum pilih, 0 = Denah Kosong, > 0 = template.id
    var selectedId by rememberSaveable { mutableStateOf(-1L) }
    var dialogKonfirmasiTampil by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    fun prosesTerapkan() {
        scope.launch {
            val targetId = if (selectedId == 0L) null else selectedId
            val sukses = viewModel.terapkanPilihan(targetId)
            if (sukses) {
                onSelesaiPilih()
            } else {
                snackbarHostState.showSnackbar("Gagal memakai template")
            }
        }
    }

    fun onClickTombolTerapkan() {
        val denahAdaIsi = denahProyek != null && (denahProyek!!.ruangan.isNotEmpty() || denahProyek!!.dinding.isNotEmpty())
        if (denahAdaIsi) {
            dialogKonfirmasiTampil = true
        } else {
            prosesTerapkan()
        }
    }

    Scaffold(
        topBar = {
            BangunKuTopBar(
                title = "Pilih Template",
                onBackClick = onBackClick,
            )
        },
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(16.dp),
            ) {
                if (viewModel.sedangMemuat) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.dp,
                        )
                    }
                } else {
                    PrimaryButton(
                        text = if (selectedId == 0L) "Mulai dengan Denah Kosong" else "Pakai Template",
                        onClick = { onClickTombolTerapkan() },
                        enabled = selectedId != -1L,
                    )
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        modifier = modifier,
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Pilih desain awal denah rumah Anda",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(4.dp))
            }

            // Kartu 1: Denah Kosong
            item(key = "denah-kosong") {
                val isSelected = selectedId == 0L
                Card(
                    onClick = { selectedId = 0L },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                        else MaterialTheme.colorScheme.surface,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                            shape = RoundedCornerShape(12.dp),
                        ),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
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
                                imageVector = Icons.Default.Edit,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Denah Kosong",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "Mulai dari awal",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Terpilih",
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }

            // Kartu Template dari Database
            items(daftarTemplate, key = { it.template.id }) { templateDenganDenah ->
                val template = templateDenganDenah.template
                val ruanganList = templateDenganDenah.ruangan
                val isSelected = selectedId == template.id

                val jmlKamar = ruanganList.count { it.jenis == JenisRuangan.KAMAR_TIDUR }
                val jmlPintu = templateDenganDenah.pintu.size
                val jmlJendela = templateDenganDenah.jendela.size

                Card(
                    onClick = { selectedId = template.id },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                        else MaterialTheme.colorScheme.surface,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                            shape = RoundedCornerShape(12.dp),
                        ),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        // Miniatur Canvas denah
                        val primaryColor = MaterialTheme.colorScheme.primary
                        val outlineColor = MaterialTheme.colorScheme.outline
                        Canvas(modifier = Modifier.size(56.dp)) {
                            val maxW = ruanganList.maxOfOrNull { it.x + it.panjang } ?: 1.0
                            val maxH = ruanganList.maxOfOrNull { it.y + it.lebar } ?: 1.0
                            val scale = size.minDimension / maxOf(maxW, maxH)

                            ruanganList.forEach { r ->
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

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = template.nama,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "Luas ${template.luasM2.toInt()} m² • $jmlKamar Kamar Tidur",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.height(1.dp))
                            Text(
                                text = "$jmlPintu Pintu, $jmlJendela Jendela",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Terpilih",
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }
            item {
                Spacer(Modifier.height(32.dp))
            }
        }
    }

    // Dialog Konfirmasi Penggantian Denah
    if (dialogKonfirmasiTampil) {
        AlertDialog(
            onDismissRequest = { dialogKonfirmasiTampil = false },
            title = { Text("Ganti Denah") },
            text = { Text("Denah saat ini akan diganti. Lanjutkan?") },
            confirmButton = {
                Button(
                    onClick = {
                        dialogKonfirmasiTampil = false
                        prosesTerapkan()
                    },
                ) {
                    Text("Lanjutkan")
                }
            },
            dismissButton = {
                TextButton(onClick = { dialogKonfirmasiTampil = false }) {
                    Text("Batal")
                }
            },
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PilihTemplateScreenPreview() {
    BangunKuTheme {
        PilihTemplateScreen(
            proyekId = 1L,
            onSelesaiPilih = {},
            onBackClick = {},
        )
    }
}
