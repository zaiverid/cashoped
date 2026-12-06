package com.cashoped.payment

import com.cashoped.model.Transaction
import com.cashoped.model.TransactionStatus
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Polls backend transaction / payment status using exponential backoff
 * (2s -> 4s -> 8s -> 15s max) to prevent spamming the backend while updating status in real time.
 */
class PaymentStatusPoller(private val fetchStatus: suspend (String) -> Result<Transaction>) {

    fun poll(
        transactionId: String,
        timeoutMs: Long = 15 * 60 * 1000L
    ): Flow<Result<Transaction>> = flow {
        val deadline = System.currentTimeMillis() + timeoutMs
        var currentDelayMs = 2000L
        val maxDelayMs = 15_000L

        while (System.currentTimeMillis() < deadline) {
            val result = fetchStatus(transactionId)
            emit(result)

            val tx = result.getOrNull()
            if (tx != null) {
                val terminal = tx.status == TransactionStatus.SUCCESS.name ||
                    tx.status == TransactionStatus.FAILED.name ||
                    tx.status == TransactionStatus.EXPIRED.name
                if (terminal) break
            }

            delay(currentDelayMs)
            currentDelayMs = (currentDelayMs * 2).coerceAtMost(maxDelayMs)
        }
    }
}
