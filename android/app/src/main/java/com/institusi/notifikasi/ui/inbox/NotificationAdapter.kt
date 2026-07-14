package com.institusi.notifikasi.ui.inbox

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.institusi.notifikasi.data.local.NotificationEntity
import com.institusi.notifikasi.databinding.ItemNotificationBinding

class NotificationAdapter(
    private val onClick: (NotificationEntity) -> Unit
) : ListAdapter<NotificationEntity, NotificationAdapter.ViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemNotificationBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) = holder.bind(getItem(position))

    inner class ViewHolder(private val binding: ItemNotificationBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: NotificationEntity) {
            binding.tvTitle.text = item.title
            binding.tvBody.text = item.body
            binding.tvTime.text = item.createdAt
            binding.unreadDot.visibility = if (item.status == "read") View.INVISIBLE else View.VISIBLE
            binding.root.setOnClickListener { onClick(item) }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<NotificationEntity>() {
        override fun areItemsTheSame(a: NotificationEntity, b: NotificationEntity) = a.id == b.id
        override fun areContentsTheSame(a: NotificationEntity, b: NotificationEntity) = a == b
    }
}
