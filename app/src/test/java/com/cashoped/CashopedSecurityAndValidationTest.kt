package com.cashoped

import com.cashoped.data.CatalogSeed
import com.cashoped.security.HmacSigner
import com.cashoped.utils.CurrencyFormatter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CashopedSecurityAndValidationTest {

    @Test
    fun `hmac signer generates deterministic 64 char hex signature`() {
        val sig1 = HmacSigner.signRequest(
            method = "POST",
            path = "/v1/topup/order",
            timestampSeconds = "1700000000",
            nonce = "abc123",
            body = """{"sku":"MLBB_86"}""",
            secret = "test_secret_key_32_characters_long"
        )
        val sig2 = HmacSigner.signRequest(
            method = "POST",
            path = "/v1/topup/order",
            timestampSeconds = "1700000000",
            nonce = "abc123",
            body = """{"sku":"MLBB_86"}""",
            secret = "test_secret_key_32_characters_long"
        )
        val sigTampered = HmacSigner.signRequest(
            method = "POST",
            path = "/v1/topup/order",
            timestampSeconds = "1700000000",
            nonce = "abc123",
            body = """{"sku":"MLBB_706"}""",
            secret = "test_secret_key_32_characters_long"
        )

        assertEquals(64, sig1.length)
        assertEquals(sig1, sig2)
        assertNotEquals(sig1, sigTampered)
    }

    @Test
    fun `catalog game regexes validate mlbb and valorant formats`() {
        val mlbb = CatalogSeed.games.first { it.id == "mlbb" }
        assertTrue(Regex(mlbb.userIdRegex).matches("12345678"))
        assertTrue(Regex(mlbb.zoneIdRegex!!).matches("2045"))
        assertFalse(Regex(mlbb.userIdRegex).matches("abc"))

        val valorant = CatalogSeed.games.first { it.id == "valorant" }
        assertTrue(Regex(valorant.userIdRegex).matches("PlayerOne#SEA1"))
        assertFalse(Regex(valorant.userIdRegex).matches("MissingTag"))
    }

    @Test
    fun `currency formatter formats IDR without decimals`() {
        val formatted = CurrencyFormatter.formatIdr(50000L)
        assertTrue(formatted.contains("50.000") || formatted.contains("50,000"))
    }
}
