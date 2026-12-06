package com.cashoped.ui.topup

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.cashoped.CashopedApp
import com.cashoped.R
import com.cashoped.data.CatalogSeed
import com.cashoped.databinding.ActivityGameDetailBinding
import com.cashoped.model.Game
import com.cashoped.model.Product
import com.cashoped.model.TransactionStatus
import com.cashoped.ui.history.TransactionDetailActivity
import com.cashoped.ui.payment.ConfirmOrderBottomSheet
import com.cashoped.ui.payment.PaymentInstructionActivity
import com.cashoped.ui.payment.PinDialogHelper
import com.cashoped.utils.CurrencyFormatter
import com.cashoped.utils.NetworkUtils
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class GameDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityGameDetailBinding
    private val app by lazy { application as CashopedApp }
    private lateinit var game: Game
    private lateinit var nominalAdapter: NominalAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGameDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val gameId = intent.getStringExtra(EXTRA_GAME_ID) ?: "mlbb"
        game = CatalogSeed.games.firstOrNull { it.id == gameId } ?: CatalogSeed.games.first()

        binding.btnBack.setOnClickListener { finish() }
        binding.tvToolbarTitle.text = game.name
        binding.tvGameDetailName.text = game.name
        binding.tvGameDetailPublisher.text = game.publisher
        binding.tilZoneId.visibility = if (game.requiresZoneId) View.VISIBLE else View.GONE

        nominalAdapter = NominalAdapter(emptyList()) { product ->
            updatePriceSummary(product)
        }
        binding.rvNominals.layoutManager = GridLayoutManager(this, 2)
        binding.rvNominals.adapter = nominalAdapter

        lifecycleScope.launch {
            app.topupRepository.observeProductsByBrand(game.brandKey).collectLatest { list ->
                nominalAdapter.submitList(list)
            }
        }

        binding.btnBuyNow.setOnClickListener { startOrderFlow() }
    }

    private fun updatePriceSummary(product: Product) {
        binding.tvPreviewPrice.text = CurrencyFormatter.formatIdr(product.price)
        binding.tvPreviewFee.text = CurrencyFormatter.formatIdr(product.adminFee)
        binding.tvPreviewTotal.text = CurrencyFormatter.formatIdr(product.price + product.adminFee)
    }

    private fun startOrderFlow() {
        val userId = binding.etUserId.text?.toString()?.trim().orEmpty()
        val zoneId = binding.etZoneId.text?.toString()?.trim()
        val product = nominalAdapter.getSelected()

        if (!app.topupRepository.validateGameTarget(game, userId, zoneId)) {
            val msgRes = if (game.requiresZoneId && zoneId.isNullOrBlank()) {
                R.string.game_invalid_zone_id
            } else {
                R.string.game_invalid_user_id
            }
            Toast.makeText(this, msgRes, Toast.LENGTH_SHORT).show()
            return
        }
        if (product == null) {
            Toast.makeText(this, R.string.game_select_nominal_error, Toast.LENGTH_SHORT).show()
            return
        }

        val targetDisplay = if (game.requiresZoneId && !zoneId.isNullOrBlank()) {
            "$userId ($zoneId)"
        } else {
            userId
        }

        val sheet = ConfirmOrderBottomSheet.newInstance(
            productName = "${game.name} - ${product.name}",
            targetLabel = targetDisplay,
            baseTotal = product.price + product.adminFee
        )
        sheet.setOnConfirmListener { method ->
            PinDialogHelper.showPinVerifyDialog(this, app.pinManager) { rawPin ->
                executeOrder(product, userId, zoneId, method.code, method.fee, rawPin)
            }
        }
        sheet.show(supportFragmentManager, "confirm_order")
    }

    private fun executeOrder(
        product: Product,
        userId: String,
        zoneId: String?,
        paymentMethodCode: String,
        gatewayFee: Long,
        rawPin: String
    ) {
        if (!NetworkUtils.isOnline(this)) {
            Toast.makeText(this, R.string.error_network_offline, Toast.LENGTH_LONG).show()
            return
        }

        binding.btnBuyNow.isEnabled = false
        lifecycleScope.launch {
            val result = app.topupRepository.placeTopUpOrder(
                product = product,
                targetId = userId,
                zoneId = zoneId,
                paymentMethod = paymentMethodCode,
                gatewayFee = gatewayFee,
                rawPin = rawPin
            )
            binding.btnBuyNow.isEnabled = true

            result.onSuccess { tx ->
                if (tx.paymentMethod == "BALANCE" || tx.status == TransactionStatus.SUCCESS.name) {
                    startActivity(
                        Intent(this@GameDetailActivity, TransactionDetailActivity::class.java)
                            .putExtra(TransactionDetailActivity.EXTRA_TX_ID, tx.id)
                    )
                } else {
                    startActivity(
                        Intent(this@GameDetailActivity, PaymentInstructionActivity::class.java)
                            .putExtra(PaymentInstructionActivity.EXTRA_TX_ID, tx.id)
                    )
                }
                finish()
            }.onFailure { err ->
                val msg = when (err.message) {
                    "INSUFFICIENT_BALANCE" -> getString(R.string.error_insufficient_balance)
                    else -> err.message ?: getString(R.string.error_topup_failed)
                }
                Toast.makeText(this@GameDetailActivity, msg, Toast.LENGTH_LONG).show()
            }
        }
    }

    companion object {
        const val EXTRA_GAME_ID = "extra_game_id"
    }
}
