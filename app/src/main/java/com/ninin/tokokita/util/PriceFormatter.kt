package com.ninin.tokokita.util

/**
 * Format angka ke Rupiah, contoh: 25000 -> "Rp 25.000".
 * Ditulis manual (tanpa Locale) agar hasilnya konsisten di semua perangkat
 * dan mudah diuji dengan unit test.
 */
object PriceFormatter {

    fun toRupiah(amount: Long): String {
        val negative = amount < 0
        val digits = kotlin.math.abs(amount).toString()
        val grouped = StringBuilder()
        digits.reversed().forEachIndexed { index, c ->
            if (index > 0 && index % 3 == 0) grouped.append('.')
            grouped.append(c)
        }
        val body = grouped.reverse().toString()
        return if (negative) "-Rp $body" else "Rp $body"
    }
}
