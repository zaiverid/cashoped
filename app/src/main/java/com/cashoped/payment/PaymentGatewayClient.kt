package com.cashoped.payment

import com.cashoped.BuildConfig
import com.cashoped.model.BalanceTopUpRequest
import com.cashoped.model.PaymentGatewayResponse
import com.cashoped.model.Transaction
import com.cashoped.network.ApiService

/**
 * Communicates with Cashoped's backend payment gateway proxy (Midtrans / Xendit / Tripay / Duitku).
 * Payment gateway server keys remain exclusively on the backend.
 */
class PaymentGatewayClient(private val apiService: ApiService) {

    val activeGateway: String
        get() = BuildConfig.PAYMENT_PROVIDER

    suspend fun initiateBalanceTopUp(
        idempotencyKey: String,
        amount: Long,
        paymentMethod: String
    ): Result<PaymentGatewayResponse> {
        return try {
            val response = apiService.createBalanceTopUp(
                BalanceTopUpRequest(
                    idempotencyKey = idempotencyKey,
                    amount = amount,
                    paymentMethod = paymentMethod
                )
            )
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data != null) {
                Result.success(body.data)
            } else {
                Result.failure(IllegalStateException(body?.message ?: "Payment gateway error (${response.code()})"))
            }
        } catch (ex: Exception) {
            Result.failure(ex)
        }
    }

    suspend fun fetchPaymentStatus(transactionId: String): Result<Transaction> {
        return try {
            val response = apiService.getPaymentStatus(transactionId)
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data != null) {
                Result.success(body.data)
            } else {
                Result.failure(IllegalStateException(body?.message ?: "Status check failed"))
            }
        } catch (ex: Exception) {
            Result.failure(ex)
        }
    }
}
