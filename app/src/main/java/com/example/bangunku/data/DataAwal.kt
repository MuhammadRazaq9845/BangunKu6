package com.example.bangunku.data

import androidx.room.withTransaction
import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.abs
import kotlin.math.hypot

/**
 * Data awal (material + 3 template denah). Semua ukuran meter, uang rupiah bulat.
 * Harga adalah harga contoh; baris bertanda (Bab IV) berasal dari sketsa Bab IV.
 */
object DataAwal {

    // ---------------------------------------------------------------- model data awal

    enum class Sisi { ATAS, BAWAH, KIRI, KANAN }

    data class MaterialAwal(
        val nama: String,
        val komponen: JenisKomponen,
        val satuan: SatuanHarga,
        val hargaSatuan: Long,
    )

    /** panjang = ukuran searah sumbu x, lebar = searah sumbu y; (x, y) = sudut kiri atas. */
    data class RuanganAwal(
        val nama: String,
        val jenis: JenisRuangan,
        val x: Double,
        val y: Double,
        val panjang: Double,
        val lebar: Double,
    ) {
        val luas: Double get() = panjang * lebar
    }

    data class Persegi(
        val x: Double,
        val y: Double,
        val panjang: Double,
        val lebar: Double,
    )

    /** Bukaan (pintu/jendela) di salah satu sisi sebuah ruangan, ditaruh di tengah sisi itu. */
    data class BukaanAwal(val namaRuangan: String, val sisi: Sisi)

    data class TemplateAwal(
        val nama: String,
        val luasM2: Double,
        val ruangan: List<RuanganAwal>,
        val pintu: List<BukaanAwal>,
        val jendela: List<BukaanAwal>,
    )

    /** Hasil perhitungan geometri sebelum disimpan (murni Kotlin, bisa diuji tanpa Android). */
    data class SegmenDinding(val x1: Double, val y1: Double, val x2: Double, val y2: Double) {
        val horizontal: Boolean get() = y1 == y2
        val panjang: Double get() = hypot(x2 - x1, y2 - y1)
    }

    /** posisi = jarak dari titik awal dinding ke titik tengah bukaan. */
    data class RencanaBukaan(val indeksDinding: Int, val posisi: Double)

    data class RencanaDenah(
        val dinding: List<SegmenDinding>,
        val pintu: List<RencanaBukaan>,
        val jendela: List<RencanaBukaan>,
    )

    // Ukuran standar. Sengaja diulang di sini (sama dengan default di entity) karena
    // dipakai untuk memeriksa apakah bukaan muat di dinding.
    private const val TEBAL_DINDING = 0.15
    private const val TINGGI_DINDING = 3.0
    private const val LEBAR_PINTU = 0.9
    private const val TINGGI_PINTU = 2.1
    private const val LEBAR_JENDELA = 1.2
    private const val TINGGI_JENDELA = 1.0
    private const val TOLERANSI = 1e-9

    // ---------------------------------------------------------------- konstanta: material

