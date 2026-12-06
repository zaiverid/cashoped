package com.cashoped.ppob

import com.cashoped.data.CashopedDatabase
import com.cashoped.model.Product
import kotlinx.coroutines.flow.Flow

class PpobRepository(private val database: CashopedDatabase) {

    fun observeByCategory(category: String): Flow<List<Product>> =
        database.productDao().observeByCategory(category)

    fun isValidTargetForCategory(category: String, target: String): Boolean {
        val trimmed = target.trim()
        return when (category) {
            "PULSA", "DATA", "EMONEY" -> Regex("^(\\+62|62|0)8[1-9][0-9]{7,11}$").matches(trimmed)
            "PLN" -> Regex("^[0-9]{11,12}$").matches(trimmed)
            "PDAM", "TV_INTERNET" -> Regex("^[0-9]{6,16}$").matches(trimmed)
            "BANK" -> Regex("^[0-9]{8,20}$").matches(trimmed)
            else -> trimmed.length >= 4
        }
    }
}
