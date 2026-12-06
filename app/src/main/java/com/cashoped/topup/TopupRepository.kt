package com.cashoped.topup

import com.cashoped.data.CashopedDatabase
import com.cashoped.data.CatalogSeed
import com.cashoped.model.Game
import com.cashoped.model.Product
import com.cashoped.model.TopUpOrderRequest
import com.cashoped.model.Transaction
import com.cashoped.network.ApiService
import com.cashoped.payment.PaymentStatusPoller
import com.cashoped.security.PinManager
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class TopupRepository(
    private val apiService: ApiService,
    private val providerClient: TopupProviderClient,
    private val database: CashopedDatabase,
    private val pinManager: PinManager
) {
    val poller = PaymentStatusPoller { txId -> providerClient.checkOrderStatus(txId) }

    fun observeProductsByBrand(brand: String): Flow<List<Product>> =
        database.productDao().observeByBrand(brand)

    fun observePopularProducts(): Flow<List<Product>> =
        database.productDao().observePopular()

    fun observeNewProducts(): Flow<List<Product>> =
        database.productDao().observeNewArrivals()

    fun validateGameTarget(game: Game, userId: String, zoneId: String?): Boolean {
        if (!Regex(game.userIdRegex).matches(userId.trim())) return false
        if (game.requiresZoneId) {
            val zRegex = game.zoneIdRegex ?: return !zoneId.isNullOrBlank()
            if (zoneId.isNullOrBlank() || !Regex(zRegex).matches(zoneId.trim())) return false
        }
        return true
    }

    suspend fun syncCatalogFromBackend(): Result<List<Product>> {
        return try {
            val response = apiService.getProducts()
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data != null) {
                database.productDao().insertAll(body.data)
                Result.success(body.data)
            } else {
                ensureLocalCatalogSeeded()
                Result.failure(IllegalStateException(body?.message ?: "Catalog sync failed"))
            }
        } catch (ex: Exception) {
            ensureLocalCatalogSeeded()
            Result.failure(ex)
        }
    }

    suspend fun ensureLocalCatalogSeeded() {
        database.productDao().insertAll(CatalogSeed.defaultCatalogProducts())
    }

    /**
     * Submits a top-up order with:
     * - Double-check on Cashoped balance if paymentMethod == "BALANCE"
     * - UUID idempotency key to prevent double charges
     * - Salted SHA-256 PIN verification digest
     */
    suspend fun placeTopUpOrder(
        product: Product,
        targetId: String,
        zoneId: String?,
        paymentMethod: String,
        gatewayFee: Long,
        rawPin: String
    ): Result<Transaction> {
        if (paymentMethod == "BALANCE") {
            val user = database.userDao().getCurrentUser()
            val totalCost = product.price + product.adminFee
            if (user == null || user.balance < totalCost) {
                return Result.failure(IllegalStateException("INSUFFICIENT_BALANCE"))
            }
        }

        val idempotencyKey = UUID.randomUUID().toString()
        val request = TopUpOrderRequest(
            idempotencyKey = idempotencyKey,
            productSku = product.sku,
            targetId = targetId.trim(),
            zoneId = zoneId?.trim()?.takeIf { it.isNotEmpty() },
            paymentMethod = paymentMethod,
            pinHash = pinManager.getSaltedDigestForRequest(rawPin)
        )

        val result = providerClient.submitOrder(request)
        result.getOrNull()?.let { tx ->
            database.transactionDao().upsert(tx)
        }
        return result
    }

    suspend fun syncTransactionsFromBackend(): Result<List<Transaction>> {
        return try {
            val response = apiService.getTransactions()
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data != null) {
                database.transactionDao().upsertAll(body.data)
                Result.success(body.data)
            } else {
                Result.failure(IllegalStateException(body?.message ?: "Failed to load history"))
            }
        } catch (ex: Exception) {
            Result.failure(ex)
        }
    }

    fun observeAllTransactions(): Flow<List<Transaction>> = database.transactionDao().observeAll()

    fun observeTransactionsByStatus(status: String): Flow<List<Transaction>> =
        database.transactionDao().observeByStatus(status)
}
