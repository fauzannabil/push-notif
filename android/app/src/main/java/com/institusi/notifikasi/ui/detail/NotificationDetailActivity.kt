package com.institusi.notifikasi.ui.detail

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.institusi.notifikasi.data.local.AppDatabase
import com.institusi.notifikasi.data.repository.NotificationRepository
import com.institusi.notifikasi.databinding.ActivityNotificationDetailBinding
import kotlinx.coroutines.launch

class NotificationDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityNotificationDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNotificationDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)

        val notificationId = intent.getIntExtra("notification_id", -1)
        if (notificationId == -1) {
            finish()
            return
        }

        val repo = NotificationRepository(this)
        val dao = AppDatabase.getInstance(this).notificationDao()

        lifecycleScope.launch {
            // Tandai dibaca (server + lokal) begitu detail dibuka
            repo.markAsRead(notificationId)

            val item = dao.getById(notificationId)
            item?.let {
                binding.tvTitle.text = it.title
                binding.tvBody.text = it.body
                binding.tvTime.text = it.createdAt
            }
        }
    }
}
