package com.cashoped.ui.notifications

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.cashoped.CashopedApp
import com.cashoped.databinding.ActivityNotificationsBinding
import com.cashoped.databinding.ItemNotificationBinding
import com.cashoped.model.AppNotification
import com.cashoped.utils.DateFormatter
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class NotificationsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityNotificationsBinding
    private val app by lazy { application as CashopedApp }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNotificationsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener { finish() }
        val adapter = NotificationAdapter(emptyList())
        binding.rvNotifications.layoutManager = LinearLayoutManager(this)
        binding.rvNotifications.adapter = adapter

        binding.btnMarkAllRead.setOnClickListener {
            lifecycleScope.launch { app.database.notificationDao().markAllRead() }
        }

        lifecycleScope.launch {
            app.database.notificationDao().observeAll().collectLatest { list ->
                adapter.submitList(list)
                binding.layoutEmptyNotif.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
                binding.rvNotifications.visibility = if (list.isEmpty()) View.GONE else View.VISIBLE
            }
        }
    }

    private class NotificationAdapter(
        private var items: List<AppNotification>
    ) : RecyclerView.Adapter<NotificationAdapter.VH>() {

        class VH(val binding: ItemNotificationBinding) : RecyclerView.ViewHolder(binding.root)

        fun submitList(newItems: List<AppNotification>) {
            items = newItems
            notifyDataSetChanged()
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val binding = ItemNotificationBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return VH(binding)
        }

        override fun getItemCount(): Int = items.size

        override fun onBindViewHolder(holder: VH, position: Int) {
            val item = items[position]
            holder.binding.tvNotifTitle.text = item.title
            holder.binding.tvNotifBody.text = item.body
            holder.binding.tvNotifTime.text = DateFormatter.formatDateTime(item.createdAt)
        }
    }
}
