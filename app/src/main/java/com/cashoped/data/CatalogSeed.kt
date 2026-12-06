package com.cashoped.data

import com.cashoped.BuildConfig
import com.cashoped.R
import com.cashoped.model.Game
import com.cashoped.model.PaymentMethod
import com.cashoped.model.PpobProduct
import com.cashoped.model.Product

/**
 * Structured catalog metadata (game ID validation regexes, PPOB categories,
 * and payment method definitions) used by UI forms and as offline schema descriptors
 * alongside backend-synced pricing.
 */
object CatalogSeed {

    val games: List<Game> = listOf(
        Game("mlbb", "Mobile Legends: Bang Bang", "Moonton", "MOBA", true, "^[0-9]{6,12}$", "^[0-9]{4,6}$", "MLBB", isPopular = true),
        Game("ff", "Free Fire", "Garena", "FPS", false, "^[0-9]{8,12}$", null, "FREE_FIRE", isPopular = true),
        Game("pubgm", "PUBG Mobile", "Tencent", "FPS", false, "^[0-9]{8,12}$", null, "PUBGM", isPopular = true),
        Game("genshin", "Genshin Impact", "HoYoverse", "RPG", true, "^[0-9]{9,10}$", "^(Asia|America|Europe|TW_HK_MO)$", "GENSHIN", isPopular = true),
        Game("valorant", "Valorant", "Riot Games", "FPS", false, "^[A-Za-z0-9_ ]{3,16}#[A-Za-z0-9]{2,5}$", null, "VALORANT", isPopular = true),
        Game("codm", "Call of Duty: Mobile", "Garena", "FPS", false, "^[0-9]{10,20}$", null, "CODM"),
        Game("hsr", "Honkai: Star Rail", "HoYoverse", "RPG", true, "^[0-9]{9,10}$", "^(Asia|America|Europe|TW_HK_MO)$", "HSR", isNew = true),
        Game("hok", "Honor of Kings", "Level Infinite", "MOBA", false, "^[0-9]{6,15}$", null, "HOK", isNew = true)
    )

    val paymentMethods: List<PaymentMethod> = listOf(
        PaymentMethod("BALANCE", R.string.payment_method_balance, "BALANCE", 0L),
        PaymentMethod("QRIS", R.string.payment_method_qris, "QRIS", 750L),
        PaymentMethod("VA_BCA", R.string.payment_method_va_bca, "VA", 4000L),
        PaymentMethod("VA_BNI", R.string.payment_method_va_bni, "VA", 4000L),
        PaymentMethod("VA_BRI", R.string.payment_method_va_bri, "VA", 4000L),
        PaymentMethod("VA_MANDIRI", R.string.payment_method_va_mandiri, "VA", 4000L),
        PaymentMethod("GOPAY", R.string.payment_method_gopay, "EWALLET", 1500L),
        PaymentMethod("OVO", R.string.payment_method_ovo, "EWALLET", 1500L),
        PaymentMethod("DANA", R.string.payment_method_dana, "EWALLET", 1500L),
        PaymentMethod("SHOPEEPAY", R.string.payment_method_shopeepay, "EWALLET", 1500L),
        PaymentMethod("RETAIL", R.string.payment_method_retail, "RETAIL", 2500L)
    )

