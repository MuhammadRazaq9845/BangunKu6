package com.example.bangunku.ui.material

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bangunku.BangunKuApp
import com.example.bangunku.data.JenisKomponen
import com.example.bangunku.data.MaterialEntity
import com.example.bangunku.data.SatuanHarga
import com.example.bangunku.domain.HasilEstimasi
import com.example.bangunku.ui.components.BangunKuTopBar
import com.example.bangunku.ui.components.PrimaryButton
import com.example.bangunku.ui.theme.BangunKuTheme
import com.example.bangunku.util.formatRupiah
import com.example.bangunku.util.hargaBerformat
import com.example.bangunku.util.label

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PilihMaterialScreen(
    proyekId: Long,
    onLanjutClick: () -> Unit,
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit = {},
) {
    val context = LocalContext.current
    val app = try {
        context.applicationContext as? BangunKuApp
    } catch (e: Exception) {
        null
    }

    val viewModel: PilihMaterialViewModel? = if (app != null) {
        viewModel(
            key = "pilih_material_$proyekId",
            factory = PilihMaterialViewModel.pabrik(
                materialRepository = app.materialRepository,
                proyekRepository = app.proyekRepository,
                denahRepository = app.denahRepository,
                proyekId = proyekId,
            ),
        )
    } else {
        null
    }

    val daftarPerKomponen = if (viewModel != null) {
        viewModel.daftarPerKomponen.collectAsState().value
    } else {
        listOf(
            JenisKomponen.DINDING to listOf(
                MaterialEntity(1, "Bata merah 1/2 batu", JenisKomponen.DINDING, SatuanHarga.M2, 63_000),
                MaterialEntity(2, "Batako 10x20x40", JenisKomponen.DINDING, SatuanHarga.M2, 38_500),
            ),
            JenisKomponen.PINTU to listOf(
                MaterialEntity(3, "Pintu PVC kamar mandi 70x195", JenisKomponen.PINTU, SatuanHarga.UNIT, 450_000),
            ),
        )
    }

    val pilihanTerpilih: Map<JenisKomponen, Long> = if (viewModel != null) {
        viewModel.pilihanTerpilih.collectAsState().value
    } else {
        mapOf(JenisKomponen.DINDING to 1L)
    }

    val estimasi: HasilEstimasi? = if (viewModel != null) {
        viewModel.estimasi.collectAsState().value
    } else {
        HasilEstimasi(
            rincian = emptyList(),
            subtotal = 5_000_000L,
            faktorCadangan = 0.05,
            totalBiaya = 5_250_000L,
        )
    }

    val komponenList = daftarPerKomponen.map { it.first }.ifEmpty { JenisKomponen.entries }
    var selectedTab by remember { mutableIntStateOf(0) }

    val currentKomponen = komponenList.getOrNull(selectedTab) ?: komponenList.firstOrNull() ?: JenisKomponen.DINDING
    val materialList = daftarPerKomponen.firstOrNull { it.first == currentKomponen }?.second ?: emptyList()

    Scaffold(
        topBar = {
            BangunKuTopBar(
                title = "Pilih Material",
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
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Text(
                            text = "Total estimasi",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = estimasi?.let { formatRupiah(it.totalBiaya) } ?: "-",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    PrimaryButton(
                        text = "Lihat Rincian",
                        onClick = {
                            viewModel?.sinkronTotalEstimasi()
                            onLanjutClick()
                        },
                        modifier = Modifier.widthIn(min = 160.dp),
                    )
                }
            }
        },
        modifier = modifier,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                edgePadding = 16.dp,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary,
            ) {
                komponenList.forEachIndexed { index, komponen ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(komponen.label()) },
                    )
                }
            }

            if (materialList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Memuat data material...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(items = materialList, key = { it.id }) { material ->
                        val isSelected = pilihanTerpilih[currentKomponen] == material.id
                        Card(
                            onClick = { viewModel?.pilihMaterial(currentKomponen, material.id) },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer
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
                                        text = material.hargaBerformat(),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                RadioButton(
                                    selected = isSelected,
                                    onClick = { viewModel?.pilihMaterial(currentKomponen, material.id) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PilihMaterialScreenPreview() {
    BangunKuTheme {
        PilihMaterialScreen(
            proyekId = 1L,
            onLanjutClick = {},
        )
    }
}
