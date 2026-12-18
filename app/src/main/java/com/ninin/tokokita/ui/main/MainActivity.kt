package com.ninin.tokokita.ui.main

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.app.ActivityOptionsCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.GridLayoutManager
import com.google.android.material.chip.Chip
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.ninin.tokokita.R
import com.ninin.tokokita.data.CartStore
import com.ninin.tokokita.data.Category
import com.ninin.tokokita.data.Product
import com.ninin.tokokita.databinding.ActivityMainBinding
import com.ninin.tokokita.ui.cart.CartActivity
import com.ninin.tokokita.ui.detail.DetailActivity
import com.ninin.tokokita.util.AppLog

/**
 * Activity 1 – Katalog produk UMKM.
 * Fitur: splash screen, pencarian, filter kategori (Chip), grid produk,
 * shared element transition ke detail, dan menerima hasil dari DetailActivity
 * menggunakan Activity Result API.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: CatalogViewModel by viewModels()
    private lateinit var adapter: ProductAdapter

    /** Menerima hasil (jumlah produk yang ditambahkan) dari DetailActivity. */
    private val detailLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            updateCartButton()
            if (result.resultCode == RESULT_OK) {
                val qty = result.data?.getIntExtra(DetailActivity.EXTRA_ADDED_QTY, 0) ?: 0
                val name = result.data?.getStringExtra(DetailActivity.EXTRA_PRODUCT_NAME).orEmpty()
                AppLog.d(TAG, "Hasil dari Detail: $qty x $name")
                if (qty > 0) {
                    Snackbar.make(binding.root, getString(R.string.added_to_cart_msg, qty, name), Snackbar.LENGTH_LONG)
                        .setAction(R.string.view_cart) { openCart() }
                        .setAnchorView(binding.fabCart)
                        .show()
                }
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen() // harus dipanggil sebelum super.onCreate()
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)

        setupRecyclerView()
        setupSearch()
        setupCategoryChips()

        viewModel.products.observe(this) { list ->
            adapter.submitList(list) { binding.rvProducts.scheduleLayoutAnimation() }
            binding.rvProducts.isVisible = list.isNotEmpty()
            binding.emptyState.isVisible = list.isEmpty()
            binding.tvResultCount.text = getString(R.string.result_count, list.size)
        }

        binding.fabCart.setOnClickListener { openCart() }
        binding.btnResetFilter.setOnClickListener {
            binding.etSearch.setText("")
            (binding.chipGroup.getChildAt(0) as? Chip)?.isChecked = true
        }
    }

    override fun onResume() {
        super.onResume()
        updateCartButton()
    }

    private fun setupRecyclerView() {
        adapter = ProductAdapter { product, sharedView -> openDetail(product, sharedView) }
        binding.rvProducts.layoutManager =
            GridLayoutManager(this, resources.getInteger(R.integer.grid_span))
        binding.rvProducts.adapter = adapter

        // Kecilkan FAB saat daftar di-scroll ke bawah, besarkan saat ke atas
        binding.rvProducts.addOnScrollListener(object : androidx.recyclerview.widget.RecyclerView.OnScrollListener() {
            override fun onScrolled(rv: androidx.recyclerview.widget.RecyclerView, dx: Int, dy: Int) {
                if (dy > 8) binding.fabCart.shrink() else if (dy < -8) binding.fabCart.extend()
            }
        })
    }

    private fun setupSearch() {
        binding.etSearch.doAfterTextChanged { text ->
            viewModel.setQuery(text?.toString().orEmpty())
        }
    }

    private fun setupCategoryChips() {
        Category.entries.forEach { category ->
            val chip = Chip(this, null, com.google.android.material.R.attr.chipStyle).apply {
                id = View.generateViewId()
                text = category.label
                tag = category
                isCheckable = true
                isCheckedIconVisible = false
                isChecked = category == viewModel.category
            }
            binding.chipGroup.addView(chip)
        }
        binding.chipGroup.setOnCheckedStateChangeListener { group, checkedIds ->
            val chip = checkedIds.firstOrNull()?.let { group.findViewById<Chip>(it) } ?: return@setOnCheckedStateChangeListener
            val category = chip.tag as Category
            AppLog.d(TAG, "Kategori dipilih: ${category.label}")
            viewModel.setCategory(category)
        }
    }

    /** Explicit intent + shared element transition ke DetailActivity. */
    private fun openDetail(product: Product, sharedView: View) {
        AppLog.d(TAG, "Buka detail produk id=${product.id}")
        val intent = DetailActivity.newIntent(this, product.id)
        val options = ActivityOptionsCompat.makeSceneTransitionAnimation(
            this, sharedView, "product_${product.id}"
        )
        detailLauncher.launch(intent, options)
    }

    private fun openCart() {
        startActivity(Intent(this, CartActivity::class.java))
    }

    private fun updateCartButton() {
        val count = CartStore.cart.totalQuantity
        binding.fabCart.text = if (count > 0) getString(R.string.cart_with_count, count)
        else getString(R.string.cart)
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean = when (item.itemId) {
        R.id.action_theme -> {
            val dark = AppCompatDelegate.getDefaultNightMode() == AppCompatDelegate.MODE_NIGHT_YES
            AppCompatDelegate.setDefaultNightMode(
                if (dark) AppCompatDelegate.MODE_NIGHT_NO else AppCompatDelegate.MODE_NIGHT_YES
            )
            true
        }
        R.id.action_about -> {
            MaterialAlertDialogBuilder(this)
                .setTitle(R.string.about_title)
                .setMessage(R.string.about_message)
                .setPositiveButton(android.R.string.ok, null)
                .show()
            true
        }
        else -> super.onOptionsItemSelected(item)
    }

    companion object {
        private const val TAG = "Main"
    }
}
