package com.cashoped.ui.payment

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.cashoped.R
import com.cashoped.databinding.ItemPaymentMethodBinding
import com.cashoped.model.PaymentMethod
import com.cashoped.utils.CurrencyFormatter

class PaymentMethodAdapter(
    private val items: List<PaymentMethod>,
    private val onSelect: (PaymentMethod) -> Unit
) : RecyclerView.Adapter<PaymentMethodAdapter.VH>() {

    private var selectedCode: String = items.firstOrNull()?.code ?: "BALANCE"

    class VH(val binding: ItemPaymentMethodBinding) : RecyclerView.ViewHolder(binding.root)

    fun getSelected(): PaymentMethod = items.first { it.code == selectedCode }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemPaymentMethodBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val method = items[position]
        val ctx = holder.itemView.context
        val isSelected = method.code == selectedCode

        holder.binding.rbMethod.isChecked = isSelected
        holder.binding.tvMethodName.setText(method.nameResId)
        holder.binding.tvMethodFee.text = if (method.fee == 0L) "" else "+ ${CurrencyFormatter.formatIdr(method.fee)}"

        holder.binding.cardPaymentMethod.strokeColor = ContextCompat.getColor(
            ctx,
            if (isSelected) R.color.cashoped_primary else R.color.cashoped_divider
        )

        holder.itemView.setOnClickListener {
            selectedCode = method.code
            notifyDataSetChanged()
            onSelect(method)
        }
    }
}
