package com.example.bangunku.data

import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

data class BukaanSinkron(
    val indeksDinding: Int,
    val posisi: Double,
    val lebar: Double,
    val tinggi: Double,
)

data class HasilSinkron(
    val dinding: List<DindingEntity>,
    val pintu: List<BukaanSinkron>,
    val jendela: List<BukaanSinkron>,
)

object SinkronDinding {

    private enum class Sisi { ATAS, BAWAH, KIRI, KANAN }

    private fun round2(v: Double): Double =
        BigDecimal.valueOf(v).setScale(2, RoundingMode.HALF_UP).toDouble()

    private fun cocokSisi(
        horizontal: Boolean,
        garis: Double,
        mid: Double,
        r: RuanganEntity,
    ): Sisi? {
        val rx = round2(r.x)
        val ry = round2(r.y)
        val rx2 = round2(r.x + r.panjang)
        val ry2 = round2(r.y + r.lebar)
        return if (horizontal) {
            when {
                abs(garis - ry) < 1e-6 && mid >= rx - 1e-6 && mid <= rx2 + 1e-6 -> Sisi.ATAS
                abs(garis - ry2) < 1e-6 && mid >= rx - 1e-6 && mid <= rx2 + 1e-6 -> Sisi.BAWAH
                else -> null
            }
        } else {
            when {
                abs(garis - rx) < 1e-6 && mid >= ry - 1e-6 && mid <= ry2 + 1e-6 -> Sisi.KIRI
                abs(garis - rx2) < 1e-6 && mid >= ry - 1e-6 && mid <= ry2 + 1e-6 -> Sisi.KANAN
                else -> null
            }
        }
    }

    private fun sisiEksklusif(
        horizontal: Boolean,
        garis: Double,
        mid: Double,
        r: RuanganEntity,
        lain: List<RuanganEntity>,
    ): Sisi? {
        val sisi = cocokSisi(horizontal, garis, mid, r) ?: return null
        val tumpangTindihLain = lain.any { other ->
            cocokSisi(horizontal, garis, mid, other) != null
        }
        return if (tumpangTindihLain) null else sisi
    }

