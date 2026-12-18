package com.ninin.tokokita.ui.main

import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.ViewCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.ninin.tokokita.R
import com.ninin.tokokita.data.Product
import com.ninin.tokokita.databinding.ItemProductBinding
import com.ninin.tokokita.util.PriceFormatter

/**
 * Adapter RecyclerView dengan ListAdapter + DiffUtil:
 * hanya item yang berubah yang digambar ulang, dan perubahan dianimasikan otomatis.
 */
class ProductAdapter(
    private val onClick: (product: Product, sharedView: View) -> Unit
) : ListAdapter<Product, ProductAdapter.ViewHolder>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemProductBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) = holder.bind(getItem(position))

    inner class ViewHolder(private val binding: ItemProductBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(product: Product) = with(binding) {
            val context = root.context
            tvEmoji.text = product.emoji
            emojiContainer.backgroundTintList =
                ColorStateList.valueOf(Color.parseColor(product.colorHex))
            tvName.text = product.name
            tvPrice.text = PriceFormatter.toRupiah(product.price)
            tvSeller.text = context.getString(R.string.seller_city, product.seller, product.city)
            tvRating.text = context.getString(R.string.rating_format, product.rating)
            root.contentDescription = product.name

            // Nama transisi unik untuk shared element transition ke DetailActivity
            ViewCompat.setTransitionName(emojiContainer, "product_${product.id}")
            root.setOnClickListener { onClick(product, emojiContainer) }
        }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<Product>() {
            override fun areItemsTheSame(old: Product, new: Product) = old.id == new.id
            override fun areContentsTheSame(old: Product, new: Product) = old == new
        }
    }
}
