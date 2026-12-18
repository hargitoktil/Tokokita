package com.ninin.tokokita.data

/**
 * Sumber data katalog produk UMKM (data lokal/dummy).
 * Pada pengembangan lanjutan, kelas ini dapat diganti dengan pemanggilan REST API.
 */
object ProductRepository {

    private val products = listOf(
        Product(1, "Keripik Tempe Pedas", 15_000, Category.FOOD, "Dapur Bu Sri", "6281234500001",
            "Malang", 4.8, 120, "🥟", "#FFE0B2",
            "Keripik tempe renyah khas Malang dengan bumbu pedas daun jeruk. Netto 250 gr, tanpa pengawet."),
        Product(2, "Sambal Bawang Botol", 25_000, Category.FOOD, "Sambal Mbok Darmi", "6281234500002",
            "Solo", 4.9, 60, "🌶️", "#FFCDD2",
            "Sambal bawang homemade dengan cabai rawit pilihan. Isi 200 ml, tahan 3 bulan."),
        Product(3, "Rendang Kemasan", 65_000, Category.FOOD, "Rendang Uni Ros", "6281234500003",
            "Padang", 4.7, 30, "🍛", "#D7CCC8",
            "Rendang daging sapi asli Padang, dimasak 8 jam. Kemasan vakum 500 gr."),
        Product(4, "Kopi Gayo Arabika", 85_000, Category.DRINK, "Kopi Tani Gayo", "6281234500004",
            "Aceh", 4.9, 45, "☕", "#BCAAA4",
            "Biji kopi arabika Gayo roasting medium, 250 gr. Aroma fruity dengan aftertaste cokelat."),
        Product(5, "Wedang Uwuh", 20_000, Category.DRINK, "Herbal Imogiri", "6281234500005",
            "Bantul", 4.6, 80, "🍵", "#FFECB3",
            "Minuman rempah khas Imogiri: kayu secang, jahe, cengkih, kayu manis. Isi 10 sachet."),
        Product(6, "Teh Rosella Kering", 30_000, Category.DRINK, "Kebun Rosella", "6281234500006",
            "Bogor", 4.5, 50, "🌺", "#F8BBD0",
            "Kelopak bunga rosella kering untuk diseduh, kaya vitamin C. Netto 100 gr."),
        Product(7, "Tas Anyaman Pandan", 120_000, Category.CRAFT, "Anyaman Tasik", "6281234500007",
            "Tasikmalaya", 4.8, 15, "👜", "#C8E6C9",
            "Tas jinjing anyaman pandan buatan tangan pengrajin Tasikmalaya. Ukuran 35 x 25 cm."),
        Product(8, "Gerabah Kasongan", 75_000, Category.CRAFT, "Gerabah Pak Joyo", "6281234500008",
            "Bantul", 4.7, 20, "🏺", "#FFCCBC",
            "Vas gerabah tanah liat Kasongan dengan finishing natural. Tinggi 30 cm."),
        Product(9, "Kemeja Batik Tulis", 250_000, Category.FASHION, "Batik Laweyan", "6281234500009",
            "Solo", 4.9, 10, "👔", "#B3E5FC",
            "Kemeja batik tulis motif parang, katun primisima. Tersedia ukuran M, L, XL."),
        Product(10, "Kain Tenun Ikat", 350_000, Category.FASHION, "Tenun Sumba", "6281234500010",
            "Sumba", 5.0, 5, "🧣", "#D1C4E9",
            "Kain tenun ikat Sumba pewarna alami, ukuran 200 x 60 cm. Setiap motif unik.")
    )

    fun getAll(): List<Product> = products

    fun getById(id: Int): Product? = products.firstOrNull { it.id == id }

    /**
     * Filter katalog berdasarkan kata kunci (nama/penjual/kota) dan kategori.
     * Fungsi murni sehingga mudah diuji.
     */
    fun filter(query: String, category: Category): List<Product> {
        val q = query.trim().lowercase()
        return products.filter { p ->
            val matchCategory = category == Category.ALL || p.category == category
            val matchQuery = q.isEmpty() ||
                p.name.lowercase().contains(q) ||
                p.seller.lowercase().contains(q) ||
                p.city.lowercase().contains(q)
            matchCategory && matchQuery
        }
    }
}
