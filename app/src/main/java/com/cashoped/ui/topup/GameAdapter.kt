package com.cashoped.ui.topup

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.cashoped.databinding.ItemGameGridBinding
import com.cashoped.model.Game

class GameAdapter(
    private var items: List<Game>,
    private val onClick: (Game) -> Unit
) : RecyclerView.Adapter<GameAdapter.VH>() {

    class VH(val binding: ItemGameGridBinding) : RecyclerView.ViewHolder(binding.root)

    fun submitList(newItems: List<Game>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemGameGridBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val game = items[position]
        holder.binding.tvGameName.text = game.name
        holder.binding.tvGamePublisher.text = game.publisher
        holder.itemView.setOnClickListener { onClick(game) }
    }
}
