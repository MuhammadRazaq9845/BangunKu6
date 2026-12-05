package com.example.bangunku.ui.home

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.example.bangunku.ui.PlaceholderScreen

@Composable
fun BerandaScreen(
    onBuatProyekClick: () -> Unit,
    onAdminClick: () -> Unit,
) {
    PlaceholderScreen(
        title = "Beranda",
        description = "Daftar proyek tersimpan akan tampil di sini.",
    ) {
        Button(onClick = onBuatProyekClick) { Text("Buat proyek baru") }
        Button(onClick = onAdminClick) { Text("Buka layar admin") }
    }
}