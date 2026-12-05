package com.example.bangunku.ui.editor

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.example.bangunku.ui.PlaceholderScreen

@Composable
fun EditorDenahScreen(
    proyekId: Long,
    onLanjutClick: () -> Unit,
) {
    PlaceholderScreen(
        title = "Editor Denah",
        description = "proyekId = $proyekId",
    ) {
        Button(onClick = onLanjutClick) { Text("Pilih material") }
    }
}