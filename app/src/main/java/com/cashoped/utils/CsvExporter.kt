package com.cashoped.utils

import android.content.Context
import com.cashoped.model.Transaction
import java.io.File
import java.io.FileWriter

object CsvExporter {

    fun exportTransactions(context: Context, transactions: List<Transaction>): Result<String> {
        return try {
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val file = File(exportDir, "cashoped_history_${System.currentTimeMillis()}.csv")
            FileWriter(file).use { writer ->
                writer.append("ID,Product,Category,Target,Amount,AdminFee,Total,PaymentMethod,Status,SerialNumber,CreatedAt\n")
                transactions.forEach { tx ->
                    val safeName = tx.productName.replace(",", " ")
                    val safeSn = (tx.serialNumber ?: "-").replace(",", " ")
                    writer.append(
                        "${tx.id},$safeName,${tx.category},${tx.targetId},${tx.amount}," +
                            "${tx.adminFee},${tx.totalAmount},${tx.paymentMethod},${tx.status}," +
                            "$safeSn,${DateFormatter.formatDateTime(tx.createdAt)}\n"
                    )
                }
            }
            Result.success(file.absolutePath)
        } catch (ex: Exception) {
            Result.failure(ex)
        }
    }
}
