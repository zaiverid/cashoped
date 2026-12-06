package com.cashoped.model

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    @SerializedName("identifier") val identifier: String,
    @SerializedName("password") val password: String,
    @SerializedName("device_id") val deviceId: String
)

data class RegisterRequest(
    @SerializedName("full_name") val fullName: String,
    @SerializedName("email") val email: String,
    @SerializedName("phone") val phone: String,
    @SerializedName("password") val password: String
)

data class OtpVerifyRequest(
    @SerializedName("identifier") val identifier: String,
    @SerializedName("otp_code") val otpCode: String,
    @SerializedName("channel") val channel: String
)

data class AuthResponse(
    @SerializedName("access_token") val accessToken: String,
    @SerializedName("refresh_token") val refreshToken: String,
    @SerializedName("expires_in") val expiresInSeconds: Long,
    @SerializedName("requires_otp") val requiresOtp: Boolean = false,
    @SerializedName("user") val user: User
)

data class RefreshTokenRequest(
    @SerializedName("refresh_token") val refreshToken: String
)

data class TopUpOrderRequest(
    @SerializedName("idempotency_key") val idempotencyKey: String,
    @SerializedName("product_sku") val productSku: String,
    @SerializedName("target_id") val targetId: String,
    @SerializedName("zone_id") val zoneId: String? = null,
    @SerializedName("payment_method") val paymentMethod: String,
    @SerializedName("pin_hash") val pinHash: String
)

data class BalanceTopUpRequest(
    @SerializedName("idempotency_key") val idempotencyKey: String,
    @SerializedName("amount") val amount: Long,
    @SerializedName("payment_method") val paymentMethod: String
)

data class PaymentGatewayResponse(
    @SerializedName("transaction_id") val transactionId: String,
    @SerializedName("status") val status: String,
    @SerializedName("payment_method") val paymentMethod: String,
    @SerializedName("payment_code") val paymentCode: String? = null,
    @SerializedName("qris_string") val qrisString: String? = null,
    @SerializedName("expires_at") val expiresAt: Long,
    @SerializedName("amount") val amount: Long,
    @SerializedName("admin_fee") val adminFee: Long,
    @SerializedName("total_amount") val totalAmount: Long
)
