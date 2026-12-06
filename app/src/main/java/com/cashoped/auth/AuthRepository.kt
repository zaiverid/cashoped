package com.cashoped.auth

import com.cashoped.data.CashopedDatabase
import com.cashoped.model.AuthResponse
import com.cashoped.model.LoginRequest
import com.cashoped.model.OtpVerifyRequest
import com.cashoped.model.RefreshTokenRequest
import com.cashoped.model.RegisterRequest
import com.cashoped.model.User
import com.cashoped.network.ApiService
import com.cashoped.security.SecurePrefs
import com.cashoped.utils.Logger
import kotlinx.coroutines.flow.Flow

sealed class AuthResult<out T> {
    data class Success<T>(val data: T) : AuthResult<T>()
    data class Error(val message: String, val isNetworkError: Boolean = false) : AuthResult<Nothing>()
}

class AuthRepository(
    private val apiService: ApiService,
    private val securePrefs: SecurePrefs,
    private val database: CashopedDatabase
) {

    fun observeCurrentUser(): Flow<User?> = database.userDao().observeCurrentUser()

    fun isLoggedIn(): Boolean = securePrefs.isLoggedIn()

    fun isValidEmailOrPhone(input: String): Boolean {
        val trimmed = input.trim()
        val emailRegex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
        val idPhoneRegex = Regex("^(\\+62|62|0)8[1-9][0-9]{7,11}$")
        return emailRegex.matches(trimmed) || idPhoneRegex.matches(trimmed)
    }

    suspend fun login(identifier: String, password: String): AuthResult<AuthResponse> {
        return try {
            val response = apiService.login(
                LoginRequest(
                    identifier = identifier.trim(),
                    password = password,
                    deviceId = securePrefs.deviceId
                )
            )
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data != null) {
                if (!body.data.requiresOtp) {
                    persistSession(body.data)
                }
                AuthResult.Success(body.data)
            } else {
                AuthResult.Error(body?.message ?: "HTTP ${response.code()}")
            }
        } catch (ex: Exception) {
            Logger.e("Login failed", ex)
            AuthResult.Error(ex.message ?: "Network error", isNetworkError = true)
        }
    }

    suspend fun register(
        fullName: String,
        email: String,
        phone: String,
        password: String
    ): AuthResult<AuthResponse> {
        return try {
            val response = apiService.register(
                RegisterRequest(
                    fullName = fullName.trim(),
                    email = email.trim(),
                    phone = phone.trim(),
                    password = password
                )
            )
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data != null) {
                if (!body.data.requiresOtp) {
                    persistSession(body.data)
                }
                AuthResult.Success(body.data)
            } else {
                AuthResult.Error(body?.message ?: "HTTP ${response.code()}")
            }
        } catch (ex: Exception) {
            Logger.e("Register failed", ex)
            AuthResult.Error(ex.message ?: "Network error", isNetworkError = true)
        }
    }

    suspend fun verifyOtp(identifier: String, otpCode: String, channel: String): AuthResult<AuthResponse> {
        return try {
            val response = apiService.verifyOtp(
                OtpVerifyRequest(identifier = identifier.trim(), otpCode = otpCode.trim(), channel = channel)
            )
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data != null) {
                persistSession(body.data)
                AuthResult.Success(body.data)
            } else {
                AuthResult.Error(body?.message ?: "Invalid OTP")
            }
        } catch (ex: Exception) {
            AuthResult.Error(ex.message ?: "Network error", isNetworkError = true)
        }
    }

    suspend fun resendOtp(identifier: String, channel: String): AuthResult<Unit> {
        return try {
            val response = apiService.resendOtp(mapOf("identifier" to identifier, "channel" to channel))
            if (response.isSuccessful && response.body()?.success == true) {
                AuthResult.Success(Unit)
            } else {
                AuthResult.Error(response.body()?.message ?: "Failed to resend OTP")
            }
        } catch (ex: Exception) {
            AuthResult.Error(ex.message ?: "Network error", isNetworkError = true)
        }
    }

    suspend fun forgotPassword(identifier: String): AuthResult<Unit> {
        return try {
            val response = apiService.forgotPassword(mapOf("identifier" to identifier.trim()))
            if (response.isSuccessful) {
                AuthResult.Success(Unit)
            } else {
                AuthResult.Error(response.body()?.message ?: "Request failed")
            }
        } catch (ex: Exception) {
            AuthResult.Error(ex.message ?: "Network error", isNetworkError = true)
        }
    }

    suspend fun loginWithGoogle(idToken: String): AuthResult<AuthResponse> {
        return try {
            val response = apiService.loginWithGoogle(
                mapOf("id_token" to idToken, "device_id" to securePrefs.deviceId)
            )
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data != null) {
                persistSession(body.data)
                AuthResult.Success(body.data)
            } else {
                AuthResult.Error(body?.message ?: "Google Sign-In failed")
            }
        } catch (ex: Exception) {
            AuthResult.Error(ex.message ?: "Network error", isNetworkError = true)
        }
    }

    suspend fun refreshSessionIfNeeded(): Boolean {
        val refresh = securePrefs.refreshToken ?: return false
        if (System.currentTimeMillis() < securePrefs.tokenExpiryMs - 60_000L) {
            return true
        }
        return try {
            val response = apiService.refreshToken(RefreshTokenRequest(refresh))
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data != null) {
                persistSession(body.data)
                true
            } else {
                if (response.code() == 401) {
                    logoutLocalOnly()
                }
                false
            }
        } catch (_: Exception) {
            false
        }
    }

    suspend fun refreshProfileAndBalance(): AuthResult<User> {
        return try {
            val profileResp = apiService.getProfile()
            val body = profileResp.body()
            if (profileResp.isSuccessful && body?.success == true && body.data != null) {
                database.userDao().upsertUser(body.data)
                AuthResult.Success(body.data)
            } else if (profileResp.code() == 401) {
                logoutLocalOnly()
                AuthResult.Error("SESSION_EXPIRED")
            } else {
                AuthResult.Error(body?.message ?: "HTTP ${profileResp.code()}")
            }
        } catch (ex: Exception) {
            AuthResult.Error(ex.message ?: "Network error", isNetworkError = true)
        }
    }

    suspend fun updateProfile(fullName: String, email: String, phone: String): AuthResult<User> {
        return try {
            val resp = apiService.updateProfile(
                mapOf("full_name" to fullName.trim(), "email" to email.trim(), "phone" to phone.trim())
            )
            val body = resp.body()
            if (resp.isSuccessful && body?.success == true && body.data != null) {
                database.userDao().upsertUser(body.data)
                AuthResult.Success(body.data)
            } else {
                AuthResult.Error(body?.message ?: "Update failed")
            }
        } catch (ex: Exception) {
            AuthResult.Error(ex.message ?: "Network error", isNetworkError = true)
        }
    }

    suspend fun logout() {
        try {
            apiService.logout()
        } catch (_: Exception) {
            // Proceed to clear local credentials even if network fails
        }
        logoutLocalOnly()
    }

    private suspend fun logoutLocalOnly() {
        securePrefs.clearSession()
        database.userDao().clear()
        database.transactionDao().clear()
        database.notificationDao().clear()
    }

    private suspend fun persistSession(auth: AuthResponse) {
        securePrefs.accessToken = auth.accessToken
        securePrefs.refreshToken = auth.refreshToken
        securePrefs.tokenExpiryMs = System.currentTimeMillis() + auth.expiresInSeconds * 1000L
        securePrefs.userId = auth.user.id
        securePrefs.lastActiveTimestamp = System.currentTimeMillis()
        database.userDao().upsertUser(auth.user)
    }
}
