package com.rakshakavachpro.presentation.auth

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.rakshakavachpro.core.base.AuthViewModel
import com.rakshakavachpro.core.base.UiState
import com.rakshakavachpro.databinding.ActivitySignupBinding
import com.rakshakavachpro.presentation.dashboard.DashboardActivity
import com.rakshakavachpro.utils.*

class SignupActivity : AppCompatActivity() {
    private lateinit var b: ActivitySignupBinding
    private val vm: AuthViewModel by viewModels()

    override fun onCreate(s: Bundle?) {
        super.onCreate(s)
        b = ActivitySignupBinding.inflate(layoutInflater)
        setContentView(b.root)
        setupObservers()
        b.btnSignup.setOnClickListener { attemptSignup() }
        b.tvLogin.setOnClickListener { finish() }
    }

    private fun attemptSignup() {
        val name = b.etName.text.toString().trim()
        val email = b.etEmail.text.toString().trim()
        val org = b.etOrganization.text.toString().trim()
        val phone = b.etPhone.text.toString().trim()
        val pass = b.etPassword.text.toString().trim()
        val confirm = b.etConfirmPassword.text.toString().trim()
        clearErrors()
        when {
            name.isEmpty() -> { b.tilName.error="Name required"; return }
            name.length < 2 -> { b.tilName.error="Name too short"; return }
            email.isEmpty() -> { b.tilEmail.error="Email required"; return }
            !email.isValidEmail() -> { b.tilEmail.error="Invalid email"; return }
            org.isEmpty() -> { b.tilOrganization.error="Organization required"; return }
            pass.isEmpty() -> { b.tilPassword.error="Password required"; return }
            !pass.isValidPassword() -> { b.tilPassword.error="Min 6 characters"; return }
            pass != confirm -> { b.tilConfirmPassword.error="Passwords don't match"; return }
            else -> vm.signup(name, email, pass, org, phone)
        }
    }

    private fun clearErrors() {
        b.tilName.error=null; b.tilEmail.error=null; b.tilOrganization.error=null
        b.tilPhone.error=null; b.tilPassword.error=null; b.tilConfirmPassword.error=null
    }

    private fun setupObservers() {
        vm.authState.observe(this) { state ->
            when (state) {
                is UiState.Loading -> { b.btnSignup.isEnabled=false; b.progressBar.show() }
                is UiState.Success -> {
                    b.progressBar.hide()
                    startActivity(Intent(this, DashboardActivity::class.java))
                    finishAffinity()
                }
                is UiState.Error -> {
                    b.progressBar.hide(); b.btnSignup.isEnabled=true
                    b.root.snack("❌ ${state.message}")
                    vm.resetState()
                }
                else -> {}
            }
        }
    }
}
