package com.rakshakavachpro.presentation.auth

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.rakshakavachpro.core.base.AuthViewModel
import com.rakshakavachpro.core.base.UiState
import com.rakshakavachpro.databinding.ActivityLoginBinding
import com.rakshakavachpro.presentation.dashboard.DashboardActivity
import com.rakshakavachpro.utils.*

class LoginActivity : AppCompatActivity() {
    private lateinit var b: ActivityLoginBinding
    private val vm: AuthViewModel by viewModels()

    override fun onCreate(s: Bundle?) {
        super.onCreate(s)
        b = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(b.root)
        setupObservers()
        b.btnLogin.setOnClickListener { attemptLogin() }
        b.tvSignup.setOnClickListener { startActivity(Intent(this, SignupActivity::class.java)) }
        b.tvForgotPassword.setOnClickListener { toast("Password reset coming soon") }
    }

    private fun attemptLogin() {
        val email = b.etEmail.text.toString().trim()
        val pass = b.etPassword.text.toString().trim()
        b.tilEmail.error = null; b.tilPassword.error = null
        when {
            email.isEmpty() -> { b.tilEmail.error = "Email required"; return }
            !email.isValidEmail() -> { b.tilEmail.error = "Invalid email"; return }
            pass.isEmpty() -> { b.tilPassword.error = "Password required"; return }
            !pass.isValidPassword() -> { b.tilPassword.error = "Min 6 characters"; return }
            else -> vm.login(email, pass)
        }
    }

    private fun setupObservers() {
        vm.authState.observe(this) { state ->
            when (state) {
                is UiState.Loading -> { b.btnLogin.isEnabled=false; b.progressBar.show() }
                is UiState.Success -> {
                    b.progressBar.hide()
                    startActivity(Intent(this, DashboardActivity::class.java))
                    finish()
                }
                is UiState.Error -> {
                    b.progressBar.hide(); b.btnLogin.isEnabled=true
                    b.root.snack("❌ ${state.message}")
                    vm.resetState()
                }
                else -> {}
            }
        }
    }
}
