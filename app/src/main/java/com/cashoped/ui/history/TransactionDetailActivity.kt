package com.cashoped.ui.history

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.cashoped.CashopedApp
import com.cashoped.R
import com.cashoped.databinding.ActivityTransactionDetailBinding
import com.cashoped.model.TransactionStatus
import com.cashoped.ui.payment.PaymentActivity
import com.cashoped.ui.payment.PaymentInstructionActivity
import com.cashoped.utils.CurrencyFormatter
import com.cashoped.utils.DateFormatter
import kotlinx.coroutines.launch

class TransactionDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTransactionDetailBinding
    private val app by lazy { application as CashopedApp }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTransactionDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener { finish() }
        val txId = intent.getStringExtra(EXTRA_TX_ID).orEmpty()

        lifecycleScope.launch {
            val tx = app.database.transactionDao().getById(txId) ?: return@launch
            binding.tvDetailProduct.text = tx.productName
            binding.tvDetailTotal.text = CurrencyFormatter.formatIdr(tx.totalAmount)

            val (statusRes, colorRes) = when (tx.status) {
                TransactionStatus.SUCCESS.name -> R.string.payment_status_success to R.color.cashoped_success
                TransactionStatus.FAILED.name -> R.string.payment_status_failed to R.color.cashoped_danger
                TransactionStatus.EXPIRED.name -> R.string.payment_status_expired to R.color.cashoped_danger
                else -> R.string.payment_status_waiting to R.color.cashoped_warning
            }
            binding.tvDetailStatus.setText(statusRes)
            binding.tvDetailStatus.setTextColor(ContextCompat.getColor(this@TransactionDetailActivity, colorRes))

            binding.tvDetailMeta.text = buildString {
                append("${getString(R.string.tx_id_label)}: ${tx.id}\n")
                append("${getString(R.string.tx_date_label)}: ${DateFormatter.formatDateTime(tx.createdAt)}\n")
                append("${getString(R.string.confirm_target_label)}: ${tx.targetId}\n")
                append("${getString(R.string.tx_gateway_label)}: ${tx.paymentMethod}\n")
                append("${getString(R.string.tx_provider_label)}: ${tx.provider}\n")
                if (!tx.serialNumber.isNullOrBlank()) {
                    append("${getString(R.string.tx_sn_label)}: ${tx.serialNumber}")
                }
            }

            if (tx.status == TransactionStatus.PENDING.name) {
                binding.btnViewInstructions.visibility = View.VISIBLE
                binding.btnViewInstructions.setOnClickListener {
                    startActivity(
                        Intent(this@TransactionDetailActivity, PaymentInstructionActivity::class.java)
                            .putExtra(PaymentInstructionActivity.EXTRA_TX_ID, tx.id)
                    )
                }
            }

            if (tx.status == TransactionStatus.EXPIRED.name || tx.status == TransactionStatus.FAILED.name) {
                binding.btnPayAgain.visibility = View.VISIBLE
                binding.btnPayAgain.setOnClickListener {
                    startActivity(
                        Intent(this@TransactionDetailActivity, PaymentActivity::class.java)
                            .putExtra(PaymentActivity.EXTRA_PRODUCT_NAME, tx.productName)
                            .putExtra(PaymentActivity.EXTRA_TARGET_ID, tx.targetId)
                            .putExtra(PaymentActivity.EXTRA_AMOUNT, tx.amount)
                    )
                }
            }
        }
    }

    companion object {
        const val EXTRA_TX_ID = "extra_tx_id"
    }
}
