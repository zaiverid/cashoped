package com.cashoped.topup

import com.cashoped.BuildConfig
import com.cashoped.model.TopUpOrderRequest
import com.cashoped.model.Transaction
import com.cashoped.network.ApiService

/**
 * Communicates with Cashoped's backend top-up orchestrator (Digiflazz / VIP Reseller / IRS).
 * Provider credentials are never embedded in the Android APK.
 */
class TopupProviderClient(private val apiService: ApiService) {

    val activeProvider: String
        get() = BuildConfig.TOPUP_PROVIDER

    suspend fun submitOrder(request: TopUpOrderRequest): Result<Transaction> {
        return try {
            val response = apiService.createTopUpOrder(request)
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data != null) {
                Result.success(body.data)
            } else {
                Result.failure(IllegalStateException(body?.message ?: "Top-up failed (${response.code()})"))
            }
        } catch (ex: Exception) {
            Result.failure(ex)
        }
    }

    suspend fun checkOrderStatus(transactionId: String): Result<Transaction> {
        return try {
            val response = apiService.getTopUpStatus(transactionId)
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
