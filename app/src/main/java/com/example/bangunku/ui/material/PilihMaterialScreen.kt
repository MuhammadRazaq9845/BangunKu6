package com.example.bangunku.ui.material

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bangunku.BangunKuApp
import com.example.bangunku.util.hargaBerformat
import com.example.bangunku.util.label

/**
 * Layar SEMENTARA (tahap 2): hanya menampilkan daftar material dari database.
 * UI final dikerjakan di tahap 8. proyekId belum dipakai; pilihan material per proyek
 * baru disimpan di tahap berikutnya.
 */
@Composable
fun PilihMaterialScreen(proyekId: Long, onLanjutClick: () -> Unit) {
    val app = LocalContext.current.applicationContext as BangunKuApp
    val viewModel: PilihMaterialViewModel = viewModel(
        factory = PilihMaterialViewModel.pabrik(app.materialRepository),
    )
    val daftarPerKomponen by viewModel.daftarPerKomponen.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(16.dp),
    ) {
        Text(text = "Pilih Material", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(8.dp))

        if (daftarPerKomponen.isEmpty()) {
            Text("Memuat data material...", style = MaterialTheme.typography.bodyMedium)
        }

        LazyColumn(modifier = Modifier.weight(1f)) {
            daftarPerKomponen.forEach { (komponen, daftar) ->
                item(key = "judul-${komponen.name}") {
                    Text(
                        text = komponen.label(),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 16.dp, bottom = 4.dp),
                    )
                }
                items(items = daftar, key = { it.id }) { material ->
                    ListItem(
                        headlineContent = { Text(material.nama) },
                        supportingContent = { Text("Satuan: ${material.satuan.label()}") },
                        trailingContent = { Text(material.hargaBerformat()) },
                    )
                }
            }
        }

        Button(
            onClick = onLanjutClick,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
        ) {
            Text("Lihat rincian estimasi")
        }
    }
}
