package com.example.bangunku.domain

import kotlin.math.hypot

data class Ruangan(
    val id: Long,
    val nama: String,
    val x: Double,
    val y: Double,
    val panjang: Double,
    val lebar: Double,
) {
    val luas: Double get() = panjang * lebar
}

data class Dinding(
    val id: Long,
    val x1: Double,
    val y1: Double,
    val x2: Double,
    val y2: Double,
    val tebal: Double,
    val tinggi: Double,
) {
    val panjang: Double get() = hypot(x2 - x1, y2 - y1)
}

data class Pintu(
    val id: Long,
    val dindingId: Long,
    val posisi: Double,
    val lebar: Double,
    val tinggi: Double,
) {
    val luas: Double get() = lebar * tinggi
}

data class Jendela(
    val id: Long,
    val dindingId: Long,
    val posisi: Double,
    val lebar: Double,
    val tinggi: Double,
) {
    val luas: Double get() = lebar * tinggi
}

data class Denah(
    val ruangan: List<Ruangan>,
    val dinding: List<Dinding>,
    val pintu: List<Pintu>,
    val jendela: List<Jendela>,
    val sudutAtap: Double = 30.0,
)
