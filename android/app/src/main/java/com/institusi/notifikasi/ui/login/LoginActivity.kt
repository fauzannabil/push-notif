package com.institusi.notifikasi.ui.login

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.institusi.notifikasi.api.RetrofitClient
import com.institusi.notifikasi.data.repository.NotificationRepository
import com.institusi.notifikasi.databinding.ActivityLoginBinding
import com.institusi.notifikasi.model.LoginRequest
import com.institusi.notifikasi.ui.inbox.InboxActivity
import com.institusi.notifikasi.util.SessionManager
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var session: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        session = SessionManager(this)

        // Sudah login sebelumnya -> langsung ke Inbox, tidak perlu login ulang
        if (session.isLoggedIn()) {
            goToInbox()
            return
        }

        binding.btnLogin.setOnClickListener { doLogin() }
    }

    private fun doLogin() {
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString()

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Email dan password wajib diisi", Toast.LENGTH_SHORT).show()
            return
        }

        binding.progressBar.visibility = android.view.View.VISIBLE
        binding.btnLogin.isEnabled = false

        lifecycleScope.launch {
            try {
                val api = RetrofitClient.create(this@LoginActivity)
                val response = api.login(LoginRequest(email, password))

                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    session.saveToken(body.token)
                    session.saveUserName(body.user.nama)

                    // Kirim FCM token yang sempat tertunda (jika ada) atau ambil token baru sekarang
                    val repo = NotificationRepository(this@LoginActivity)
                    val pending = session.getPendingFcmToken()
                    repo.registerDevice(pending)
                    session.clearPendingFcmToken()

                    goToInbox()
                } else {
                    Toast.makeText(this@LoginActivity, "Email atau password salah", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@LoginActivity, "Gagal terhubung ke server: ${e.message}", Toast.LENGTH_LONG).show()
            } finally {
                binding.progressBar.visibility = android.view.View.GONE
                binding.btnLogin.isEnabled = true
            }
        }
    }

    private fun goToInbox() {
        startActivity(Intent(this, InboxActivity::class.java))
        finish()
    }
}
