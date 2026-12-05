package com.example.bangunku.ui.admin

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.example.bangunku.ui.PlaceholderScreen

@Composable
fun AdminScreen(onKembaliClick: () -> Unit) {
    PlaceholderScreen(
        title = "Admin",
        description = "Kelola material, harga, dan template.",
    ) {
        Button(onClick = onKembaliClick) { Text("Kembali ke beranda") }
    }
}