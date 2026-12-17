package com.example.bangunku.domain

import com.example.bangunku.data.JenisKomponen
import com.example.bangunku.data.SatuanHarga
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class KonversiSatuanMaterialTest {

    private fun buatRincian(
        komponen: JenisKomponen,
        namaMaterial: String,
        kuantitas: Double,
        satuan: SatuanHarga = if (komponen == JenisKomponen.PINTU || komponen == JenisKomponen.JENDELA) {
            SatuanHarga.UNIT
        } else {
            SatuanHarga.M2
        },
    ) = RincianKomponen(
        komponen = komponen,
        namaMaterial = namaMaterial,
        kuantitas = kuantitas,
        satuan = satuan,
        hargaSatuan = 50_000L,
        subtotal = 100_000L,
    )

    @Test
    fun dinding_tigaMaterialBawaan_termasukCadanganDanPembulatanKeAtas() {
        val bataMerah = KonversiSatuanMaterial.hitung(
            buatRincian(JenisKomponen.DINDING, "Bata Merah", 110.5),
            faktorCadangan = 0.05,
        )
        // 110.5 * 1.05 * 70 = 8121.75 -> 8122
        assertEquals(8_122L, bataMerah.jumlahBeli)
        assertEquals("buah", bataMerah.satuanBeli)
        assertEquals("70 buah/m²", bataMerah.keteranganRumus)
        assertTrue(bataMerah.termasukCadangan)
        assertNull(bataMerah.luasFallbackM2)

        val batako = KonversiSatuanMaterial.hitung(
            buatRincian(JenisKomponen.DINDING, "Batako", 100.0),
            faktorCadangan = 0.05,
        )
        // 100.0 * 1.05 * 12.5 = 1312.5 -> 1313
        assertEquals(1_313L, batako.jumlahBeli)
        assertEquals("buah", batako.satuanBeli)
        assertEquals("12,5 buah/m²", batako.keteranganRumus)
        assertTrue(batako.termasukCadangan)

        val hebel = KonversiSatuanMaterial.hitung(
            buatRincian(JenisKomponen.DINDING, "Bata Ringan (Hebel)", 100.0),
            faktorCadangan = 0.05,
        )
        // 100.0 * 1.05 * 8.33 = 874.65 -> 875
        assertEquals(875L, hebel.jumlahBeli)
        assertEquals("buah", hebel.satuanBeli)
        assertEquals("8,33 buah/m²", hebel.keteranganRumus)
        assertTrue(hebel.termasukCadangan)
    }

    @Test
    fun lantai_tigaMaterialBawaan_terhitungDusDanTotalKeping() {
        val keramik40 = KonversiSatuanMaterial.hitung(
            buatRincian(JenisKomponen.LANTAI, "Keramik 40x40", 36.0),
            faktorCadangan = 0.05,
        )
        // 36.0 * 1.05 = 37.8; 37.8 / 0.96 = 39.375 -> 40 dus (240 keping)
        assertEquals(40L, keramik40.jumlahBeli)
        assertEquals("dus", keramik40.satuanBeli)
        assertEquals(240L, keramik40.jumlahTambahan)
        assertEquals("keping", keramik40.satuanTambahan)
        assertEquals("0,96 m²/dus (isi 6 keping)", keramik40.keteranganRumus)
        assertTrue(keramik40.termasukCadangan)

        val keramik50 = KonversiSatuanMaterial.hitung(
            buatRincian(JenisKomponen.LANTAI, "Keramik 50x50", 36.0),
            faktorCadangan = 0.05,
        )
        // 37.8 / 1.0 = 37.8 -> 38 dus (152 keping)
        assertEquals(38L, keramik50.jumlahBeli)
        assertEquals("dus", keramik50.satuanBeli)
        assertEquals(152L, keramik50.jumlahTambahan)
        assertEquals("keping", keramik50.satuanTambahan)
        assertEquals("1 m²/dus (isi 4 keping)", keramik50.keteranganRumus)
        assertTrue(keramik50.termasukCadangan)

        val granit60 = KonversiSatuanMaterial.hitung(
            buatRincian(JenisKomponen.LANTAI, "Granit 60x60", 36.0),
            faktorCadangan = 0.05,
        )
        // 37.8 / 1.44 = 26.25 -> 27 dus (108 keping)
        assertEquals(27L, granit60.jumlahBeli)
        assertEquals("dus", granit60.satuanBeli)
        assertEquals(108L, granit60.jumlahTambahan)
        assertEquals("keping", granit60.satuanTambahan)
        assertEquals("1,44 m²/dus (isi 4 keping)", granit60.keteranganRumus)
        assertTrue(granit60.termasukCadangan)
    }

    @Test
    fun atap_tigaMaterialBawaan_termasukCadanganDanPembulatanKeAtas() {
        val metal = KonversiSatuanMaterial.hitung(
            buatRincian(JenisKomponen.ATAP, "Genteng Metal", 41.57),
            faktorCadangan = 0.05,
        )
        // 41.57 * 1.05 * 1.62 = 70.71057 -> 71 lembar
        assertEquals(71L, metal.jumlahBeli)
        assertEquals("lembar", metal.satuanBeli)
        assertEquals("1,62 lembar/m²", metal.keteranganRumus)
        assertTrue(metal.termasukCadangan)

        val beton = KonversiSatuanMaterial.hitung(
            buatRincian(JenisKomponen.ATAP, "Genteng Beton", 41.0),
            faktorCadangan = 0.05,
        )
        // 41.0 * 1.05 * 11.0 = 473.55 -> 474 buah
        assertEquals(474L, beton.jumlahBeli)
        assertEquals("buah", beton.satuanBeli)
        assertEquals("11 buah/m²", beton.keteranganRumus)
        assertTrue(beton.termasukCadangan)

        val keramik = KonversiSatuanMaterial.hitung(
            buatRincian(JenisKomponen.ATAP, "Genteng Keramik", 41.0),
            faktorCadangan = 0.05,
        )
        // 41.0 * 1.05 * 14.5 = 624.225 -> 625 buah
        assertEquals(625L, keramik.jumlahBeli)
        assertEquals("buah", keramik.satuanBeli)
        assertEquals("14,5 buah/m²", keramik.keteranganRumus)
        assertTrue(keramik.termasukCadangan)
    }

    @Test
    fun pintuDanJendela_limaMaterialBawaan_tanpaCadangan() {
        val pintuBawaan = listOf("Pintu PVC", "Pintu UPVC", "Pintu UPVC + Kusen")
        pintuBawaan.forEach { nama ->
            val hasil = KonversiSatuanMaterial.hitung(
                buatRincian(JenisKomponen.PINTU, nama, 4.0),
                faktorCadangan = 0.05,
            )
            assertEquals(4L, hasil.jumlahBeli)
            assertEquals("unit", hasil.satuanBeli)
            assertEquals("Sesuai jumlah pintu pada denah", hasil.keteranganRumus)
            assertFalse(hasil.termasukCadangan)
        }

        val jendelaBawaan = listOf("Jendela Kayu + Kaca", "Jendela UPVC + Kaca")
        jendelaBawaan.forEach { nama ->
            val hasil = KonversiSatuanMaterial.hitung(
                buatRincian(JenisKomponen.JENDELA, nama, 5.0),
                faktorCadangan = 0.05,
            )
            assertEquals(5L, hasil.jumlahBeli)
            assertEquals("unit", hasil.satuanBeli)
            assertEquals("Sesuai jumlah jendela pada denah", hasil.keteranganRumus)
            assertFalse(hasil.termasukCadangan)
        }
    }

    @Test
    fun denahKosong_kuantitasNol_hasilNolBukanSatu() {
        val dinding = KonversiSatuanMaterial.hitung(
            buatRincian(JenisKomponen.DINDING, "Bata Merah", 0.0),
        )
        assertEquals(0L, dinding.jumlahBeli)

        val lantai = KonversiSatuanMaterial.hitung(
            buatRincian(JenisKomponen.LANTAI, "Keramik 40x40", 0.0),
        )
        assertEquals(0L, lantai.jumlahBeli)
        assertEquals(0L, lantai.jumlahTambahan)

        val atap = KonversiSatuanMaterial.hitung(
            buatRincian(JenisKomponen.ATAP, "Genteng Metal", 0.0),
        )
        assertEquals(0L, atap.jumlahBeli)

        val pintu = KonversiSatuanMaterial.hitung(
            buatRincian(JenisKomponen.PINTU, "Pintu PVC", 0.0),
        )
        assertEquals(0L, pintu.jumlahBeli)

        val jendela = KonversiSatuanMaterial.hitung(
            buatRincian(JenisKomponen.JENDELA, "Jendela Kayu + Kaca", 0.0),
        )
        assertEquals(0L, jendela.jumlahBeli)
    }

    @Test
    fun lantaiCustomDenganPolaUkuran_terhitungDalamKeping() {
        val keramik30 = KonversiSatuanMaterial.hitung(
            buatRincian(JenisKomponen.LANTAI, "Keramik 30x30", 10.0),
            faktorCadangan = 0.05,
        )
        // 10.0 * 1.05 = 10.5; luas per keping = 0.3 * 0.3 = 0.09; 10.5 / 0.09 = 116.666... -> 117
        assertEquals(117L, keramik30.jumlahBeli)
        assertEquals("keping", keramik30.satuanBeli)
        assertNull(keramik30.jumlahTambahan)
        assertEquals("Ukuran 30×30 cm", keramik30.keteranganRumus)
        assertTrue(keramik30.termasukCadangan)
    }

    @Test
    fun materialCustomTidakDikenal_fallbackAmanKeMeterPersegi() {
        val dindingCustom = KonversiSatuanMaterial.hitung(
            buatRincian(JenisKomponen.DINDING, "Dinding Panel Kaca", 20.0),
            faktorCadangan = 0.05,
        )
        assertNull(dindingCustom.jumlahBeli)
        assertEquals("m²", dindingCustom.satuanBeli)
        assertEquals(21.0, dindingCustom.luasFallbackM2 ?: 0.0, 1e-9)
        assertEquals("Satuan beli toko belum tersedia", dindingCustom.keteranganRumus)
        assertTrue(dindingCustom.termasukCadangan)

        val lantaiCustom = KonversiSatuanMaterial.hitung(
            buatRincian(JenisKomponen.LANTAI, "Lantai Vinyl Roll", 10.0),
            faktorCadangan = 0.05,
        )
        assertNull(lantaiCustom.jumlahBeli)
        assertEquals("m²", lantaiCustom.satuanBeli)
        assertEquals(10.5, lantaiCustom.luasFallbackM2 ?: 0.0, 1e-9)

        val atapCustom = KonversiSatuanMaterial.hitung(
            buatRincian(JenisKomponen.ATAP, "Atap Polycarbonate", 10.0),
            faktorCadangan = 0.05,
        )
        assertNull(atapCustom.jumlahBeli)
        assertEquals("m²", atapCustom.satuanBeli)
        assertEquals(10.5, atapCustom.luasFallbackM2 ?: 0.0, 1e-9)
    }

    @Test
    fun hitungSemua_mengembalikanLimaItemSesuaiUrutanKomponen() {
        val hasil = KalkulatorEstimasi.hitung(
            DataUji.denahSatuRuangan(),
            DataUji.pilihanContoh,
            faktorCadangan = 0.05,
        )
        val daftar = KonversiSatuanMaterial.hitungSemua(hasil)
        assertEquals(5, daftar.size)
        assertEquals(
            listOf(
                JenisKomponen.DINDING,
                JenisKomponen.PINTU,
                JenisKomponen.JENDELA,
                JenisKomponen.LANTAI,
                JenisKomponen.ATAP,
            ),
            daftar.map { it.komponen },
        )
    }
}