    fun hitung(denah: DenahLengkap, ruanganLama: RuanganEntity? = null): HasilSinkron {
        val persegiList = denah.ruangan.map { DataAwal.Persegi(it.x, it.y, it.panjang, it.lebar) }
        val segmenDindingBaru = DataAwal.bentukDinding(persegiList)
        val denahId = denah.denah.id

        val ruanganBaru = ruanganLama?.let { lama -> denah.ruangan.firstOrNull { it.id == lama.id } }
        val geometriBerubah = ruanganLama != null && ruanganBaru != null && (
            round2(ruanganLama.x) != round2(ruanganBaru.x) ||
                round2(ruanganLama.y) != round2(ruanganBaru.y) ||
                round2(ruanganLama.panjang) != round2(ruanganBaru.panjang) ||
                round2(ruanganLama.lebar) != round2(ruanganBaru.lebar)
            )
        val ro = if (geometriBerubah) ruanganLama else null
        val rn = if (geometriBerubah) ruanganBaru else null
        val lain = if (rn != null) {
            denah.ruangan.filter { it.id != rn.id }
        } else {
            emptyList()
        }

        val dindingBaru = segmenDindingBaru.map { seg ->
            val matchExact = denah.dinding.find { old ->
                abs(min(old.x1, old.x2) - seg.x1) < 1e-6 &&
                        abs(min(old.y1, old.y2) - seg.y1) < 1e-6 &&
                        abs(max(old.x1, old.x2) - seg.x2) < 1e-6 &&
                        abs(max(old.y1, old.y2) - seg.y2) < 1e-6
            }

            val matchPullback = if (matchExact == null && ro != null && rn != null) {
                val garis = if (seg.horizontal) seg.y1 else seg.x1
                val mid = if (seg.horizontal) (seg.x1 + seg.x2) / 2.0 else (seg.y1 + seg.y2) / 2.0
                val sisi = sisiEksklusif(seg.horizontal, garis, mid, rn, lain)
                if (sisi != null) {
                    if (seg.horizontal) {
                        val yLama = if (sisi == Sisi.ATAS) round2(ro.y) else round2(ro.y + ro.lebar)
                        val x1Lama = seg.x1 - round2(rn.x) + round2(ro.x)
                        val x2Lama = seg.x2 - round2(rn.x) + round2(ro.x)
                        denah.dinding
                            .filter { old ->
                                abs(old.y1 - old.y2) < 1e-6 && abs(old.y1 - yLama) < 1e-6
                            }
                            .map { old ->
                                val overlap = max(0.0, min(x2Lama, max(old.x1, old.x2)) - max(x1Lama, min(old.x1, old.x2)))
                                old to overlap
                            }
                            .filter { it.second > 1e-6 }
                            .maxByOrNull { it.second }?.first
                    } else {
                        val xLama = if (sisi == Sisi.KIRI) round2(ro.x) else round2(ro.x + ro.panjang)
                        val y1Lama = seg.y1 - round2(rn.y) + round2(ro.y)
                        val y2Lama = seg.y2 - round2(rn.y) + round2(ro.y)
                        denah.dinding
                            .filter { old ->
                                abs(old.x1 - old.x2) < 1e-6 && abs(old.x1 - xLama) < 1e-6
                            }
                            .map { old ->
                                val overlap = max(0.0, min(y2Lama, max(old.y1, old.y2)) - max(y1Lama, min(old.y1, old.y2)))
                                old to overlap
                            }
                            .filter { it.second > 1e-6 }
                            .maxByOrNull { it.second }?.first
                    }
                } else null
            } else null

            val matchCollinear = if (matchExact == null && matchPullback == null) {
                if (seg.horizontal) {
                    denah.dinding
                        .filter { old ->
                            val oldHoriz = abs(old.y1 - old.y2) < 1e-6
                            oldHoriz && abs(old.y1 - seg.y1) < 1e-6
                        }
                        .map { old ->
                            val oldMinX = min(old.x1, old.x2)
                            val oldMaxX = max(old.x1, old.x2)
                            val overlap = max(0.0, min(seg.x2, oldMaxX) - max(seg.x1, oldMinX))
                            old to overlap
                        }
                        .filter { it.second > 1e-6 }
                        .maxByOrNull { it.second }?.first
                } else {
                    denah.dinding
                        .filter { old ->
                            val oldVert = abs(old.x1 - old.x2) < 1e-6
                            oldVert && abs(old.x1 - seg.x1) < 1e-6
                        }
                        .map { old ->
                            val oldMinY = min(old.y1, old.y2)
                            val oldMaxY = max(old.y1, old.y2)
                            val overlap = max(0.0, min(seg.y2, oldMaxY) - max(seg.y1, oldMinY))
                            old to overlap
                        }
                        .filter { it.second > 1e-6 }
                        .maxByOrNull { it.second }?.first
                }
            } else null

            val matchMostFrequent = if (matchExact == null && matchPullback == null && matchCollinear == null && denah.dinding.isNotEmpty()) {
                val counts = LinkedHashMap<Pair<Double, Double>, Int>()
                for (w in denah.dinding) {
                    val pair = w.tebal to w.tinggi
                    counts[pair] = (counts[pair] ?: 0) + 1
                }
                counts.maxByOrNull { it.value }?.key
            } else null

            val (tebal, tinggi) = when {
                matchExact != null -> matchExact.tebal to matchExact.tinggi
                matchPullback != null -> matchPullback.tebal to matchPullback.tinggi
                matchCollinear != null -> matchCollinear.tebal to matchCollinear.tinggi
                matchMostFrequent != null -> matchMostFrequent.first to matchMostFrequent.second
                else -> 0.15 to 3.0
            }

            DindingEntity(
                id = 0,
                denahId = denahId,
                x1 = seg.x1,
                y1 = seg.y1,
                x2 = seg.x2,
                y2 = seg.y2,
                tebal = tebal,
                tinggi = tinggi,
            )
        }

        val pintuBaru = migrasiBukaan(
            denahDinding = denah.dinding,
            bukaanLama = denah.pintu.map { BukaanDetail(it.dindingId, it.posisi, it.lebar, it.tinggi) },
            dindingBaru = segmenDindingBaru,
            ruanganLama = ro,
            ruanganBaru = rn,
            ruanganLain = lain,
        )

        val jendelaBaru = migrasiBukaan(
            denahDinding = denah.dinding,
            bukaanLama = denah.jendela.map { BukaanDetail(it.dindingId, it.posisi, it.lebar, it.tinggi) },
            dindingBaru = segmenDindingBaru,
            ruanganLama = ro,
            ruanganBaru = rn,
            ruanganLain = lain,
        )

        return HasilSinkron(
            dinding = dindingBaru,
            pintu = pintuBaru,
            jendela = jendelaBaru,
        )
    }

    private data class BukaanDetail(
        val dindingId: Long,
        val posisi: Double,
        val lebar: Double,
        val tinggi: Double,
    )

