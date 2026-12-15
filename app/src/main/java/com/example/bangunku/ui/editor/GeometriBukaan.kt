package com.example.bangunku.ui.editor

import com.example.bangunku.data.DindingEntity
import com.example.bangunku.data.JendelaEntity
import com.example.bangunku.data.PintuEntity
import kotlin.math.abs
import kotlin.math.hypot

object GeometriBukaan {

    fun titikBukaan(dinding: DindingEntity, posisi: Double): Pair<Double, Double> {
        val dx = dinding.x2 - dinding.x1
        val dy = dinding.y2 - dinding.y1
        val len = hypot(dx, dy)
        if (len == 0.0) {
            return Pair(dinding.x1, dinding.y1)
        }
        val ux = dx / len
        val uy = dy / len
        return Pair(dinding.x1 + ux * posisi, dinding.y1 + uy * posisi)
    }

    fun segmenBukaan(
        dinding: DindingEntity,
        posisi: Double,
        lebar: Double,
    ): Pair<Pair<Double, Double>, Pair<Double, Double>> {
        val start = titikBukaan(dinding, posisi - lebar / 2)
        val end = titikBukaan(dinding, posisi + lebar / 2)
        return Pair(start, end)
    }

    private fun jarakPointKeSegmen(
        px: Double,
        py: Double,
        ax: Double,
        ay: Double,
        bx: Double,
        by: Double,
    ): Double {
        val vx = bx - ax
        val vy = by - ay
        val wx = px - ax
        val wy = py - ay
        val c1 = wx * vx + wy * vy
        val c2 = vx * vx + vy * vy
        if (c2 <= 0.0) {
            return hypot(px - ax, py - ay)
        }
        if (c1 <= 0.0) {
            return hypot(px - ax, py - ay)
        }
        if (c1 >= c2) {
            return hypot(px - bx, py - by)
        }
        val t = c1 / c2
        val projX = ax + t * vx
        val projY = ay + t * vy
        return hypot(px - projX, py - projY)
    }

    fun cariBukaanTerdekat(
        x: Double,
        y: Double,
        dinding: List<DindingEntity>,
        pintu: List<PintuEntity>,
        jendela: List<JendelaEntity>,
        toleransiMeter: Double,
    ): BukaanTerpilih? {
        val dindingMap = dinding.associateBy { it.id }

        var terdekat: BukaanTerpilih? = null
        var jarakTerkecil = Double.MAX_VALUE

        fun consider(jenis: JenisBukaan, id: Long, dist: Double) {
            if (dist <= toleransiMeter) {
                if (dist < jarakTerkecil - 1e-9) {
                    jarakTerkecil = dist
                    terdekat = BukaanTerpilih(jenis, id)
                } else if (abs(dist - jarakTerkecil) <= 1e-9) {
                    if (jenis == JenisBukaan.PINTU && terdekat?.jenis == JenisBukaan.JENDELA) {
                        terdekat = BukaanTerpilih(jenis, id)
                    }
                }
            }
        }

        for (p in pintu) {
            val d = dindingMap[p.dindingId] ?: continue
            val dx = d.x2 - d.x1
            val dy = d.y2 - d.y1
            if (dx * dx + dy * dy == 0.0) continue
            val (start, end) = segmenBukaan(d, p.posisi, p.lebar)
            val dist = jarakPointKeSegmen(x, y, start.first, start.second, end.first, end.second)
            consider(JenisBukaan.PINTU, p.id, dist)
        }

        for (j in jendela) {
            val d = dindingMap[j.dindingId] ?: continue
            val dx = d.x2 - d.x1
            val dy = d.y2 - d.y1
            if (dx * dx + dy * dy == 0.0) continue
            val (start, end) = segmenBukaan(d, j.posisi, j.lebar)
            val dist = jarakPointKeSegmen(x, y, start.first, start.second, end.first, end.second)
            consider(JenisBukaan.JENDELA, j.id, dist)
        }

        return terdekat
    }
}
