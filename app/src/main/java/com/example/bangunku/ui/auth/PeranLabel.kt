package com.example.bangunku.ui.auth

import com.example.bangunku.data.Peran

/** Teks peran untuk ditampilkan di layar. */
fun Peran.label(): String = when (this) {
    Peran.PELANGGAN -> "Pelanggan"
    Peran.ADMIN -> "Admin"
}