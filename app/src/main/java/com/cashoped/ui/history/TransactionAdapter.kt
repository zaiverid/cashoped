package com.cashoped.ui.history

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.cashoped.R
import com.cashoped.databinding.ItemTransactionBinding
import com.cashoped.model.Transaction
import com.cashoped.model.TransactionStatus
import com.cashoped.utils.CurrencyFormatter
import com.cashoped.utils.DateFormatter

class TransactionAdapter(
    private var items: List<Transaction>,
    private val onClick: (Transaction) -> Unit
) : RecyclerView.Adapter<TransactionAdapter.VH>() {

    class VH(val binding: ItemTransactionBinding) : RecyclerView.ViewHolder(binding.root)

    fun submitList(newItems: List<Transaction>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemTransactionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val tx = items[position]
        val ctx = holder.itemView.context

        holder.binding.tvTxProduct.text = tx.productName
        holder.binding.tvTxTarget.text = tx.targetId
        holder.binding.tvTxDate.text = DateFormatter.formatDateTime(tx.createdAt)
        holder.binding.tvTxTotal.text = CurrencyFormatter.formatIdr(tx.totalAmount)

        val (statusTextRes, colorRes, bgRes) = when (tx.status) {
            TransactionStatus.SUCCESS.name -> Triple(
                R.string.history_tab_success,
                R.color.cashoped_success,
                R.color.cashoped_success_bg
            )
            TransactionStatus.FAILED.name, TransactionStatus.EXPIRED.name -> Triple(
                R.string.history_tab_failed,
                R.color.cashoped_danger,
                R.color.cashoped_danger_bg
            )
            else -> Triple(
                R.string.history_tab_pending,
                R.color.cashoped_warning,
                R.color.cashoped_warning_bg
            )
        }

        holder.binding.tvTxStatus.setText(statusTextRes)
        holder.binding.tvTxStatus.setTextColor(ContextCompat.getColor(ctx, colorRes))
        holder.binding.tvTxStatus.background.setTint(ContextCompat.getColor(ctx, bgRes))
        holder.itemView.setOnClickListener { onClick(tx) }
    }
}
