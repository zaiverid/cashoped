package com.cashoped.network

import com.cashoped.model.AppNotification
import com.cashoped.model.AuthResponse
import com.cashoped.model.Balance
import com.cashoped.model.BalanceTopUpRequest
import com.cashoped.model.LoginRequest
import com.cashoped.model.OtpVerifyRequest
import com.cashoped.model.PaymentGatewayResponse
import com.cashoped.model.Product
import com.cashoped.model.RefreshTokenRequest
import com.cashoped.model.RegisterRequest
import com.cashoped.model.TopUpOrderRequest
import com.cashoped.model.Transaction
import com.cashoped.model.User
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Retrofit contract communicating exclusively with Cashoped's backend server.
 * Provider API keys (Digiflazz, VIP, Midtrans Server Key, Xendit, Tripay)
 * never exist on the Android client.
 */
interface ApiService {

    // ===== AUTH =====
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<ApiResponse<AuthResponse>>

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<ApiResponse<AuthResponse>>

    @POST("auth/otp/verify")
    suspend fun verifyOtp(@Body request: OtpVerifyRequest): Response<ApiResponse<AuthResponse>>

    @POST("auth/otp/resend")
    suspend fun resendOtp(@Body body: Map<String, String>): Response<ApiResponse<Unit>>

    @POST("auth/forgot-password")
    suspend fun forgotPassword(@Body body: Map<String, String>): Response<ApiResponse<Unit>>

    @POST("auth/google")
    suspend fun loginWithGoogle(@Body body: Map<String, String>): Response<ApiResponse<AuthResponse>>

    @POST("auth/refresh")
    suspend fun refreshToken(@Body request: RefreshTokenRequest): Response<ApiResponse<AuthResponse>>

    @POST("auth/logout")
    suspend fun logout(): Response<ApiResponse<Unit>>

    // ===== USER & BALANCE =====
    @GET("user/profile")
    suspend fun getProfile(): Response<ApiResponse<User>>

    @PUT("user/profile")
    suspend fun updateProfile(@Body body: Map<String, String>): Response<ApiResponse<User>>

    @GET("user/balance")
    suspend fun getBalance(): Response<ApiResponse<Balance>>

    @POST("user/fcm-token")
    suspend fun registerFcmToken(@Body body: Map<String, String>): Response<ApiResponse<Unit>>

    // ===== CATALOG =====
    @GET("catalog/products")
    suspend fun getProducts(
        @Query("category") category: String? = null,
        @Query("brand") brand: String? = null
    ): Response<ApiResponse<List<Product>>>

    // ===== TOP UP & PPOB (PROXIED BY BACKEND TO DIGIFLAZZ/VIP/IRS) =====
    @POST("topup/order")
    suspend fun createTopUpOrder(
        @Body request: TopUpOrderRequest
    ): Response<ApiResponse<Transaction>>

    @GET("topup/order/{transactionId}")
    suspend fun getTopUpStatus(
        @Path("transactionId") transactionId: String
    ): Response<ApiResponse<Transaction>>

    // ===== PAYMENT GATEWAY & TOP UP SALDO =====
    @POST("payments/balance-topup")
    suspend fun createBalanceTopUp(
        @Body request: BalanceTopUpRequest
    ): Response<ApiResponse<PaymentGatewayResponse>>

    @GET("payments/{transactionId}/status")
    suspend fun getPaymentStatus(
        @Path("transactionId") transactionId: String
    ): Response<ApiResponse<Transaction>>

    // ===== HISTORY & NOTIFICATIONS =====
    @GET("transactions")
    suspend fun getTransactions(
        @Query("status") status: String? = null,
        @Query("category") category: String? = null
    ): Response<ApiResponse<List<Transaction>>>

    @GET("notifications")
    suspend fun getNotifications(): Response<ApiResponse<List<AppNotification>>>
}
