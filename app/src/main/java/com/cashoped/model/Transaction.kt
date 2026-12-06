package com.cashoped.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

enum class TransactionStatus {
    @SerializedName("PENDING") PENDING,
    @SerializedName("PROCESSING") PROCESSING,
    @SerializedName("SUCCESS") SUCCESS,
    @SerializedName("FAILED") FAILED,
    @SerializedName("EXPIRED") EXPIRED
}

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey
    @SerializedName("id") val id: String,
    @SerializedName("idempotency_key") val idempotencyKey: String,
    @SerializedName("product_sku") val productSku: String,
    @SerializedName("product_name") val productName: String,
    @SerializedName("category") val category: String,
    @SerializedName("target_id") val targetId: String,
    @SerializedName("amount") val amount: Long,
    @SerializedName("admin_fee") val adminFee: Long,
    @SerializedName("total_amount") val totalAmount: Long,
    @SerializedName("payment_method") val paymentMethod: String,
    @SerializedName("payment_code") val paymentCode: String? = null,
    @SerializedName("qris_string") val qrisString: String? = null,
    @SerializedName("serial_number") val serialNumber: String? = null,
    @SerializedName("status") val status: String = TransactionStatus.PENDING.name,
    @SerializedName("provider") val provider: String = "digiflazz",
    @SerializedName("created_at") val createdAt: Long = System.currentTimeMillis(),
    @SerializedName("expires_at") val expiresAt: Long = System.currentTimeMillis() + 15 * 60 * 1000L
)

data class PaymentMethod(
    val code: String,
    val nameResId: Int,
    val type: String, // BALANCE | QRIS | VA | EWALLET | RETAIL
    val fee: Long,
    val enabled: Boolean = true
)

@Entity(tableName = "notifications")
data class AppNotification(
    @PrimaryKey
    @SerializedName("id") val id: String,
    @SerializedName("title") val title: String,
    @SerializedName("body") val body: String,
    @SerializedName("category") val category: String, // TRANSACTION | PROMO | SECURITY
    @SerializedName("transaction_id") val transactionId: String? = null,
    @SerializedName("is_read") val isRead: Boolean = false,
    @SerializedName("created_at") val createdAt: Long = System.currentTimeMillis()
)
