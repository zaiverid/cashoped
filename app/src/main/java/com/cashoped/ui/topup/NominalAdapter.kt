package com.cashoped.ui.topup

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.cashoped.R
import com.cashoped.databinding.ItemNominalGridBinding
import com.cashoped.model.Product
import com.cashoped.utils.CurrencyFormatter

class NominalAdapter(
    private var items: List<Product>,
    private val onSelect: (Product) -> Unit
) : RecyclerView.Adapter<NominalAdapter.VH>() {

    private var selectedSku: String? = null

    class VH(val binding: ItemNominalGridBinding) : RecyclerView.ViewHolder(binding.root)

    fun submitList(newItems: List<Product>, preselectSku: String? = null) {
        items = newItems
        if (preselectSku != null) selectedSku = preselectSku
        notifyDataSetChanged()
    }

    fun getSelected(): Product? = items.firstOrNull { it.sku == selectedSku }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemNominalGridBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        val ctx = holder.itemView.context
        val isSelected = item.sku == selectedSku

        holder.binding.tvNominalName.text = item.name
        holder.binding.tvNominalPrice.text = CurrencyFormatter.formatIdr(item.price)

        holder.binding.cardNominal.strokeColor = ContextCompat.getColor(
            ctx,
            if (isSelected) R.color.cashoped_primary else R.color.cashoped_divider
        )
        holder.binding.cardNominal.strokeWidth = if (isSelected) 4 else 2

        holder.itemView.setOnClickListener {
            selectedSku = item.sku
            notifyDataSetChanged()
            onSelect(item)
        }
    }
}
