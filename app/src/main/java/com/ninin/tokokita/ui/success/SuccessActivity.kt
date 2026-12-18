package com.ninin.tokokita.ui.success

import android.content.Context
import android.content.Intent
import android.graphics.drawable.Animatable
import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import com.ninin.tokokita.R
import com.ninin.tokokita.databinding.ActivitySuccessBinding
import com.ninin.tokokita.ui.main.MainActivity
import com.ninin.tokokita.util.PriceFormatter

/**
 * Activity 5 – Pesanan berhasil.
 * Menampilkan animasi centang (AnimatedVectorDrawable), ringkasan pesanan,
 * tombol bagikan bukti (implicit intent) dan kembali ke katalog
 * (intent dengan FLAG_ACTIVITY_CLEAR_TOP agar back stack bersih).
 */
class SuccessActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySuccessBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySuccessBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val orderId = intent.getStringExtra(EXTRA_ORDER_ID).orEmpty()
        val name = intent.getStringExtra(EXTRA_NAME).orEmpty()
        val total = intent.getLongExtra(EXTRA_TOTAL, 0L)
        val payment = intent.getStringExtra(EXTRA_PAYMENT).orEmpty()

        binding.tvThanks.text = getString(R.string.thanks_name, name)
        binding.tvOrderId.text = orderId
        binding.tvTotal.text = PriceFormatter.toRupiah(total)
        binding.tvPayment.text = payment

        // Kartu ringkasan muncul dengan animasi halus
        binding.cardReceipt.alpha = 0f
        binding.cardReceipt.translationY = 60f
        binding.cardReceipt.animate().alpha(1f).translationY(0f).setStartDelay(450).setDuration(400).start()

        binding.btnShareReceipt.setOnClickListener {
            val text = getString(R.string.receipt_text, orderId, PriceFormatter.toRupiah(total), payment)
            val send = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, text)
            }
            startActivity(Intent.createChooser(send, getString(R.string.share_via)))
        }
        binding.btnContinue.setOnClickListener { backToCatalog() }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() = backToCatalog()
        })
    }

    override fun onStart() {
        super.onStart()
        (binding.ivCheck.drawable as? Animatable)?.start()
    }

    private fun backToCatalog() {
        val intent = Intent(this, MainActivity::class.java).addFlags(
            Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        )
        startActivity(intent)
        finish()
    }

    companion object {
        const val EXTRA_ORDER_ID = "com.ninin.tokokita.EXTRA_ORDER_ID"
        const val EXTRA_NAME = "com.ninin.tokokita.EXTRA_NAME"
        const val EXTRA_TOTAL = "com.ninin.tokokita.EXTRA_TOTAL"
        const val EXTRA_PAYMENT = "com.ninin.tokokita.EXTRA_PAYMENT"

        fun newIntent(context: Context, orderId: String, name: String, total: Long, payment: String) =
            Intent(context, SuccessActivity::class.java)
                .putExtra(EXTRA_ORDER_ID, orderId)
                .putExtra(EXTRA_NAME, name)
                .putExtra(EXTRA_TOTAL, total)
                .putExtra(EXTRA_PAYMENT, payment)
    }
}
