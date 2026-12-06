package com.cashoped.ui.payment

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.cashoped.CashopedApp
import com.cashoped.R
import com.cashoped.data.CatalogSeed
import com.cashoped.databinding.ActivityPaymentBinding
import com.cashoped.security.ScreenProtector
import com.cashoped.utils.CurrencyFormatter
import com.cashoped.utils.NetworkUtils
import kotlinx.coroutines.launch

class PaymentActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPaymentBinding
    private val app by lazy { application as CashopedApp }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ScreenProtector.protect(this)
        binding = ActivityPaymentBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val productName = intent.getStringExtra(EXTRA_PRODUCT_NAME).orEmpty()
        val targetId = intent.getStringExtra(EXTRA_TARGET_ID).orEmpty()
        val amount = intent.getLongExtra(EXTRA_AMOUNT, 0L)

        binding.btnBack.setOnClickListener { finish() }
        binding.tvPayProduct.text = productName
        binding.tvPayTarget.text = targetId

        val methods = CatalogSeed.paymentMethods.filter { it.code != "BALANCE" }
        val adapter = PaymentMethodAdapter(methods) { selected ->
            binding.tvPayTotal.text = CurrencyFormatter.formatIdr(amount + selected.fee)
        }
        binding.rvPaymentMethods.layoutManager = LinearLayoutManager(this)
        binding.rvPaymentMethods.adapter = adapter
        binding.tvPayTotal.text = CurrencyFormatter.formatIdr(amount + adapter.getSelected().fee)

        binding.btnPayConfirm.setOnClickListener {
            if (!NetworkUtils.isOnline(this)) {
                Toast.makeText(this, R.string.error_network_offline, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val selected = adapter.getSelected()
            PinDialogHelper.showPinVerifyDialog(this, app.pinManager) {
                lifecycleScope.launch {
                    val result = app.paymentRepository.createBalanceTopUp(amount, selected.code)
                    result.onSuccess { resp ->
                        startActivity(
                            Intent(this@PaymentActivity, PaymentInstructionActivity::class.java)
                                .putExtra(PaymentInstructionActivity.EXTRA_TX_ID, resp.transactionId)
                        )
                        finish()
                    }.onFailure { err ->
                        Toast.makeText(
                            this@PaymentActivity,
                            err.message ?: getString(R.string.error_generic),
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
        }
    }

    companion object {
        const val EXTRA_PRODUCT_NAME = "extra_product_name"
        const val EXTRA_TARGET_ID = "extra_target_id"
        const val EXTRA_AMOUNT = "extra_amount"
    }
}