    private fun migrasiBukaan(
        denahDinding: List<DindingEntity>,
        bukaanLama: List<BukaanDetail>,
        dindingBaru: List<DataAwal.SegmenDinding>,
        ruanganLama: RuanganEntity?,
        ruanganBaru: RuanganEntity?,
        ruanganLain: List<RuanganEntity>,
    ): List<BukaanSinkron> {
        val hasil = mutableListOf<BukaanSinkron>()

        for (bukaan in bukaanLama) {
            val oldWall = denahDinding.find { it.id == bukaan.dindingId } ?: continue

            val oldPanjang = hypot(oldWall.x2 - oldWall.x1, oldWall.y2 - oldWall.y1)
            if (oldPanjang < 1e-9) continue

            val midX = oldWall.x1 + (oldWall.x2 - oldWall.x1) * (bukaan.posisi / oldPanjang)
            val midY = oldWall.y1 + (oldWall.y2 - oldWall.y1) * (bukaan.posisi / oldPanjang)

            val oldHorizontal = abs(oldWall.y1 - oldWall.y2) < 1e-6

            val (mnX, mnY) = if (ruanganLama != null && ruanganBaru != null) {
                val oldGaris = if (oldHorizontal) oldWall.y1 else oldWall.x1
                val oldMid = if (oldHorizontal) (oldWall.x1 + oldWall.x2) / 2.0 else (oldWall.y1 + oldWall.y2) / 2.0
                val sisi = sisiEksklusif(oldHorizontal, oldGaris, oldMid, ruanganLama, ruanganLain)
                if (sisi != null) {
                    if (sisi == Sisi.ATAS || sisi == Sisi.BAWAH) {
                        val nx = round2(round2(ruanganBaru.x) + (midX - round2(ruanganLama.x)))
                        val ny = if (sisi == Sisi.ATAS) round2(ruanganBaru.y) else round2(ruanganBaru.y + ruanganBaru.lebar)
                        nx to ny
                    } else {
                        val nx = if (sisi == Sisi.KIRI) round2(ruanganBaru.x) else round2(ruanganBaru.x + ruanganBaru.panjang)
                        val ny = round2(round2(ruanganBaru.y) + (midY - round2(ruanganLama.y)))
                        nx to ny
                    }
                } else {
                    midX to midY
                }
            } else {
                midX to midY
            }

            val indexDindingBaru = dindingBaru.indexOfFirst { newSeg ->
                if (newSeg.horizontal != oldHorizontal) return@indexOfFirst false
                if (newSeg.horizontal) {
                    abs(newSeg.y1 - mnY) < 1e-6 &&
                            mnX >= newSeg.x1 - 1e-6 &&
                            mnX <= newSeg.x2 + 1e-6
                } else {
                    abs(newSeg.x1 - mnX) < 1e-6 &&
                            mnY >= newSeg.y1 - 1e-6 &&
                            mnY <= newSeg.y2 + 1e-6
                }
            }

            if (indexDindingBaru < 0) continue

            val matchedSeg = dindingBaru[indexDindingBaru]
            val posisiBaru = if (matchedSeg.horizontal) {
                mnX - matchedSeg.x1
            } else {
                mnY - matchedSeg.y1
            }

            val panjangDindingBaru = matchedSeg.panjang

            if (posisiBaru - bukaan.lebar / 2.0 < -1e-6 ||
                posisiBaru + bukaan.lebar / 2.0 > panjangDindingBaru + 1e-6
            ) {
                continue
            }

            val overlap = hasil.any { existing ->
                existing.indeksDinding == indexDindingBaru &&
                        abs(existing.posisi - posisiBaru) < bukaan.lebar - 1e-6
            }
            if (overlap) continue

            hasil.add(
                BukaanSinkron(
                    indeksDinding = indexDindingBaru,
                    posisi = posisiBaru,
                    lebar = bukaan.lebar,
                    tinggi = bukaan.tinggi,
                )
            )
        }

        return hasil
    }

    fun samaDenganTersimpan(denah: DenahLengkap, hasil: HasilSinkron): Boolean {
        if (denah.pintu.size != hasil.pintu.size) return false
        if (denah.jendela.size != hasil.jendela.size) return false
        if (denah.dinding.size != hasil.dinding.size) return false

        val setSaved = denah.dinding.map { w ->
            listOf(
                round2(min(w.x1, w.x2)),
                round2(min(w.y1, w.y2)),
                round2(max(w.x1, w.x2)),
                round2(max(w.y1, w.y2)),
            )
        }.toSet()

        val setHasil = hasil.dinding.map { w ->
            listOf(
                round2(min(w.x1, w.x2)),
                round2(min(w.y1, w.y2)),
                round2(max(w.x1, w.x2)),
                round2(max(w.y1, w.y2)),
            )
        }.toSet()

        return setSaved == setHasil
    }
}