    val MATERIAL_AWAL: List<MaterialAwal> = listOf(
        // DINDING (per m2)
        MaterialAwal("Bata merah 1/2 batu", JenisKomponen.DINDING, SatuanHarga.M2, 63_000L),
        MaterialAwal("Batako 10x20x40", JenisKomponen.DINDING, SatuanHarga.M2, 38_500L),
        MaterialAwal("Bata ringan (hebel) 10 cm", JenisKomponen.DINDING, SatuanHarga.M2, 80_000L),
        // LANTAI (per m2)
        MaterialAwal("Keramik lantai 40x40", JenisKomponen.LANTAI, SatuanHarga.M2, 60_000L),
        MaterialAwal("Keramik lantai 50x50", JenisKomponen.LANTAI, SatuanHarga.M2, 85_000L),
        MaterialAwal("Granit tile 60x60", JenisKomponen.LANTAI, SatuanHarga.M2, 233_000L),
        // ATAP (per m2)
        MaterialAwal("Genteng metal pasir", JenisKomponen.ATAP, SatuanHarga.M2, 43_740L),
        MaterialAwal("Genteng beton", JenisKomponen.ATAP, SatuanHarga.M2, 50_000L),
        MaterialAwal("Genteng keramik", JenisKomponen.ATAP, SatuanHarga.M2, 168_000L),
        // PINTU (per unit)
        MaterialAwal("Pintu PVC kamar mandi 70x195", JenisKomponen.PINTU, SatuanHarga.UNIT, 450_000L),
        MaterialAwal("Pintu UPVC 70x198", JenisKomponen.PINTU, SatuanHarga.UNIT, 750_000L),
        MaterialAwal("Pintu UPVC + kusen 80x210", JenisKomponen.PINTU, SatuanHarga.UNIT, 1_350_000L),
        // JENDELA (per unit)
        MaterialAwal("Jendela kayu + kaca (kusen dan daun)", JenisKomponen.JENDELA, SatuanHarga.UNIT, 450_000L),
        MaterialAwal("Jendela UPVC jungkit + kaca mati", JenisKomponen.JENDELA, SatuanHarga.UNIT, 3_045_000L),
    )

    // ---------------------------------------------------------------- konstanta: template

    private fun ruang(
        nama: String, jenis: JenisRuangan, x: Int, y: Int, panjang: Int, lebar: Int,
    ) = RuanganAwal(nama, jenis, x.toDouble(), y.toDouble(), panjang.toDouble(), lebar.toDouble())

    private fun bukaan(ruangan: String, sisi: Sisi) = BukaanAwal(ruangan, sisi)

    private val TIPE_36 = TemplateAwal(
        nama = "Tipe 36",
        luasM2 = 36.0, // bangunan 6 x 6
        ruangan = listOf(
            ruang("Kamar Tidur", JenisRuangan.KAMAR_TIDUR, 0, 0, 4, 3),
            ruang("Kamar Mandi/WC", JenisRuangan.KAMAR_MANDI_WC, 4, 0, 2, 2),
            ruang("Koridor", JenisRuangan.KORIDOR, 4, 2, 2, 1),
            ruang("Ruang Tamu", JenisRuangan.RUANG_TAMU, 0, 3, 4, 3),
            ruang("Dapur", JenisRuangan.DAPUR, 4, 3, 2, 3),
        ),
        pintu = listOf(
            bukaan("Ruang Tamu", Sisi.BAWAH), // pintu utama
            bukaan("Kamar Tidur", Sisi.BAWAH),
            bukaan("Kamar Mandi/WC", Sisi.BAWAH),
            bukaan("Koridor", Sisi.BAWAH),
            bukaan("Dapur", Sisi.KIRI),
        ),
        jendela = listOf(
            bukaan("Kamar Tidur", Sisi.ATAS),
            bukaan("Kamar Tidur", Sisi.KIRI),
            bukaan("Ruang Tamu", Sisi.KIRI),
            bukaan("Dapur", Sisi.KANAN),
        ),
    )

    private val TIPE_45 = TemplateAwal(
        nama = "Tipe 45",
        luasM2 = 45.0, // bangunan 9 x 5
        ruangan = listOf(
            ruang("Kamar Tidur 1", JenisRuangan.KAMAR_TIDUR, 0, 0, 3, 3),
            ruang("Kamar Tidur 2", JenisRuangan.KAMAR_TIDUR, 3, 0, 3, 3),
            ruang("Kamar Mandi/WC", JenisRuangan.KAMAR_MANDI_WC, 6, 0, 3, 2),
            ruang("Dapur", JenisRuangan.DAPUR, 6, 2, 3, 3),
            ruang("Ruang Tamu", JenisRuangan.RUANG_TAMU, 0, 3, 6, 2),
        ),
        pintu = listOf(
            bukaan("Ruang Tamu", Sisi.BAWAH), // pintu utama
            bukaan("Kamar Tidur 1", Sisi.BAWAH),
            bukaan("Kamar Tidur 2", Sisi.BAWAH),
            bukaan("Kamar Mandi/WC", Sisi.BAWAH),
            bukaan("Dapur", Sisi.KIRI),
        ),
        jendela = listOf(
            bukaan("Kamar Tidur 1", Sisi.ATAS),
            bukaan("Kamar Tidur 2", Sisi.ATAS),
            bukaan("Ruang Tamu", Sisi.KIRI),
            bukaan("Dapur", Sisi.KANAN),
        ),
    )

