package com.institusi.notifikasi.ui.inbox

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.institusi.notifikasi.data.repository.NotificationRepository
import com.institusi.notifikasi.databinding.ActivityInboxBinding
import com.institusi.notifikasi.ui.detail.NotificationDetailActivity
import kotlinx.coroutines.launch

/**
 * Layar utama: daftar notifikasi (inbox), mirip WhatsApp chat list.
 * Data ditampilkan dari Room (offline-first) dan disinkron dari server saat:
 * - Activity dibuka
 * - Pull-to-refresh
 * - Push baru masuk (lihat MyFirebaseMessagingService)
 */
class InboxActivity : AppCompatActivity() {

    private lateinit var binding: ActivityInboxBinding
    private lateinit var repository: NotificationRepository
    private lateinit var adapter: NotificationAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityInboxBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)

        repository = NotificationRepository(this)

        adapter = NotificationAdapter { item ->
            lifecycleScope.launch { repository.markAsRead(item.id) }
            startActivity(
                Intent(this, NotificationDetailActivity::class.java)
                    .putExtra("notification_id", item.id)
            )
        }

        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter

        binding.swipeRefresh.setOnRefreshListener { refresh() }

        // Amati perubahan data lokal secara realtime
        lifecycleScope.launch {
            repository.observeInbox().collect { list ->
                adapter.submitList(list)
            }
        }

        refresh()
    }

    private fun refresh() {
        binding.swipeRefresh.isRefreshing = true
        lifecycleScope.launch {
            try {
                repository.syncFromServer()
            } finally {
                binding.swipeRefresh.isRefreshing = false
            }
        }
    }
}
