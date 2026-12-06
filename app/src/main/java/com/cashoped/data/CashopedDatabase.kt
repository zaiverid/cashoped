package com.cashoped.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.cashoped.model.AppNotification
import com.cashoped.model.Product
import com.cashoped.model.Transaction
import com.cashoped.model.User
import com.cashoped.security.SecurePrefs
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory

/**
 * SQLCipher-encrypted Room Database protecting locally cached user profiles,
 * product catalogs, transaction history, and notifications.
 */
@Database(
    entities = [User::class, Product::class, Transaction::class, AppNotification::class],
    version = 1,
    exportSchema = false
)
abstract class CashopedDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun productDao(): ProductDao
    abstract fun transactionDao(): TransactionDao
    abstract fun notificationDao(): NotificationDao

    companion object {
        private const val DB_NAME = "cashoped_encrypted.db"

        @Volatile
        private var instance: CashopedDatabase? = null

        fun getInstance(context: Context, securePrefs: SecurePrefs): CashopedDatabase {
            return instance ?: synchronized(this) {
                instance ?: buildDatabase(context.applicationContext, securePrefs).also {
                    instance = it
                }
            }
        }

        private fun buildDatabase(appContext: Context, securePrefs: SecurePrefs): CashopedDatabase {
            System.loadLibrary("sqlcipher")
            val passphrase = securePrefs.getOrCreateDbPassphrase()
            val factory = SupportOpenHelperFactory(passphrase)
            return Room.databaseBuilder(appContext, CashopedDatabase::class.java, DB_NAME)
                .openHelperFactory(factory)
                .fallbackToDestructiveMigration(dropAllTables = true)
                .build()
        }
    }
}
