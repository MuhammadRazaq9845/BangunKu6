package com.example.bangunku.domain

import com.example.bangunku.data.JenisKomponen
import com.example.bangunku.data.SatuanHarga

internal object DataUji {

    val pilihanContoh: Map<JenisKomponen, PilihanMaterial> = mapOf(
        JenisKomponen.DINDING to PilihanMaterial("Bata merah 1/2 batu", SatuanHarga.M2, 63_000),
        JenisKomponen.PINTU to PilihanMaterial("Pintu PVC kamar mandi 70x195", SatuanHarga.UNIT, 450_000),
        JenisKomponen.JENDELA to PilihanMaterial("Jendela kayu + kaca (kusen dan daun)", SatuanHarga.UNIT, 450_000),
        JenisKomponen.LANTAI to PilihanMaterial("Keramik lantai 40x40", SatuanHarga.M2, 60_000),
        JenisKomponen.ATAP to PilihanMaterial("Genteng metal pasir", SatuanHarga.M2, 43_740),
    )

    fun denahSatuRuangan(denganBukaan: Boolean = true) = Denah(
        ruangan = listOf(Ruangan(1, "Kamar", 0.0, 0.0, 4.0, 3.0)),
        dinding = listOf(
            Dinding(1, 0.0, 0.0, 4.0, 0.0, 0.15, 3.0),
            Dinding(2, 0.0, 3.0, 4.0, 3.0, 0.15, 3.0),
            Dinding(3, 0.0, 0.0, 0.0, 3.0, 0.15, 3.0),
            Dinding(4, 4.0, 0.0, 4.0, 3.0, 0.15, 3.0),
        ),
        pintu = if (denganBukaan) listOf(Pintu(1, 2, 2.0, 0.9, 2.1)) else emptyList(),
        jendela = if (denganBukaan) listOf(Jendela(1, 1, 2.0, 1.2, 1.0)) else emptyList(),
        sudutAtap = 30.0,
    )
}
