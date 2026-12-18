package com.ninin.tokokita.ui.cart

import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.ninin.tokokita.R
import com.ninin.tokokita.data.CartItem
import com.ninin.tokokita.databinding.ItemCartBinding
import com.ninin.tokokita.util.PriceFormatter

class CartAdapter(private val listener: Listener) :
    ListAdapter<CartItem, CartAdapter.ViewHolder>(DIFF) {

    interface Listener {
        fun onIncrease(item: CartItem)
        fun onDecrease(item: CartItem)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = ViewHolder(
        ItemCartBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun onBindViewHolder(holder: ViewHolder, position: Int) = holder.bind(getItem(position))

    inner class ViewHolder(private val binding: ItemCartBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: CartItem) = with(binding) {
            val p = item.product
            tvEmoji.text = p.emoji
            emojiContainer.backgroundTintList = ColorStateList.valueOf(Color.parseColor(p.colorHex))
            tvName.text = p.name
            tvUnitPrice.text = PriceFormatter.toRupiah(p.price)
            tvLineTotal.text = PriceFormatter.toRupiah(item.lineTotal)
            tvQty.text = item.quantity.toString()
            btnPlus.isEnabled = item.quantity < p.stock
            btnPlus.contentDescription = root.context.getString(R.string.cd_increase, p.name)
            btnMinus.contentDescription = root.context.getString(R.string.cd_decrease, p.name)
            btnPlus.setOnClickListener { listener.onIncrease(item) }
            btnMinus.setOnClickListener { listener.onDecrease(item) }
        }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<CartItem>() {
            override fun areItemsTheSame(old: CartItem, new: CartItem) = old.product.id == new.product.id
            override fun areContentsTheSame(old: CartItem, new: CartItem) = old == new
        }
    }
}
