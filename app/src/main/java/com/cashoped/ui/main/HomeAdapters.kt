package com.cashoped.ui.main

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.cashoped.R
import com.cashoped.databinding.ItemCategoryGridBinding
import com.cashoped.databinding.ItemProductHorizontalBinding
import com.cashoped.databinding.ItemPromoBannerBinding
import com.cashoped.model.Product
import com.cashoped.utils.CurrencyFormatter

data class ServiceCategoryItem(
    val code: String,
    val titleResId: Int,
    val iconResId: Int
)

data class PromoBannerUi(
    val titleResId: Int,
    val descResId: Int,
    val imageResId: Int,
    val isDarkOverlay: Boolean,
    val actionRoute: String
)

class PromoBannerAdapter(
    private val items: List<PromoBannerUi>,
    private val onClick: (PromoBannerUi) -> Unit
) : RecyclerView.Adapter<PromoBannerAdapter.VH>() {

    class VH(val binding: ItemPromoBannerBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemPromoBannerBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        val ctx: Context = holder.itemView.context
        holder.binding.ivBannerImage.setImageResource(item.imageResId)
        holder.binding.tvBannerTitle.setText(item.titleResId)
        holder.binding.tvBannerDesc.setText(item.descResId)

        val textColor = ContextCompat.getColor(
            ctx,
            if (item.isDarkOverlay) R.color.cashoped_on_primary else R.color.cashoped_text_primary
        )
        holder.binding.tvBannerTitle.setTextColor(textColor)
        holder.binding.tvBannerDesc.setTextColor(textColor)
        holder.itemView.setOnClickListener { onClick(item) }
    }
}

class CategoryGridAdapter(
    private val items: List<ServiceCategoryItem>,
    private val onClick: (ServiceCategoryItem) -> Unit
) : RecyclerView.Adapter<CategoryGridAdapter.VH>() {

    class VH(val binding: ItemCategoryGridBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemCategoryGridBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        holder.binding.ivCategoryIcon.setImageResource(item.iconResId)
        holder.binding.tvCategoryTitle.setText(item.titleResId)
        holder.itemView.setOnClickListener { onClick(item) }
    }
}

class HorizontalProductAdapter(
    private var items: List<Product>,
    private val onClick: (Product) -> Unit
) : RecyclerView.Adapter<HorizontalProductAdapter.VH>() {

    class VH(val binding: ItemProductHorizontalBinding) : RecyclerView.ViewHolder(binding.root)

    fun submitList(newItems: List<Product>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemProductHorizontalBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        holder.binding.tvProductBrand.text = item.brand
        holder.binding.tvProductName.text = item.name
        holder.binding.tvProductPrice.text = CurrencyFormatter.formatIdr(item.price)
        holder.itemView.setOnClickListener { onClick(item) }
    }
}