    private val TIPE_60 = TemplateAwal(
        nama = "Tipe 60",
        luasM2 = 60.0, // bangunan 10 x 6
        ruangan = listOf(
            ruang("Kamar Tidur 1", JenisRuangan.KAMAR_TIDUR, 0, 0, 4, 3),
            ruang("Kamar Tidur 2", JenisRuangan.KAMAR_TIDUR, 4, 0, 3, 3),
            ruang("Kamar Mandi/WC", JenisRuangan.KAMAR_MANDI_WC, 7, 0, 3, 2),
            ruang("Koridor", JenisRuangan.KORIDOR, 7, 2, 3, 1),
            ruang("Ruang Tamu", JenisRuangan.RUANG_TAMU, 0, 3, 5, 3),
            ruang("Dapur", JenisRuangan.DAPUR, 5, 3, 3, 3),
            ruang("WC", JenisRuangan.KAMAR_MANDI_WC, 8, 3, 2, 3),
        ),
        pintu = listOf(
            bukaan("Ruang Tamu", Sisi.BAWAH), // pintu utama
            bukaan("Kamar Tidur 1", Sisi.BAWAH),
            bukaan("Kamar Tidur 2", Sisi.BAWAH),
            bukaan("Kamar Mandi/WC", Sisi.BAWAH),
            bukaan("Koridor", Sisi.BAWAH),
            bukaan("Dapur", Sisi.BAWAH),
            // Sisi bawah Koridor dan sisi atas WC adalah dinding yang sama (x 8..10, y 3).
            // Keduanya menunjuk satu pintu yang sama, jadi tumpang tindihnya dibuang di
            // rencanakan() dan hanya satu pintu yang tersimpan.
            bukaan("WC", Sisi.ATAS),
        ),
        jendela = listOf(
            bukaan("Kamar Tidur 1", Sisi.ATAS),
            bukaan("Kamar Tidur 1", Sisi.KIRI),
            bukaan("Kamar Tidur 2", Sisi.ATAS),
            bukaan("Ruang Tamu", Sisi.KIRI),
            bukaan("WC", Sisi.KANAN),
        ),
    )

    val TEMPLATE_AWAL: List<TemplateAwal> = listOf(TIPE_36, TIPE_45, TIPE_60)

    // ---------------------------------------------------------------- geometri (murni)

    /** Jumlah luas semua ruangan harus sama dengan luasM2 template; jika tidak, gagal keras. */
    fun periksaLuas(template: TemplateAwal) {
        val jumlah = template.ruangan.sumOf { it.luas }
        check(abs(jumlah - template.luasM2) < TOLERANSI) {
            "Luas ruangan ${template.nama} = $jumlah, seharusnya ${template.luasM2}"
        }
    }

    private fun round2(v: Double): Double =
        BigDecimal.valueOf(v).setScale(2, RoundingMode.HALF_UP).toDouble()

