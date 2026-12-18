package com.ninin.tokokita.ui.cart

import android.content.Intent
import android.os.Bundle
import android.view.HapticFeedbackConstants
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.snackbar.Snackbar
import com.ninin.tokokita.R
import com.ninin.tokokita.data.Cart
import com.ninin.tokokita.data.CartItem
import com.ninin.tokokita.data.CartStore
import com.ninin.tokokita.databinding.ActivityCartBinding
import com.ninin.tokokita.ui.checkout.CheckoutActivity
import com.ninin.tokokita.util.AppLog
import com.ninin.tokokita.util.PriceFormatter

/**
 * Activity 3 – Keranjang belanja.
 * Interaksi: tombol +/-, geser (swipe) untuk menghapus dengan Undo,
 * progress menuju gratis ongkir, dan tampilan kosong (empty state).
 */
class CartActivity : AppCompatActivity(), CartAdapter.Listener {

    private lateinit var binding: ActivityCartBinding
    private val cart = CartStore.cart
    private val adapter = CartAdapter(this)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCartBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        binding.rvCart.layoutManager = LinearLayoutManager(this)
        binding.rvCart.adapter = adapter
        attachSwipeToDelete()

        binding.btnCheckout.setOnClickListener {
            startActivity(Intent(this, CheckoutActivity::class.java))
        }
        binding.btnShopNow.setOnClickListener { finish() }
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    private fun attachSwipeToDelete() {
        val callback = object : ItemTouchHelper.SimpleCallback(
            0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT
        ) {
            override fun onMove(
                rv: RecyclerView, vh: RecyclerView.ViewHolder, target: RecyclerView.ViewHolder
            ) = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.bindingAdapterPosition
                if (position == RecyclerView.NO_POSITION) return
                deleteItem(adapter.currentList[position])
            }
        }
        ItemTouchHelper(callback).attachToRecyclerView(binding.rvCart)
    }

    override fun onIncrease(item: CartItem) {
        if (item.quantity >= item.product.stock) {
            Toast.makeText(this, R.string.max_stock, Toast.LENGTH_SHORT).show()
            return
        }
        cart.updateQuantity(item.product.id, item.quantity + 1)
        refresh()
    }

    override fun onDecrease(item: CartItem) {
        if (item.quantity <= 1) deleteItem(item)
        else {
            cart.updateQuantity(item.product.id, item.quantity - 1)
            refresh()
        }
    }

    private fun deleteItem(item: CartItem) {
        val removed = cart.remove(item.product.id) ?: return
        AppLog.d(TAG, "Hapus ${item.product.name} dari posisi ${removed.first}")
        // Catatan debugging: versi awal hanya memanggil notifyItemRemoved() sehingga
        // total harga tidak ikut berubah. Diperbaiki dengan selalu memanggil refresh().
        refresh()
        binding.rvCart.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
        Snackbar.make(binding.root, getString(R.string.item_removed, item.product.name), Snackbar.LENGTH_LONG)
            .apply { if (binding.summaryCard.isVisible) setAnchorView(binding.summaryCard) }
            .setAction(R.string.undo) {
                cart.restore(removed.first, removed.second)
                refresh()
            }
            .show()
    }

    private fun refresh() = with(binding) {
        val items = cart.items
        adapter.submitList(items)
        val empty = items.isEmpty()
        rvCart.isVisible = !empty
        summaryCard.isVisible = !empty
        emptyState.isVisible = empty

        tvSubtotal.text = PriceFormatter.toRupiah(cart.subtotal)
        tvShipping.text = if (cart.shippingCost == 0L) getString(R.string.free)
        else PriceFormatter.toRupiah(cart.shippingCost)
        tvTotal.text = PriceFormatter.toRupiah(cart.total)
        supportActionBar?.subtitle = getString(R.string.items_count, cart.totalQuantity)

        // Progress menuju gratis ongkir (gamifikasi kecil yang menyenangkan)
        val remaining = Cart.FREE_SHIPPING_THRESHOLD - cart.subtotal
        val progress = ((cart.subtotal * 100) / Cart.FREE_SHIPPING_THRESHOLD).toInt().coerceAtMost(100)
        progressShipping.setProgressCompat(progress, true)
        tvShippingHint.text = if (remaining > 0)
            getString(R.string.free_shipping_remaining, PriceFormatter.toRupiah(remaining))
        else getString(R.string.free_shipping_unlocked)
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    companion object {
        private const val TAG = "Cart"
    }
}
