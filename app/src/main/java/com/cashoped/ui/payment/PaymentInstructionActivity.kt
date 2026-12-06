package com.cashoped.ui.payment

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.os.CountDownTimer
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.cashoped.CashopedApp
import com.cashoped.R
import com.cashoped.databinding.ActivityPaymentInstructionBinding
import com.cashoped.model.Transaction
import com.cashoped.model.TransactionStatus
import com.cashoped.security.ScreenProtector
import com.cashoped.utils.CurrencyFormatter
import com.cashoped.utils.DateFormatter
import com.cashoped.utils.QrGenerator
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class PaymentInstructionActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPaymentInstructionBinding
    private val app by lazy { application as CashopedApp }
    private var timer: CountDownTimer? = null
    private lateinit var txId: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ScreenProtector.protect(this)
        binding = ActivityPaymentInstructionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        txId = intent.getStringExtra(EXTRA_TX_ID).orEmpty()
        binding.btnBack.setOnClickListener { finish() }

        lifecycleScope.launch {
            val tx = app.database.transactionDao().getById(txId)
            if (tx != null) {
                renderTransaction(tx)
                startCountdown(tx.expiresAt)
            }
            startExponentialBackoffPolling()
        }

        binding.btnCheckStatus.setOnClickListener {
            lifecycleScope.launch {
                val res = app.paymentRepository.syncStatus(txId)
                res.getOrNull()?.let { renderTransaction(it) }
                    ?: Toast.makeText(this@PaymentInstructionActivity, R.string.error_network_offline, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun renderTransaction(tx: Transaction) {
        binding.tvInstructionAmount.text = CurrencyFormatter.formatIdr(tx.totalAmount)
        binding.tvInstructionStatus.setText(
            when (tx.status) {
                TransactionStatus.SUCCESS.name -> R.string.payment_status_success
                TransactionStatus.FAILED.name -> R.string.payment_status_failed
                TransactionStatus.EXPIRED.name -> R.string.payment_status_expired
                TransactionStatus.PROCESSING.name -> R.string.payment_status_processing
                else -> R.string.payment_status_waiting
            }
        )

        if (!tx.qrisString.isNullOrBlank()) {
            val bmp = QrGenerator.generateQrBitmap(tx.qrisString)
            if (bmp != null) {
                binding.ivQrCode.setImageBitmap(bmp)
                binding.ivQrCode.visibility = View.VISIBLE
                binding.tvQrHelper.visibility = View.VISIBLE
            }
        }

        if (!tx.paymentCode.isNullOrBlank()) {
            binding.layoutVaBox.visibility = View.VISIBLE
            binding.tvVaNumber.text = tx.paymentCode
            binding.btnCopyVa.setOnClickListener {
                val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                cm.setPrimaryClip(ClipData.newPlainText("VA", tx.paymentCode))
                Toast.makeText(this, R.string.copied_to_clipboard, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun startCountdown(expiresAt: Long) {
        val remaining = (expiresAt - System.currentTimeMillis()).coerceAtLeast(0L)
        timer?.cancel()
        timer = object : CountDownTimer(remaining, 1000L) {
            override fun onTick(millisUntilFinished: Long) {
                binding.tvCountdown.text = getString(
                    R.string.payment_expires_in,
                    DateFormatter.formatRemainingCountdown(millisUntilFinished)
                )
            }

            override fun onFinish() {
                binding.tvInstructionStatus.setText(R.string.payment_status_expired)
                binding.tvCountdown.setText(R.string.error_payment_timeout)
            }
        }.start()
    }

    private fun startExponentialBackoffPolling() {
        lifecycleScope.launch {
            app.paymentRepository.poller.poll(txId).collectLatest { res ->
                res.getOrNull()?.let { renderTransaction(it) }
            }
        }
    }

    override fun onDestroy() {
        timer?.cancel()
        super.onDestroy()
    }

    companion object {
        const val EXTRA_TX_ID = "extra_tx_id"
    }
}
