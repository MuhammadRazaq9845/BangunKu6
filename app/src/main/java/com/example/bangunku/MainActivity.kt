package com.example.bangunku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.bangunku.navigation.AppNavHost
import com.example.bangunku.ui.auth.AuthViewModel
import com.example.bangunku.ui.theme.BangunKuTheme

class MainActivity : ComponentActivity() {

    // Satu AuthViewModel untuk seluruh aplikasi; repository diambil dari AppContainer.
    private val authViewModel: AuthViewModel by viewModels {
        AuthViewModel.factory((application as BangunKuApp).authRepository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BangunKuTheme {
                // Surface memberi warna latar sesuai tema (terang/gelap)
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    AppNavHost(authViewModel = authViewModel)
                }
            }
        }
    }
}