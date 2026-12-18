package com.ninin.tokokita

import com.ninin.tokokita.util.PriceFormatter
import org.junit.Assert.assertEquals
import org.junit.Test

/** Unit test untuk format Rupiah. */
class PriceFormatterTest {

    @Test
    fun formatNol() = assertEquals("Rp 0", PriceFormatter.toRupiah(0))

    @Test
    fun formatRatusan_tanpaTitik() = assertEquals("Rp 500", PriceFormatter.toRupiah(500))

    @Test
    fun formatRibuan() = assertEquals("Rp 15.000", PriceFormatter.toRupiah(15_000))

    @Test
    fun formatJutaan() = assertEquals("Rp 1.250.000", PriceFormatter.toRupiah(1_250_000))

    @Test
    fun formatNegatif() = assertEquals("-Rp 10.000", PriceFormatter.toRupiah(-10_000))
}