    /**
     * Dinding dibentuk dari tepi tiap ruangan. Pada setiap garis (y tetap atau x tetap),
     * garis dipecah di semua titik pertemuan tepi ruangan, lalu hanya potongan yang
     * tertutup minimal satu tepi yang dipakai. Potongan yang berimpit antar ruangan
     * otomatis menjadi SATU dinding (tidak ada duplikat).
     * Keputusan desain: dinding tidak digabung melewati titik pertemuan, supaya tiap dinding
     * selalu berbatasan dengan himpunan ruangan yang sama sepanjang bentangnya.
     * Titik awal selalu yang koordinatnya lebih kecil (x1 < x2 atau y1 < y2).
     */
    fun bentukDinding(ruangan: List<RuanganAwal>): List<SegmenDinding> =
        bentukDinding(ruangan.map { Persegi(it.x, it.y, it.panjang, it.lebar) })

    @JvmName("bentukDindingPersegi")
    fun bentukDinding(ruangan: List<Persegi>): List<SegmenDinding> {
        val garisHorizontal = sortedMapOf<Double, MutableList<Pair<Double, Double>>>() // y -> rentang x
        val garisVertikal = sortedMapOf<Double, MutableList<Pair<Double, Double>>>() // x -> rentang y
        for (r in ruangan) {
            val rx = round2(r.x)
            val ry = round2(r.y)
            val rKanan = round2(r.x + r.panjang)
            val rBawah = round2(r.y + r.lebar)
            garisHorizontal.getOrPut(ry) { mutableListOf() }.add(rx to rKanan)
            garisHorizontal.getOrPut(rBawah) { mutableListOf() }.add(rx to rKanan)
            garisVertikal.getOrPut(rx) { mutableListOf() }.add(ry to rBawah)
            garisVertikal.getOrPut(rKanan) { mutableListOf() }.add(ry to rBawah)
        }
        val hasil = mutableListOf<SegmenDinding>()
        for ((y, rentang) in garisHorizontal) {
            pecah(rentang).forEach { (a, b) -> hasil.add(SegmenDinding(a, y, b, y)) }
        }
        for ((x, rentang) in garisVertikal) {
            pecah(rentang).forEach { (a, b) -> hasil.add(SegmenDinding(x, a, x, b)) }
        }
        return hasil
    }

    private fun pecah(rentang: List<Pair<Double, Double>>): List<Pair<Double, Double>> {
        val titik = rentang.flatMap { listOf(it.first, it.second) }.distinct().sorted()
        return titik.zipWithNext().filter { (a, b) ->
            rentang.any { it.first <= a && b <= it.second }
        }
    }

    /** Menghitung dinding, pintu, dan jendela sebuah template tanpa menyentuh database. */
    fun rencanakan(template: TemplateAwal): RencanaDenah {
        val dinding = bentukDinding(template.ruangan)
        return RencanaDenah(
            dinding = dinding,
            pintu = tempatkan(template, template.pintu, dinding, LEBAR_PINTU),
            jendela = tempatkan(template, template.jendela, dinding, LEBAR_JENDELA),
        )
    }

    /**
     * Bukaan ditaruh di titik tengah sisi ruangan, pada dinding yang memuat titik itu.
     * Bukaan yang tumpang tindih dengan bukaan lain pada dinding yang sama dianggap bukaan
     * yang sama (kasus sisi bersama dua ruangan) dan dilewati.
     */
    private fun tempatkan(
        template: TemplateAwal,
        daftar: List<BukaanAwal>,
        dinding: List<SegmenDinding>,
        lebar: Double,
    ): List<RencanaBukaan> {
        val hasil = mutableListOf<RencanaBukaan>()
        for (b in daftar) {
            val r = template.ruangan.first { it.nama == b.namaRuangan }
            val horizontal = b.sisi == Sisi.ATAS || b.sisi == Sisi.BAWAH
            val (px, py) = when (b.sisi) {
                Sisi.ATAS -> (r.x + r.panjang / 2) to r.y
                Sisi.BAWAH -> (r.x + r.panjang / 2) to (r.y + r.lebar)
                Sisi.KIRI -> r.x to (r.y + r.lebar / 2)
                Sisi.KANAN -> (r.x + r.panjang) to (r.y + r.lebar / 2)
            }
            val indeks = dinding.indexOfFirst { d ->
                d.horizontal == horizontal && if (horizontal) {
                    abs(d.y1 - py) < TOLERANSI && px >= d.x1 - TOLERANSI && px <= d.x2 + TOLERANSI
                } else {
                    abs(d.x1 - px) < TOLERANSI && py >= d.y1 - TOLERANSI && py <= d.y2 + TOLERANSI
                }
            }
            check(indeks >= 0) { "Tidak ada dinding untuk ${b.namaRuangan} ${b.sisi}" }
            val d = dinding[indeks]
            val posisi = if (horizontal) px - d.x1 else py - d.y1
            check(posisi - lebar / 2 >= -TOLERANSI && posisi + lebar / 2 <= d.panjang + TOLERANSI) {
                "Bukaan ${b.namaRuangan} ${b.sisi} tidak muat di dinding"
            }
            if (hasil.any { it.indeksDinding == indeks && abs(it.posisi - posisi) < lebar }) continue
            hasil.add(RencanaBukaan(indeks, posisi))
        }
        return hasil
    }

