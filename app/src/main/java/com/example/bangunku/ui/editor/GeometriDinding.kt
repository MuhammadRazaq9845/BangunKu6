package com.example.bangunku.ui.editor

import com.example.bangunku.data.DindingEntity
import kotlin.math.hypot

object GeometriDinding {

    fun cariDindingTerdekat(
        x: Double,
        y: Double,
        dinding: List<DindingEntity>,
        toleransiMeter: Double,
    ): Long? {
        if (dinding.isEmpty()) return null

        var terdekatId: Long? = null
        var jarakTerkecil = Double.MAX_VALUE

        for (d in dinding) {
            val dx = d.x2 - d.x1
            val dy = d.y2 - d.y1
            val lenSq = dx * dx + dy * dy
            if (lenSq == 0.0) continue

            val t = ((x - d.x1) * dx + (y - d.y1) * dy) / lenSq
            val tClamped = t.coerceIn(0.0, 1.0)
            val projX = d.x1 + tClamped * dx
            val projY = d.y1 + tClamped * dy

            val dist = hypot(x - projX, y - projY)
            if (dist <= toleransiMeter) {
                if (dist < jarakTerkecil) {
                    jarakTerkecil = dist
                    terdekatId = d.id
                }
            }
        }

        return terdekatId
    }
}
