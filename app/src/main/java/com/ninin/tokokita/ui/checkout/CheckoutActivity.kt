package com.ninin.tokokita.ui.checkout

import android.animation.ObjectAnimator
import android.os.Bundle
import android.view.View
import android.widget.RadioButton
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import com.ninin.tokokita.R
import com.ninin.tokokita.data.CartStore
import com.ninin.tokokita.databinding.ActivityCheckoutBinding
import com.ninin.tokokita.ui.success.SuccessActivity
import com.ninin.tokokita.util.AppLog
import com.ninin.tokokita.util.CheckoutField
import com.ninin.tokokita.util.CheckoutValidator
import com.ninin.tokokita.util.PriceFormatter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Activity 4 – Checkout.
 * Form data pengiriman dengan validasi (TextInputLayout error),
 * pilihan metode pembayaran, lalu explicit intent ke SuccessActivity.
 */
class CheckoutActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCheckoutBinding
    private val cart = CartStore.cart

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCheckoutBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        if (cart.isEmpty()) {
            AppLog.w(TAG, "Checkout dibuka dengan keranjang kosong, ditutup.")
            finish()
            return
        }

        binding.tvOrderSummary.text = getString(
            R.string.order_summary, cart.totalQuantity, PriceFormatter.toRupiah(cart.subtotal),
            if (cart.shippingCost == 0L) getString(R.string.free) else PriceFormatter.toRupiah(cart.shippingCost)
        )
        binding.tvTotal.text = PriceFormatter.toRupiah(cart.total)

        // Hapus pesan error segera setelah pengguna memperbaiki isian
        binding.etName.doAfterTextChanged { binding.tilName.error = null }
        binding.etPhone.doAfterTextChanged { binding.tilPhone.error = null }
        binding.etAddress.doAfterTextChanged { binding.tilAddress.error = null }
        binding.rgPayment.setOnCheckedChangeListener { _, _ -> binding.tvPaymentError.isVisible = false }

        binding.btnPay.setOnClickListener { submit() }
    }

    private fun submit() {
        with(binding) {
            val name = etName.text?.toString().orEmpty()
            val phone = etPhone.text?.toString().orEmpty()
            val address = etAddress.text?.toString().orEmpty()
            val paymentId = rgPayment.checkedRadioButtonId

            val result = CheckoutValidator.validate(name, phone, address, paymentId != View.NO_ID)
            tilName.error = result.errors[CheckoutField.NAME]
            tilPhone.error = result.errors[CheckoutField.PHONE]
            tilAddress.error = result.errors[CheckoutField.ADDRESS]
            tvPaymentError.isVisible = result.errors.containsKey(CheckoutField.PAYMENT)

            if (!result.isValid) {
                AppLog.w(TAG, "Validasi gagal: ${result.errors.keys}")
                val firstError = when (result.errors.keys.first()) {
                    CheckoutField.NAME -> tilName
                    CheckoutField.PHONE -> tilPhone
                    CheckoutField.ADDRESS -> tilAddress
                    CheckoutField.PAYMENT -> rgPayment
                }
                firstError.requestFocus()
                ObjectAnimator.ofFloat(firstError, View.TRANSLATION_X, 0f, 16f, -16f, 10f, -10f, 0f)
                    .setDuration(350).start()
                return
            }

            val payment = findViewById<RadioButton>(paymentId).text.toString()
            val orderId = "TK-" + SimpleDateFormat("yyMMddHHmmss", Locale.US).format(Date())
            val total = cart.total
            AppLog.i(TAG, "Pesanan $orderId dibuat: total=$total, bayar=$payment")

            cart.clear()
            startActivity(SuccessActivity.newIntent(this@CheckoutActivity, orderId, name.trim(), total, payment))
            finish()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    companion object {
        private const val TAG = "Checkout"
    }
}
