package com.ninin.tokokita

import com.ninin.tokokita.data.Category
import com.ninin.tokokita.data.ProductRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Unit test untuk pencarian dan filter katalog. */
class ProductRepositoryTest {

    @Test
    fun tanpaFilter_semuaProduk() {
        assertEquals(10, ProductRepository.filter("", Category.ALL).size)
    }

    @Test
    fun filterKategori_hanyaMinuman() {
        val result = ProductRepository.filter("", Category.DRINK)
        assertEquals(3, result.size)
        assertTrue(result.all { it.category == Category.DRINK })
    }

    @Test
    fun cari_tidakPekaHurufBesarKecil() {
        val result = ProductRepository.filter("KOPI", Category.ALL)
        assertEquals(listOf("Kopi Gayo Arabika"), result.map { it.name })
    }

    @Test
    fun cariBerdasarkanKota() {
        val result = ProductRepository.filter("bantul", Category.ALL)
        assertEquals(setOf(5, 8), result.map { it.id }.toSet())
    }

    @Test
    fun cariDanKategori_digabung() {
        val result = ProductRepository.filter("solo", Category.FASHION)
        assertEquals(listOf(9), result.map { it.id })
    }

    @Test
    fun kataKunciTidakAda_hasilKosong() {
        assertTrue(ProductRepository.filter("laptop", Category.ALL).isEmpty())
    }

    @Test
    fun getById_tidakDitemukan() {
        assertNull(ProductRepository.getById(-1))
    }
}
