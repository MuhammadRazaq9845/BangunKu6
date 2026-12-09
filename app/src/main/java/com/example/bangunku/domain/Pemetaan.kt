package com.example.bangunku.domain

import com.example.bangunku.data.DenahLengkap
import com.example.bangunku.data.DindingEntity
import com.example.bangunku.data.JendelaEntity
import com.example.bangunku.data.MaterialEntity
import com.example.bangunku.data.PintuEntity
import com.example.bangunku.data.RuanganEntity

fun RuanganEntity.keDomain() = Ruangan(
    id = id, nama = nama, x = x, y = y, panjang = panjang, lebar = lebar,
)

fun DindingEntity.keDomain() = Dinding(
    id = id, x1 = x1, y1 = y1, x2 = x2, y2 = y2, tebal = tebal, tinggi = tinggi,
)

fun PintuEntity.keDomain() = Pintu(
    id = id, dindingId = dindingId, posisi = posisi, lebar = lebar, tinggi = tinggi,
)

fun JendelaEntity.keDomain() = Jendela(
    id = id, dindingId = dindingId, posisi = posisi, lebar = lebar, tinggi = tinggi,
)

fun DenahLengkap.keDomain() = Denah(
    ruangan = ruangan.map { it.keDomain() },
    dinding = dinding.map { it.keDomain() },
    pintu = pintu.map { it.keDomain() },
    jendela = jendela.map { it.keDomain() },
    sudutAtap = denah.sudutAtap,
)

fun MaterialEntity.keDomain() = PilihanMaterial(
    nama = nama,
    satuan = satuan,
    hargaSatuan = hargaSatuan,
)
