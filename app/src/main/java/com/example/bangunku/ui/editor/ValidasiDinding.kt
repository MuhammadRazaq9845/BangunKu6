package com.example.bangunku.ui.editor

import java.math.BigDecimal
import java.math.RoundingMode

object ValidasiDinding {

    fun parseTebalMeter(teks: String): Double? {
        val cleaned = teks.trim().replace(',', '.')
        val cm = cleaned.toDoubleOrNull() ?: return null
        if (cm.isNaN() || cm < 1.0 || cm > 50.0) return null
        return BigDecimal.valueOf(cm)
            .divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP)
            .toDouble()
    }

    fun parseTinggiMeter(teks: String): Double? {
        val cleaned = teks.trim().replace(',', '.')
        val m = cleaned.toDoubleOrNull() ?: return null
        if (m.isNaN() || m < 1.0 || m > 10.0) return null
        return BigDecimal.valueOf(m)
            .setScale(2, RoundingMode.HALF_UP)
            .toDouble()
    }
}