    // ---------------------------------------------------------------- pengisian database

    /**
     * Idempoten: jika tabel material sudah berisi, tidak melakukan apa pun. Material dan
     * ketiga template diisi dalam satu transaksi, jadi bila gagal di tengah jalan semuanya
     * dibatalkan dan akan dicoba lagi pada peluncuran berikutnya.
     * Dipanggil dari BangunKuApp setelah database jadi (bukan dari RoomDatabase.Callback).
     */
    suspend fun isiJikaKosong(db: BangunKuDatabase) {
        db.withTransaction {
            if (db.materialDao().hitung() > 0) return@withTransaction
            TEMPLATE_AWAL.forEach { periksaLuas(it) }
            db.materialDao().sisipkanSemua(
                MATERIAL_AWAL.map {
                    MaterialEntity(
                        nama = it.nama,
                        komponen = it.komponen,
                        satuan = it.satuan,
                        hargaSatuan = it.hargaSatuan,
                    )
                },
            )
            TEMPLATE_AWAL.forEach { sisipkanTemplate(db, it) }
        }
    }

    private suspend fun sisipkanTemplate(db: BangunKuDatabase, template: TemplateAwal) {
        val rencana = rencanakan(template)
        val denahDao = db.denahDao()
        val denahId = denahDao.sisipkanDenah(DenahEntity())

        denahDao.sisipkanRuangan(
            template.ruangan.map {
                RuanganEntity(
                    denahId = denahId,
                    nama = it.nama,
                    jenis = it.jenis,
                    x = it.x,
                    y = it.y,
                    panjang = it.panjang,
                    lebar = it.lebar,
                )
            },
        )
        val idDinding = denahDao.sisipkanDinding(
            rencana.dinding.map {
                DindingEntity(
                    denahId = denahId,
                    x1 = it.x1, y1 = it.y1, x2 = it.x2, y2 = it.y2,
                    tebal = TEBAL_DINDING,
                    tinggi = TINGGI_DINDING,
                )
            },
        )
        denahDao.sisipkanPintu(
            rencana.pintu.map {
                PintuEntity(
                    denahId = denahId,
                    dindingId = idDinding[it.indeksDinding],
                    posisi = it.posisi,
                    lebar = LEBAR_PINTU,
                    tinggi = TINGGI_PINTU,
                )
            },
        )
        denahDao.sisipkanJendela(
            rencana.jendela.map {
                JendelaEntity(
                    denahId = denahId,
                    dindingId = idDinding[it.indeksDinding],
                    posisi = it.posisi,
                    lebar = LEBAR_JENDELA,
                    tinggi = TINGGI_JENDELA,
                )
            },
        )
        db.templateDao().sisipkan(
            TemplateEntity(nama = template.nama, luasM2 = template.luasM2, denahId = denahId),
        )
    }
}
