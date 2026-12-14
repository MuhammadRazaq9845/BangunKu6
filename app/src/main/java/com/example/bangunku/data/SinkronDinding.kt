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

    private fun round2(v: Double): Double =
        BigDecimal.valueOf(v).setScale(2, RoundingMode.HALF_UP).toDouble()

    fun hitung(denah: DenahLengkap): HasilSinkron {
        val persegiList = denah.ruangan.map { DataAwal.Persegi(it.x, it.y, it.panjang, it.lebar) }
        val segmenDindingBaru = DataAwal.bentukDinding(persegiList)
        val denahId = denah.denah.id

        val dindingBaru = segmenDindingBaru.map { seg ->
            val matchExact = denah.dinding.find { old ->
                abs(min(old.x1, old.x2) - seg.x1) < 1e-6 &&
                        abs(min(old.y1, old.y2) - seg.y1) < 1e-6 &&
                        abs(max(old.x1, old.x2) - seg.x2) < 1e-6 &&
                        abs(max(old.y1, old.y2) - seg.y2) < 1e-6
            }

            val matchCollinear = if (matchExact == null) {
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

            val matchMostFrequent = if (matchExact == null && matchCollinear == null && denah.dinding.isNotEmpty()) {
                val counts = LinkedHashMap<Pair<Double, Double>, Int>()
                for (w in denah.dinding) {
                    val pair = w.tebal to w.tinggi
                    counts[pair] = (counts[pair] ?: 0) + 1
                }
                counts.maxByOrNull { it.value }?.key
            } else null

            val (tebal, tinggi) = when {
                matchExact != null -> matchExact.tebal to matchExact.tinggi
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
        )

        val jendelaBaru = migrasiBukaan(
            denahDinding = denah.dinding,
            bukaanLama = denah.jendela.map { BukaanDetail(it.dindingId, it.posisi, it.lebar, it.tinggi) },
            dindingBaru = segmenDindingBaru,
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
    ): List<BukaanSinkron> {
        val hasil = mutableListOf<BukaanSinkron>()

        for (bukaan in bukaanLama) {
            val oldWall = denahDinding.find { it.id == bukaan.dindingId } ?: continue

            val oldPanjang = hypot(oldWall.x2 - oldWall.x1, oldWall.y2 - oldWall.y1)
            if (oldPanjang < 1e-9) continue

            val midX = oldWall.x1 + (oldWall.x2 - oldWall.x1) * (bukaan.posisi / oldPanjang)
            val midY = oldWall.y1 + (oldWall.y2 - oldWall.y1) * (bukaan.posisi / oldPanjang)

            val oldHorizontal = abs(oldWall.y1 - oldWall.y2) < 1e-6

            val indexDindingBaru = dindingBaru.indexOfFirst { newSeg ->
                if (newSeg.horizontal != oldHorizontal) return@indexOfFirst false
                if (newSeg.horizontal) {
                    abs(newSeg.y1 - midY) < 1e-6 &&
                            midX >= newSeg.x1 - 1e-6 &&
                            midX <= newSeg.x2 + 1e-6
                } else {
                    abs(newSeg.x1 - midX) < 1e-6 &&
                            midY >= newSeg.y1 - 1e-6 &&
                            midY <= newSeg.y2 + 1e-6
                }
            }

            if (indexDindingBaru < 0) continue

            val matchedSeg = dindingBaru[indexDindingBaru]
            val posisiBaru = if (matchedSeg.horizontal) {
                midX - matchedSeg.x1
            } else {
                midY - matchedSeg.y1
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