    fun defaultCatalogProducts(): List<Product> {
        val fee = BuildConfig.ADMIN_FEE.toLong()
        return listOf(
            // Mobile Legends
            Product("MLBB_86", "86 Diamonds", "GAME", "MLBB", 20500L, fee, isPopular = true),
            Product("MLBB_172", "172 Diamonds", "GAME", "MLBB", 41000L, fee, isPopular = true),
            Product("MLBB_257", "257 Diamonds", "GAME", "MLBB", 61500L, fee),
            Product("MLBB_706", "706 Diamonds", "GAME", "MLBB", 164000L, fee),
            // Free Fire
            Product("FF_140", "140 Diamonds", "GAME", "FREE_FIRE", 19000L, fee, isPopular = true),
            Product("FF_355", "355 Diamonds", "GAME", "FREE_FIRE", 47500L, fee),
            Product("FF_720", "720 Diamonds", "GAME", "FREE_FIRE", 95000L, fee),
            // PUBG Mobile
            Product("PUBGM_60", "60 UC", "GAME", "PUBGM", 14500L, fee),
            Product("PUBGM_325", "325 UC", "GAME", "PUBGM", 72000L, fee, isPopular = true),
            // Genshin Impact & HSR
            Product("GENSHIN_60", "60 Genesis Crystals", "GAME", "GENSHIN", 14900L, fee),
            Product("GENSHIN_300", "300+30 Genesis Crystals", "GAME", "GENSHIN", 74000L, fee),
            Product("HSR_60", "60 Oneiric Shards", "GAME", "HSR", 14900L, fee, isNew = true),
            Product("HOK_80", "80 Tokens", "GAME", "HOK", 15000L, fee, isNew = true),
            Product("VAL_475", "475 VP", "GAME", "VALORANT", 54000L, fee),
            Product("CODM_62", "62 CP", "GAME", "CODM", 10000L, fee),
            // Pulsa & Data
            Product("TSEL_25", "Telkomsel 25.000", "PULSA", "TELKOMSEL", 25500L, 1000L, isPopular = true),
            Product("TSEL_50", "Telkomsel 50.000", "PULSA", "TELKOMSEL", 50200L, 1000L),
            Product("ISAT_25", "Indosat 25.000", "PULSA", "INDOSAT", 25400L, 1000L),
            Product("XL_25", "XL 25.000", "PULSA", "XL", 25300L, 1000L),
            Product("DATA_TSEL_15GB", "Telkomsel Max 15GB 30D", "DATA", "TELKOMSEL", 68000L, 1500L, isPopular = true),
            Product("DATA_XL_20GB", "XL Xtra Combo 20GB", "DATA", "XL", 59000L, 1500L),
            // PLN
            Product("PLN_20", "Token PLN Rp 20.000", "PLN", "PLN", 20500L, fee, isPopular = true),
            Product("PLN_50", "Token PLN Rp 50.000", "PLN", "PLN", 50500L, fee),
            Product("PLN_100", "Token PLN Rp 100.000", "PLN", "PLN", 100500L, fee),
            // PDAM & Internet
            Product("PDAM_JAYA", "PDAM PAM Jaya", "PDAM", "PDAM", 0L, fee),
            Product("INDIHOME_BILL", "IndiHome Internet & TV", "TV_INTERNET", "INDIHOME", 0L, fee),
            Product("BIZNET_BILL", "Biznet Home", "TV_INTERNET", "BIZNET", 0L, fee),
            // E-Money & Voucher
            Product("GOPAY_50", "GoPay Rp 50.000", "EMONEY", "GOPAY", 51000L, 1000L),
            Product("OVO_50", "OVO Rp 50.000", "EMONEY", "OVO", 51000L, 1000L),
            Product("DANA_50", "DANA Rp 50.000", "EMONEY", "DANA", 51000L, 1000L),
            Product("GPLAY_50", "Google Play IDR 50.000", "VOUCHER", "GOOGLE_PLAY", 52000L, 1500L, isNew = true),
            Product("STEAM_60", "Steam Wallet IDR 60.000", "VOUCHER", "STEAM", 63000L, 1500L),
            Product("BANK_TRF", "Transfer Bank Antar-Bank", "BANK", "BANK", 0L, 2500L)
        )
    }

    fun getPpobByCategory(category: String): List<PpobProduct> {
        return defaultCatalogProducts()
            .filter { it.category == category }
            .map {
                PpobProduct(
                    sku = it.sku,
                    name = it.name,
                    category = it.category,
                    operator = it.brand,
                    price = it.price,
                    adminFee = it.adminFee
                )
            }
    }
}
