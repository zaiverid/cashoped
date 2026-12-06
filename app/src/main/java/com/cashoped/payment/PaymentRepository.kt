package com.cashoped.payment

import com.cashoped.BuildConfig
import com.cashoped.data.CashopedDatabase
import com.cashoped.model.PaymentGatewayResponse
import com.cashoped.model.Transaction
import com.cashoped.model.TransactionStatus
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class PaymentRepository(
    private val gatewayClient: PaymentGatewayClient,
    private val database: CashopedDatabase
) {
    val poller = PaymentStatusPoller { txId -> gatewayClient.fetchPaymentStatus(txId) }

    fun observeBalanceTopUps(): Flow<List<Transaction>> =
        database.transactionDao().observeBalanceTopUps()

    fun validateTopUpAmount(amount: Long): Boolean {
        return amount >= BuildConfig.MIN_TOPUP_SALDO && amount <= BuildConfig.MAX_TOPUP_SALDO
    }

    suspend fun createBalanceTopUp(
        amount: Long,
        paymentMethod: String
    ): Result<PaymentGatewayResponse> {
        if (!validateTopUpAmount(amount)) {
            return Result.failure(IllegalArgumentException("Amount out of allowed range"))
        }
        val idempotencyKey = UUID.randomUUID().toString()
        val result = gatewayClient.initiateBalanceTopUp(idempotencyKey, amount, paymentMethod)
        result.getOrNull()?.let { resp ->
            val tx = Transaction(
                id = resp.transactionId,
                idempotencyKey = idempotencyKey,
                productSku = "SALDO_TOPUP",
                productName = "Top Up Balance",
                category = "BALANCE_TOPUP",
                targetId = "CASHOPED_WALLET",
                amount = resp.amount,
                adminFee = resp.adminFee,
                totalAmount = resp.totalAmount,
                paymentMethod = resp.paymentMethod,
                paymentCode = resp.paymentCode,
                qrisString = resp.qrisString,
                status = resp.status,
                provider = gatewayClient.activeGateway,
                createdAt = System.currentTimeMillis(),
                expiresAt = resp.expiresAt
            )
            database.transactionDao().upsert(tx)
        }
        return result
    }

    suspend fun syncStatus(transactionId: String): Result<Transaction> {
        val result = gatewayClient.fetchPaymentStatus(transactionId)
        result.getOrNull()?.let { tx ->
            database.transactionDao().upsert(tx)
            if (tx.status == TransactionStatus.SUCCESS.name && tx.category == "BALANCE_TOPUP") {
                val user = database.userDao().getCurrentUser()
                if (user != null) {
                    database.userDao().updateBalance(user.id, user.balance + tx.amount)
                }
            }
        }
        return result
    }
}
