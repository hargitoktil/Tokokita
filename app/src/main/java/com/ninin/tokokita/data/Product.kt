package com.ninin.tokokita.data

/** Kategori produk UMKM. */
enum class Category(val label: String) {
    ALL("Semua"),
    FOOD("Makanan"),
    DRINK("Minuman"),
    CRAFT("Kerajinan"),
    FASHION("Fashion")
}

/**
 * Model produk. Gambar produk diwakili emoji + warna latar
 * agar aplikasi ringan dan tidak butuh koneksi internet.
 */
data class Product(
    val id: Int,
    val name: String,
    val price: Long,
    val category: Category,
    val seller: String,
    val sellerPhone: String,
    val city: String,
    val rating: Double,
    val stock: Int,
    val emoji: String,
    val colorHex: String,
    val description: String
)

/** Satu baris di keranjang belanja. */
data class CartItem(val product: Product, val quantity: Int) {
    val lineTotal: Long get() = product.price * quantity
}
