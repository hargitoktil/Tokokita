package com.ninin.tokokita.data

/**
 * Logika keranjang belanja (pure Kotlin, tanpa dependensi Android)
 * sehingga seluruh aturan bisnis bisa diuji dengan unit test JVM.
 */
class Cart {

    private val _items = mutableListOf<CartItem>()
    val items: List<CartItem> get() = _items.toList()

    val totalQuantity: Int get() = _items.sumOf { it.quantity }
    val subtotal: Long get() = _items.sumOf { it.lineTotal }

    /** Gratis ongkir untuk belanja >= Rp100.000. */
    val shippingCost: Long
        get() = when {
            _items.isEmpty() -> 0L
            subtotal >= FREE_SHIPPING_THRESHOLD -> 0L
            else -> SHIPPING_FEE
        }

    val total: Long get() = subtotal + shippingCost

    fun isEmpty() = _items.isEmpty()

    /** Menambah produk. Jumlah dibatasi oleh stok. Mengembalikan jumlah akhir di keranjang. */
    fun add(product: Product, quantity: Int = 1): Int {
        require(quantity > 0) { "Jumlah harus lebih dari 0" }
        val index = _items.indexOfFirst { it.product.id == product.id }
        return if (index >= 0) {
            val newQty = (_items[index].quantity + quantity).coerceAtMost(product.stock)
            _items[index] = _items[index].copy(quantity = newQty)
            newQty
        } else {
            val qty = quantity.coerceAtMost(product.stock)
            _items.add(CartItem(product, qty))
            qty
        }
    }

    /** Mengubah jumlah; jumlah <= 0 akan menghapus item. */
    fun updateQuantity(productId: Int, quantity: Int) {
        val index = _items.indexOfFirst { it.product.id == productId }
        if (index < 0) return
        if (quantity <= 0) {
            _items.removeAt(index)
        } else {
            val item = _items[index]
            _items[index] = item.copy(quantity = quantity.coerceAtMost(item.product.stock))
        }
    }

    /** Menghapus item dan mengembalikan posisinya (untuk fitur Undo). */
    fun remove(productId: Int): Pair<Int, CartItem>? {
        val index = _items.indexOfFirst { it.product.id == productId }
        if (index < 0) return null
        return index to _items.removeAt(index)
    }

    /** Mengembalikan item yang dihapus ke posisi semula (Undo). */
    fun restore(index: Int, item: CartItem) {
        _items.add(index.coerceIn(0, _items.size), item)
    }

    fun clear() = _items.clear()

    companion object {
        const val FREE_SHIPPING_THRESHOLD = 100_000L
        const val SHIPPING_FEE = 10_000L
    }
}

/** Satu instance keranjang yang dipakai bersama oleh semua Activity. */
object CartStore {
    val cart = Cart()
}
