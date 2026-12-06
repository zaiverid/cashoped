package com.cashoped.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

@Entity(tableName = "products")
data class Product(
    @PrimaryKey
    @SerializedName("sku") val sku: String,
    @SerializedName("name") val name: String,
    @SerializedName("category") val category: String,
    @SerializedName("brand") val brand: String,
    @SerializedName("price") val price: Long,
    @SerializedName("admin_fee") val adminFee: Long,
    @SerializedName("is_popular") val isPopular: Boolean = false,
    @SerializedName("is_new") val isNew: Boolean = false,
    @SerializedName("is_available") val isAvailable: Boolean = true,
    @SerializedName("provider") val provider: String = "digiflazz"
)

data class Game(
    val id: String,
    val name: String,
    val publisher: String,
    val genre: String, // MOBA | FPS | RPG | CASUAL
    val requiresZoneId: Boolean,
    val userIdRegex: String,
    val zoneIdRegex: String?,
    val brandKey: String,
    val isPopular: Boolean = false,
    val isNew: Boolean = false
)

data class PpobProduct(
    val sku: String,
    val name: String,
    val category: String, // PULSA | DATA | PLN | PDAM | TV_INTERNET | EMONEY | VOUCHER | BANK
    val operator: String,
    val price: Long,
    val adminFee: Long,
    val description: String = ""
)
