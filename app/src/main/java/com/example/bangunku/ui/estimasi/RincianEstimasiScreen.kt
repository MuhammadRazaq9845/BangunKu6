package com.example.bangunku.ui.estimasi

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.example.bangunku.ui.PlaceholderScreen

@Composable
fun RincianEstimasiScreen(
    proyekId: Long,
    onSimpanClick: () -> Unit,
) {
    PlaceholderScreen(
        title = "Rincian Estimasi",
        description = "proyekId = $proyekId",
    ) {
        // Nanti tombol ini membuka dialog "Simpan proyek".
        Button(onClick = onSimpanClick) { Text("Simpan proyek") }
    }
}