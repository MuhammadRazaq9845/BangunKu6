package com.example.bangunku.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.bangunku.ui.components.PrimaryButton
import com.example.bangunku.ui.theme.BangunKuTheme

@Composable
fun RegistrasiScreen(
    state: RegistrasiUiState,
    onNamaChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onKataSandiChange: (String) -> Unit,
    onUlangiChange: (String) -> Unit,
    onDaftarClick: () -> Unit,
    onMasukClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 400.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .background(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(16.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Default.Home,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(40.dp),
                )
            }

            Text(
                text = "Daftar Akun",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = "Buat akun baru untuk mulai membangun",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(Modifier.height(8.dp))

            KolomAuth(
                value = state.nama,
                onValueChange = onNamaChange,
                label = "Nama",
                error = state.namaError,
                enabled = !state.sedangMemuat,
                leadingIcon = Icons.Default.Person,
            )
            KolomAuth(
                value = state.email,
                onValueChange = onEmailChange,
                label = "Email",
                error = state.emailError,
                enabled = !state.sedangMemuat,
                keyboardType = KeyboardType.Email,
                leadingIcon = Icons.Default.Email,
            )
            KolomAuth(
                value = state.kataSandi,
                onValueChange = onKataSandiChange,
                label = "Kata sandi",
                error = state.kataSandiError,
                enabled = !state.sedangMemuat,
                keyboardType = KeyboardType.Password,
                sembunyikan = true,
                leadingIcon = Icons.Default.Lock,
            )
            KolomAuth(
                value = state.ulangiKataSandi,
                onValueChange = onUlangiChange,
                label = "Ulangi kata sandi",
                error = state.ulangiError,
                enabled = !state.sedangMemuat,
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done,
                onImeAction = onDaftarClick,
                sembunyikan = true,
                leadingIcon = Icons.Default.Lock,
            )

            if (state.pesanUmum != null) {
                Text(
                    text = state.pesanUmum,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Spacer(Modifier.height(8.dp))

            if (state.sedangMemuat) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.dp,
                    )
                }
            } else {
                PrimaryButton(
                    text = "Daftar",
                    onClick = onDaftarClick,
                )
            }

            TextButton(
                onClick = onMasukClick,
                enabled = !state.sedangMemuat,
                modifier = Modifier.height(48.dp),
            ) {
                Text(text = "Sudah punya akun? Masuk", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RegistrasiScreenPreview() {
    BangunKuTheme {
        RegistrasiScreen(
            state = RegistrasiUiState(nama = "Budi Santoso", email = "budi@contoh.com"),
            onNamaChange = {},
            onEmailChange = {},
            onKataSandiChange = {},
            onUlangiChange = {},
            onDaftarClick = {},
            onMasukClick = {},
        )
    }
}
