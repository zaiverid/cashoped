package com.cashoped.ui.ppob

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.cashoped.databinding.ItemPpobProductBinding
import com.cashoped.model.Product
import com.cashoped.utils.CurrencyFormatter

class PpobAdapter(
    private var items: List<Product>,
    private val onClick: (Product) -> Unit
) : RecyclerView.Adapter<PpobAdapter.VH>() {

    class VH(val binding: ItemPpobProductBinding) : RecyclerView.ViewHolder(binding.root)

    fun submitList(newItems: List<Product>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemPpobProductBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        holder.binding.tvPpobOperator.text = item.brand
        holder.binding.tvPpobName.text = item.name
        holder.binding.tvPpobPrice.text = if (item.price > 0L) {
            CurrencyFormatter.formatIdr(item.price)
        } else {
            CurrencyFormatter.formatIdr(item.adminFee)
        }
        holder.itemView.setOnClickListener { onClick(item) }
    }
}
