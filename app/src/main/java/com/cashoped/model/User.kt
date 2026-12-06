package com.cashoped.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

@Entity(tableName = "users")
data class User(
    @PrimaryKey
    @SerializedName("id") val id: String,
    @SerializedName("full_name") val fullName: String,
    @SerializedName("email") val email: String,
    @SerializedName("phone") val phone: String,
    @SerializedName("avatar_url") val avatarUrl: String? = null,
    @SerializedName("kyc_verified") val kycVerified: Boolean = false,
    @SerializedName("has_pin") val hasPin: Boolean = false,
    @SerializedName("two_fa_enabled") val twoFaEnabled: Boolean = false,
    @SerializedName("balance") val balance: Long = 0L
)

data class Balance(
    @SerializedName("user_id") val userId: String,
    @SerializedName("available_balance") val availableBalance: Long,
    @SerializedName("pending_balance") val pendingBalance: Long = 0L,
    @SerializedName("currency") val currency: String = "IDR",
    @SerializedName("updated_at") val updatedAt: Long = System.currentTimeMillis()
)

data class PromoBanner(
    val id: String,
    val titleResKey: String,
    val descResKey: String,
    val drawableResName: String,
    val targetRoute: String
)
