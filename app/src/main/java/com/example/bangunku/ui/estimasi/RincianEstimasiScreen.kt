package com.example.bangunku.ui.estimasi

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.bangunku.data.ValidasiForm
import com.example.bangunku.ui.components.BangunKuTopBar
import com.example.bangunku.ui.components.EmptyState
import com.example.bangunku.ui.components.PrimaryButton
import com.example.bangunku.ui.theme.BangunKuTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RincianEstimasiScreen(
    proyekId: Long,
    namaProyekSaatIni: String = "Proyek Saya",
    onSimpanClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit = {},
) {
    var dialogSimpanTampil by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            BangunKuTopBar(
                title = "Rincian Estimasi",
                onBackClick = onBackClick,
            )
        },
        bottomBar = {
            Box(modifier = Modifier.padding(16.dp)) {
                PrimaryButton(
                    text = "Simpan Proyek",
                    onClick = { dialogSimpanTampil = true },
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
                description = "Rincian estimasi biaya untuk proyek #$proyekId sedang dalam pengembangan.",
                icon = Icons.Default.Info,
            )
        }
    }

    if (dialogSimpanTampil) {
        DialogSimpanProyek(
            namaAwal = namaProyekSaatIni,
            onDismiss = { dialogSimpanTampil = false },
            onSimpan = { namaBaru ->
                dialogSimpanTampil = false
                onSimpanClick(namaBaru)
            },
        )
    }
}

@Composable
private fun DialogSimpanProyek(
    namaAwal: String,
    onDismiss: () -> Unit,
    onSimpan: (String) -> Unit,
) {
    var namaInput by remember { mutableStateOf(namaAwal) }
    var namaError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Simpan Proyek") },
        text = {
            Column {
                OutlinedTextField(
                    value = namaInput,
                    onValueChange = {
                        namaInput = it
                        namaError = ValidasiForm.validasiNamaProyek(it)
                    },
                    label = { Text("Nama proyek") },
                    isError = namaError != null,
                    supportingText = namaError?.let { { Text(it) } },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val err = ValidasiForm.validasiNamaProyek(namaInput)
                    namaError = err
                    if (err == null) {
                        onSimpan(namaInput.trim())
                    }
                },
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        },
    )
}

@Preview(showBackground = true)
@Composable
fun RincianEstimasiScreenPreview() {
    BangunKuTheme {
        RincianEstimasiScreen(
            proyekId = 1L,
            onSimpanClick = {},
        )
    }
}
