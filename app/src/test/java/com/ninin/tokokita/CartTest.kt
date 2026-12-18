package com.ninin.tokokita

import com.ninin.tokokita.data.Cart
import com.ninin.tokokita.data.ProductRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** Unit test untuk logika bisnis keranjang belanja. */
class CartTest {

    private lateinit var cart: Cart
    private val keripik = ProductRepository.getById(1)!!   // Rp15.000, stok 120
    private val kopi = ProductRepository.getById(4)!!      // Rp85.000, stok 45
    private val tenun = ProductRepository.getById(10)!!   // Rp350.000, stok 5

    @Before
    fun setUp() {
        cart = Cart()
    }

    @Test
    fun keranjangBaru_kosongDanTanpaOngkir() {
        assertTrue(cart.isEmpty())
        assertEquals(0L, cart.total)
        assertEquals(0L, cart.shippingCost)
    }

    @Test
    fun tambahProdukSama_jumlahDigabung() {
        cart.add(keripik, 2)
        cart.add(keripik, 3)
        assertEquals(1, cart.items.size)
        assertEquals(5, cart.totalQuantity)
        assertEquals(75_000L, cart.subtotal)
    }

    @Test
    fun belanjaDiBawah100rb_kenaOngkir() {
        cart.add(keripik, 2) // 30.000
        assertEquals(Cart.SHIPPING_FEE, cart.shippingCost)
        assertEquals(40_000L, cart.total)
    }

    @Test
    fun belanjaMinimal100rb_gratisOngkir() {
        cart.add(keripik, 1) // 15.000
        cart.add(kopi, 1)    // 85.000 -> subtotal tepat 100.000
        assertEquals(0L, cart.shippingCost)
        assertEquals(100_000L, cart.total)
    }

    @Test
    fun jumlahTidakMelebihiStok() {
        val finalQty = cart.add(tenun, 10)
        assertEquals(tenun.stock, finalQty)
        cart.updateQuantity(tenun.id, 99)
        assertEquals(tenun.stock, cart.items.first().quantity)
    }

    @Test
    fun updateJumlahNol_menghapusItem() {
        cart.add(kopi, 2)
        cart.updateQuantity(kopi.id, 0)
        assertTrue(cart.isEmpty())
    }

    @Test
    fun hapusLaluUndo_kembaliKePosisiSemula() {
        cart.add(keripik, 1)
        cart.add(kopi, 1)
        cart.add(tenun, 1)
        val removed = cart.remove(kopi.id)!!
        assertEquals(1, removed.first)
        assertEquals(2, cart.items.size)

        cart.restore(removed.first, removed.second)
        assertEquals(listOf(1, 4, 10), cart.items.map { it.product.id })
    }

    @Test
    fun hapusProdukYangTidakAda_null() {
        assertNull(cart.remove(999))
    }

    @Test(expected = IllegalArgumentException::class)
    fun tambahJumlahNol_ditolak() {
        cart.add(keripik, 0)
    }
}
