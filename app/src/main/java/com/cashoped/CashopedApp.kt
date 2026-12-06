package com.cashoped

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.cashoped.auth.AuthRepository
import com.cashoped.data.CashopedDatabase
import com.cashoped.network.ApiClient
import com.cashoped.network.ApiService
import com.cashoped.payment.PaymentGatewayClient
import com.cashoped.payment.PaymentRepository
import com.cashoped.ppob.PpobRepository
import com.cashoped.security.PinManager
import com.cashoped.security.SecurePrefs
import com.cashoped.topup.TopupProviderClient
import com.cashoped.topup.TopupRepository
import com.cashoped.utils.ThemeHelper

class CashopedApp : Application() {

    lateinit var securePrefs: SecurePrefs
        private set
    lateinit var database: CashopedDatabase
        private set
    lateinit var apiService: ApiService
        private set
    lateinit var pinManager: PinManager
        private set
    lateinit var authRepository: AuthRepository
        private set
    lateinit var paymentRepository: PaymentRepository
        private set
    lateinit var topupRepository: TopupRepository
        private set
    lateinit var ppobRepository: PpobRepository
        private set

    override fun onCreate() {
        super.onCreate()
        securePrefs = SecurePrefs(this)
        ThemeHelper.applyTheme(securePrefs.themeMode)

        database = CashopedDatabase.getInstance(this, securePrefs)
        apiService = ApiClient.getService(securePrefs)
        pinManager = PinManager(securePrefs)

        authRepository = AuthRepository(apiService, securePrefs, database)
        paymentRepository = PaymentRepository(PaymentGatewayClient(apiService), database)
        topupRepository = TopupRepository(
            apiService = apiService,
            providerClient = TopupProviderClient(apiService),
            database = database,
            pinManager = pinManager
        )
        ppobRepository = PpobRepository(database)

        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_TRANSACTIONS,
                getString(R.string.notif_channel_tx_name),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = getString(R.string.notif_channel_tx_desc)
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }
    }

    companion object {
        const val CHANNEL_TRANSACTIONS = "cashoped_transactions"
    }
}
