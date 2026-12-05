package com.example.bangunku.ui.template

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.example.bangunku.ui.PlaceholderScreen

@Composable
fun PilihTemplateScreen(
    onDenahKosongClick: () -> Unit,
    onTemplateClick: () -> Unit,
) {
    PlaceholderScreen(title = "Pilih Template") {
        Button(onClick = onDenahKosongClick) { Text("Denah kosong") }
        Button(onClick = onTemplateClick) { Text("Pakai template") }
    }
}