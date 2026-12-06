package com.cashoped.ui.payment

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.cashoped.BuildConfig
import com.cashoped.CashopedApp
import com.cashoped.R
import com.cashoped.data.CatalogSeed
import com.cashoped.databinding.ActivityTopupSaldoBinding
import com.cashoped.security.ScreenProtector
import com.cashoped.ui.history.TransactionAdapter
import com.cashoped.ui.history.TransactionDetailActivity
import com.cashoped.utils.CurrencyFormatter
import com.cashoped.utils.NetworkUtils
import com.google.android.material.chip.Chip
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class TopUpSaldoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTopupSaldoBinding
    private val app by lazy { application as CashopedApp }
    private lateinit var methodAdapter: PaymentMethodAdapter
    private lateinit var historyAdapter: TransactionAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ScreenProtector.protect(this)
        binding = ActivityTopupSaldoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener { finish() }

        val quickAmounts = listOf(20_000L, 50_000L, 100_000L, 250_000L, 500_000L)
        quickAmounts.forEach { amt ->
            val chip = Chip(this).apply {
                text = CurrencyFormatter.formatIdr(amt)
                setOnClickListener { binding.etTopUpAmount.setText(amt.toString()) }
            }
            binding.chipGroupQuickAmount.addView(chip)
        }

        val methods = CatalogSeed.paymentMethods.filter { it.code != "BALANCE" }
        methodAdapter = PaymentMethodAdapter(methods) {}
        binding.rvSaldoPaymentMethods.layoutManager = LinearLayoutManager(this)
        binding.rvSaldoPaymentMethods.adapter = methodAdapter

        historyAdapter = TransactionAdapter(emptyList()) { tx ->
            startActivity(
                Intent(this, TransactionDetailActivity::class.java)
                    .putExtra(TransactionDetailActivity.EXTRA_TX_ID, tx.id)
            )
        }
        binding.rvSaldoHistory.layoutManager = LinearLayoutManager(this)
        binding.rvSaldoHistory.adapter = historyAdapter

        lifecycleScope.launch {
            app.paymentRepository.observeBalanceTopUps().collectLatest { list ->
                historyAdapter.submitList(list)
            }
        }

        binding.btnSubmitTopUpSaldo.setOnClickListener { submitTopUp() }
    }

    private fun submitTopUp() {
        val raw = binding.etTopUpAmount.text?.toString()?.trim().orEmpty()
        val amount = raw.toLongOrNull() ?: 0L

        if (amount < BuildConfig.MIN_TOPUP_SALDO) {
            Toast.makeText(
                this,
                getString(R.string.topup_saldo_min_error, CurrencyFormatter.formatIdr(BuildConfig.MIN_TOPUP_SALDO.toLong())),
                Toast.LENGTH_SHORT
            ).show()
            return
        }
        if (amount > BuildConfig.MAX_TOPUP_SALDO) {
            Toast.makeText(
                this,
                getString(R.string.topup_saldo_max_error, CurrencyFormatter.formatIdr(BuildConfig.MAX_TOPUP_SALDO.toLong())),
                Toast.LENGTH_SHORT
            ).show()
            return
        }
        if (!NetworkUtils.isOnline(this)) {
            Toast.makeText(this, R.string.error_network_offline, Toast.LENGTH_SHORT).show()
            return
        }

        val method = methodAdapter.getSelected()
        binding.btnSubmitTopUpSaldo.isEnabled = false
        lifecycleScope.launch {
            val res = app.paymentRepository.createBalanceTopUp(amount, method.code)
            binding.btnSubmitTopUpSaldo.isEnabled = true
            res.onSuccess { resp ->
                startActivity(
                    Intent(this@TopUpSaldoActivity, PaymentInstructionActivity::class.java)
                        .putExtra(PaymentInstructionActivity.EXTRA_TX_ID, resp.transactionId)
                )
            }.onFailure { err ->
                Toast.makeText(
                    this@TopUpSaldoActivity,
                    err.message ?: getString(R.string.error_generic),
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}
