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
fun LoginScreen(
    state: LoginUiState,
    onEmailChange: (String) -> Unit,
    onKataSandiChange: (String) -> Unit,
    onToggleTampilkan: () -> Unit,
    onLoginClick: () -> Unit,
    onDaftarClick: () -> Unit,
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
                text = "BangunKu",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = "Masuk untuk melanjutkan estimasi biaya rumah",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(Modifier.height(8.dp))

            KolomAuth(
                value = state.email,
                onValueChange = onEmailChange,
                label = "Email",
                enabled = !state.sedangMemuat,
                keyboardType = KeyboardType.Email,
                leadingIcon = Icons.Default.Email,
            )
            KolomAuth(
                value = state.kataSandi,
                onValueChange = onKataSandiChange,
                label = "Kata sandi",
                enabled = !state.sedangMemuat,
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done,
                onImeAction = onLoginClick,
                sembunyikan = !state.tampilkanKataSandi,
                leadingIcon = Icons.Default.Lock,
                trailingIcon = {
                    TextButton(onClick = onToggleTampilkan) {
                        Text(
                            text = if (state.tampilkanKataSandi) "Sembunyikan" else "Tampilkan",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                },
            )

            if (state.pesanError != null) {
                Text(
                    text = state.pesanError,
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
                    text = "Masuk",
                    onClick = onLoginClick,
                )
            }

            TextButton(
                onClick = onDaftarClick,
                enabled = !state.sedangMemuat,
                modifier = Modifier.height(48.dp),
            ) {
                Text(text = "Belum punya akun? Daftar", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LoginScreenPreview() {
    BangunKuTheme {
        LoginScreen(
            state = LoginUiState(email = "budi@contoh.com", kataSandi = "rahasia"),
            onEmailChange = {},
            onKataSandiChange = {},
            onToggleTampilkan = {},
            onLoginClick = {},
            onDaftarClick = {},
        )
    }
}
