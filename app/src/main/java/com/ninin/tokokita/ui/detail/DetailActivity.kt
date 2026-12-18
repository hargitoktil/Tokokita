package com.ninin.tokokita.ui.detail

import android.animation.ObjectAnimator
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.HapticFeedbackConstants
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import com.google.android.material.snackbar.Snackbar
import com.ninin.tokokita.R
import com.ninin.tokokita.data.CartStore
import com.ninin.tokokita.data.Product
import com.ninin.tokokita.data.ProductRepository
import com.ninin.tokokita.databinding.ActivityDetailBinding
import com.ninin.tokokita.ui.cart.CartActivity
import com.ninin.tokokita.util.AppLog
import com.ninin.tokokita.util.PriceFormatter

/**
 * Activity 2 – Detail produk.
 * - Menerima data lewat Intent extra (EXTRA_PRODUCT_ID)
 * - Mengembalikan hasil ke MainActivity (setResult)
 * - Implicit intent: bagikan produk (ACTION_SEND) dan chat penjual via WhatsApp (ACTION_VIEW)
 */
class DetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailBinding
    private lateinit var product: Product
    private var quantity = 1
    private var totalAdded = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val productId = intent.getIntExtra(EXTRA_PRODUCT_ID, -1)
        val found = ProductRepository.getById(productId)
        if (found == null) {
            // Jalur error yang dicatat ke Logcat untuk memudahkan debugging
            AppLog.e(TAG, "Produk dengan id=$productId tidak ditemukan")
            Toast.makeText(this, R.string.product_not_found, Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        product = found
        quantity = savedInstanceState?.getInt(STATE_QTY, 1) ?: 1
        totalAdded = savedInstanceState?.getInt(STATE_ADDED, 0) ?: 0

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = ""

        bindProduct()
        setupActions()
        AppLog.d(TAG, "Menampilkan detail: ${product.name}")
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(STATE_QTY, quantity)
        outState.putInt(STATE_ADDED, totalAdded)
    }

    private fun bindProduct() = with(binding) {
        ViewCompat.setTransitionName(header, "product_${product.id}")
        header.backgroundTintList = ColorStateList.valueOf(Color.parseColor(product.colorHex))
        tvBigEmoji.text = product.emoji
        tvName.text = product.name
        tvPrice.text = PriceFormatter.toRupiah(product.price)
        chipRating.text = getString(R.string.rating_format, product.rating)
        chipStock.text = getString(R.string.stock_format, product.stock)
        chipCategory.text = product.category.label
        tvSeller.text = product.seller
        tvCity.text = getString(R.string.city_format, product.city)
        tvDescription.text = product.description
        updateQuantityViews()
    }

    private fun setupActions() = with(binding) {
        btnPlus.setOnClickListener {
            if (quantity < product.stock) {
                quantity++
                updateQuantityViews()
            } else {
                shake(tvQty)
                Toast.makeText(this@DetailActivity, R.string.max_stock, Toast.LENGTH_SHORT).show()
            }
        }
        btnMinus.setOnClickListener {
            if (quantity > 1) {
                quantity--
                updateQuantityViews()
            } else {
                shake(tvQty)
            }
        }
        btnAddToCart.setOnClickListener { addToCart(it) }
        btnShare.setOnClickListener { shareProduct() }
        btnChat.setOnClickListener { chatSeller() }
    }

    private fun updateQuantityViews() {
        binding.tvQty.text = quantity.toString()
        binding.btnMinus.isEnabled = quantity > 1
        binding.tvSubtotal.text = getString(
            R.string.subtotal_format, PriceFormatter.toRupiah(product.price * quantity)
        )
    }

    private fun addToCart(button: View) {
        CartStore.cart.add(product, quantity)
        totalAdded += quantity
        AppLog.i(TAG, "Tambah ke keranjang: $quantity x ${product.name} (total di sesi ini $totalAdded)")

        // Umpan balik yang menyenangkan: getar halus + animasi "pop"
        button.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
        button.animate().scaleX(1.08f).scaleY(1.08f).setDuration(120).withEndAction {
            button.animate().scaleX(1f).scaleY(1f).setDuration(120).start()
        }.start()

        // Kirim hasil kembali ke MainActivity
        setResult(RESULT_OK, Intent().apply {
            putExtra(EXTRA_ADDED_QTY, totalAdded)
            putExtra(EXTRA_PRODUCT_NAME, product.name)
        })

        Snackbar.make(binding.root, getString(R.string.added_to_cart_msg, quantity, product.name), Snackbar.LENGTH_LONG)
            .setAnchorView(binding.bottomBar)
            .setAction(R.string.view_cart) {
                startActivity(Intent(this, CartActivity::class.java))
            }
            .show()
    }

    /** Implicit intent: biarkan pengguna memilih aplikasi untuk membagikan produk. */
    private fun shareProduct() {
        val text = getString(
            R.string.share_product_text,
            product.name, PriceFormatter.toRupiah(product.price), product.seller, product.city
        )
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, product.name)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        startActivity(Intent.createChooser(send, getString(R.string.share_via)))
    }

    /** Implicit intent: buka WhatsApp (atau browser) untuk chat dengan penjual. */
    private fun chatSeller() {
        val message = getString(R.string.chat_template, product.name)
        val uri = Uri.parse("https://wa.me/${product.sellerPhone}?text=${Uri.encode(message)}")
        try {
            startActivity(Intent(Intent.ACTION_VIEW, uri))
        } catch (e: ActivityNotFoundException) {
            AppLog.e(TAG, "Tidak ada aplikasi untuk membuka $uri", e)
            Toast.makeText(this, R.string.no_app_found, Toast.LENGTH_SHORT).show()
        }
    }

    private fun shake(view: View) {
        ObjectAnimator.ofFloat(view, View.TRANSLATION_X, 0f, 12f, -12f, 8f, -8f, 0f)
            .setDuration(300)
            .start()
    }

    override fun onSupportNavigateUp(): Boolean {
        supportFinishAfterTransition()
        return true
    }

    companion object {
        private const val TAG = "Detail"
        private const val STATE_QTY = "state_qty"
        private const val STATE_ADDED = "state_added"

        const val EXTRA_PRODUCT_ID = "com.ninin.tokokita.EXTRA_PRODUCT_ID"
        const val EXTRA_ADDED_QTY = "com.ninin.tokokita.EXTRA_ADDED_QTY"
        const val EXTRA_PRODUCT_NAME = "com.ninin.tokokita.EXTRA_PRODUCT_NAME"

        fun newIntent(context: Context, productId: Int): Intent =
            Intent(context, DetailActivity::class.java).putExtra(EXTRA_PRODUCT_ID, productId)
    }
}
