package com.example.bangunku.ui.editor

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.bangunku.ui.components.BangunKuTopBar
import com.example.bangunku.ui.components.EmptyState
import com.example.bangunku.ui.components.PrimaryButton
import com.example.bangunku.ui.theme.BangunKuTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorDenahScreen(
    proyekId: Long,
    onLanjutClick: () -> Unit,
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit = {},
) {
    Scaffold(
        topBar = {
            BangunKuTopBar(
                title = "Editor Denah",
                onBackClick = onBackClick,
            )
        },
        bottomBar = {
            Box(modifier = Modifier.padding(16.dp)) {
                PrimaryButton(
                    text = "Lanjut ke Pilih Material",
                    onClick = onLanjutClick,
                )
            }
        },
        modifier = modifier,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
        ) {
            EmptyState(
                title = "Segera hadir",
                description = "Editor denah interaktif untuk proyek #$proyekId sedang dalam pengembangan.",
                icon = Icons.Default.Info,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun EditorDenahScreenPreview() {
    BangunKuTheme {
        EditorDenahScreen(
            proyekId = 1L,
            onLanjutClick = {},
        )
    }
}
