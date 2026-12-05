package com.example.bangunku.ui.material

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.example.bangunku.ui.PlaceholderScreen

@Composable
fun PilihMaterialScreen(
    proyekId: Long,
    onLanjutClick: () -> Unit,
) {
    PlaceholderScreen(
        title = "Pilih Material",
        description = "proyekId = $proyekId",
    ) {
        Button(onClick = onLanjutClick) { Text("Lihat rincian estimasi") }
    }
}