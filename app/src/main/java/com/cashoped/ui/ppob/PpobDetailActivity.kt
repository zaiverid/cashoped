package com.cashoped.ui.ppob

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.cashoped.CashopedApp
import com.cashoped.R
import com.cashoped.databinding.ActivityPpobDetailBinding
import com.cashoped.model.Product
import com.cashoped.model.TransactionStatus
import com.cashoped.ui.history.TransactionDetailActivity
import com.cashoped.ui.payment.ConfirmOrderBottomSheet
import com.cashoped.ui.payment.PaymentInstructionActivity
import com.cashoped.ui.payment.PinDialogHelper
import com.cashoped.ui.topup.NominalAdapter
import com.cashoped.utils.CurrencyFormatter
import com.cashoped.utils.NetworkUtils
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class PpobDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPpobDetailBinding
    private val app by lazy { application as CashopedApp }
    private lateinit var nominalAdapter: NominalAdapter
    private lateinit var category: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPpobDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        category = intent.getStringExtra(EXTRA_CATEGORY) ?: "PULSA"
        val preselectedSku = intent.getStringExtra(EXTRA_SKU)

        binding.btnBack.setOnClickListener { finish() }
        binding.tilPpobTarget.hint = getString(
            if (category == "PLN") R.string.ppob_target_meter_label
            else R.string.ppob_target_number_label
        )

        nominalAdapter = NominalAdapter(emptyList()) { product ->
            updateSelection(product)
        }
        binding.rvPpobNominals.layoutManager = GridLayoutManager(this, 2)
        binding.rvPpobNominals.adapter = nominalAdapter

        lifecycleScope.launch {
            app.ppobRepository.observeByCategory(category).collectLatest { list ->
                nominalAdapter.submitList(list, preselectedSku)
                nominalAdapter.getSelected()?.let { updateSelection(it) }
            }
        }

        binding.btnPpobBuyNow.setOnClickListener { startOrder() }
    }

    private fun updateSelection(product: Product) {
        binding.tvSelectedProductLabel.text = product.name
        binding.tvPpobTotal.text = CurrencyFormatter.formatIdr(product.price + product.adminFee)
    }

    private fun startOrder() {
        val target = binding.etPpobTarget.text?.toString()?.trim().orEmpty()
        val product = nominalAdapter.getSelected()

        if (!app.ppobRepository.isValidTargetForCategory(category, target)) {
            Toast.makeText(this, R.string.ppob_invalid_target, Toast.LENGTH_SHORT).show()
            return
        }
        if (product == null) {
            Toast.makeText(this, R.string.game_select_nominal_error, Toast.LENGTH_SHORT).show()
            return
        }

        val sheet = ConfirmOrderBottomSheet.newInstance(
            productName = product.name,
            targetLabel = target,
            baseTotal = product.price + product.adminFee
        )
        sheet.setOnConfirmListener { method ->
            PinDialogHelper.showPinVerifyDialog(this, app.pinManager) { rawPin ->
                executeOrder(product, target, method.code, method.fee, rawPin)
            }
        }
        sheet.show(supportFragmentManager, "confirm_ppob")
    }

    private fun executeOrder(
        product: Product,
        target: String,
        paymentMethodCode: String,
        gatewayFee: Long,
        rawPin: String
    ) {
        if (!NetworkUtils.isOnline(this)) {
            Toast.makeText(this, R.string.error_network_offline, Toast.LENGTH_LONG).show()
            return
        }
        binding.btnPpobBuyNow.isEnabled = false
        lifecycleScope.launch {
            val result = app.topupRepository.placeTopUpOrder(
                product = product,
                targetId = target,
                zoneId = null,
                paymentMethod = paymentMethodCode,
                gatewayFee = gatewayFee,
                rawPin = rawPin
            )
            binding.btnPpobBuyNow.isEnabled = true

            result.onSuccess { tx ->
                if (tx.paymentMethod == "BALANCE" || tx.status == TransactionStatus.SUCCESS.name) {
                    startActivity(
                        Intent(this@PpobDetailActivity, TransactionDetailActivity::class.java)
                            .putExtra(TransactionDetailActivity.EXTRA_TX_ID, tx.id)
                    )
                } else {
                    startActivity(
                        Intent(this@PpobDetailActivity, PaymentInstructionActivity::class.java)
                            .putExtra(PaymentInstructionActivity.EXTRA_TX_ID, tx.id)
                    )
                }
                finish()
            }.onFailure { err ->
                val msg = when (err.message) {
                    "INSUFFICIENT_BALANCE" -> getString(R.string.error_insufficient_balance)
                    else -> err.message ?: getString(R.string.error_topup_failed)
                }
                Toast.makeText(this@PpobDetailActivity, msg, Toast.LENGTH_LONG).show()
            }
        }
    }

    companion object {
        const val EXTRA_CATEGORY = "extra_category"
        const val EXTRA_SKU = "extra_sku"
    }
}
