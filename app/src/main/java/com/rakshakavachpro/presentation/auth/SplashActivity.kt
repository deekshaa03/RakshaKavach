package com.rakshakavachpro.presentation.auth

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.rakshakavachpro.databinding.ActivitySplashBinding
import com.rakshakavachpro.presentation.dashboard.DashboardActivity

@SuppressLint("CustomSplashScreen")
class SplashActivity : AppCompatActivity() {
    private lateinit var b: ActivitySplashBinding
    override fun onCreate(s: Bundle?) {
        super.onCreate(s)
        b = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(b.root)
        Handler(Looper.getMainLooper()).postDelayed({
            val dest = if (FirebaseAuth.getInstance().currentUser != null)
                DashboardActivity::class.java else LoginActivity::class.java
            startActivity(Intent(this, dest))
            finish()
        }, 2500)
    }
}
