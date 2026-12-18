package com.ninin.tokokita.ui.main

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.ninin.tokokita.data.Category
import com.ninin.tokokita.data.Product
import com.ninin.tokokita.data.ProductRepository

/**
 * ViewModel (Android Jetpack / support library lifecycle).
 * Menyimpan kata kunci & kategori sehingga hasil filter tidak hilang
 * saat layar diputar (configuration change).
 */
class CatalogViewModel : ViewModel() {

    private var query: String = ""
    var category: Category = Category.ALL
        private set

    private val _products = MutableLiveData(ProductRepository.getAll())
    val products: LiveData<List<Product>> = _products

    fun setQuery(newQuery: String) {
        if (newQuery == query) return
        query = newQuery
        refresh()
    }

    fun setCategory(newCategory: Category) {
        if (newCategory == category) return
        category = newCategory
        refresh()
    }

    private fun refresh() {
        _products.value = ProductRepository.filter(query, category)
    }
}
