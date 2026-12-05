package com.example.bangunku.ui.auth

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.example.bangunku.ui.PlaceholderScreen

@Composable
fun LoginScreen(onLoginClick: () -> Unit) {
    PlaceholderScreen(title = "Login") {
        Button(onClick = onLoginClick) { Text("Masuk") }
    }
}