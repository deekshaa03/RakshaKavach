package com.rakshakavachpro.presentation.dashboard

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.firebase.auth.FirebaseAuth
import com.rakshakavachpro.core.base.AuthViewModel
import com.rakshakavachpro.core.base.HistoryViewModel
import com.rakshakavachpro.data.model.PpeDatabase
import com.rakshakavachpro.databinding.ActivityDashboardBinding
import com.rakshakavachpro.presentation.auth.LoginActivity
import com.rakshakavachpro.presentation.checklist.ChecklistActivity
import com.rakshakavachpro.presentation.history.HistoryActivity
import com.rakshakavachpro.presentation.incident.IncidentReportActivity
import com.rakshakavachpro.presentation.ppe.PpeRecommendationActivity
import com.rakshakavachpro.presentation.settings.SettingsActivity
import com.rakshakavachpro.presentation.sos.SosActivity
import com.rakshakavachpro.workers.NotificationHelper

class DashboardActivity : AppCompatActivity() {
    private lateinit var b: ActivityDashboardBinding
    private val authVm: AuthViewModel by viewModels()
    private val histVm: HistoryViewModel by viewModels()
    private lateinit var tipsAdapter: SafetyTipAdapter

    private val notifLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) {}

    override fun onCreate(s: Bundle?) {
        super.onCreate(s)
        b = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(b.root)
        requestNotifPermission()
        setupUser()
        setupTips()
        setupQuickActions()
        setupStats()
        setupNavigation()
    }

    override fun onResume() {
        super.onResume()
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        histVm.load(uid)
    }

    private fun requestNotifPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED)
            notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }

    private fun setupUser() {
        val user = FirebaseAuth.getInstance().currentUser
        user?.let {
            val uid = it.uid
            authVm.loadProfile(uid)
        }
        authVm.userProfile.observe(this) { profile ->
            profile?.let {
                val name = it.name.ifEmpty { user?.email?.substringBefore("@") ?: "Worker" }
                b.tvUserName.text = name
                b.tvOrganization.text = it.organization.ifEmpty { "Safety Professional" }
                b.tvAvatarInitials.text = it.avatarInitials.ifEmpty {
                    name.split(" ").take(2).joinToString("") { w -> w.take(1).uppercase() }
                }
            }
        }
    }

    private fun setupTips() {
        tipsAdapter = SafetyTipAdapter(PpeDatabase.safetyTips)
        b.vpSafetyTips.adapter = tipsAdapter
        b.dotsIndicator.attachTo(b.vpSafetyTips)
        // Auto-scroll tips
        val handler = android.os.Handler(android.os.Looper.getMainLooper())
        val runnable = object : Runnable {
            override fun run() {
                val next = (b.vpSafetyTips.currentItem + 1) % PpeDatabase.safetyTips.size
                b.vpSafetyTips.setCurrentItem(next, true)
                handler.postDelayed(this, 4000)
            }
        }
        handler.postDelayed(runnable, 4000)
    }

    private fun setupStats() {
        histVm.audits.observe(this) { _ ->
            val stats = histVm.getStats()
            b.tvTotalAudits.text = stats.totalAudits.toString()
            b.tvAvgScore.text = "${stats.avgSafetyScore}%"
            b.tvHighRisk.text = stats.highRiskCount.toString()
            b.tvIncidents.text = stats.totalIncidents.toString()
            b.tvWeekAudits.text = stats.thisWeekAudits.toString()
            val scoreColor = when {
                stats.avgSafetyScore >= 80 -> 0xFF00C853.toInt()
                stats.avgSafetyScore >= 60 -> 0xFFFF8C00.toInt()
                else -> 0xFFFF1744.toInt()
            }
            b.tvAvgScore.setTextColor(scoreColor)
        }
    }

    private fun setupQuickActions() {
        b.cardStartAudit.setOnClickListener { startActivity(Intent(this, ChecklistActivity::class.java)) }
        b.cardPpeRecommend.setOnClickListener { startActivity(Intent(this, PpeRecommendationActivity::class.java)) }
        b.cardReportIncident.setOnClickListener { startActivity(Intent(this, IncidentReportActivity::class.java)) }
        b.cardViewHistory.setOnClickListener { startActivity(Intent(this, HistoryActivity::class.java)) }
        b.cardSos.setOnClickListener { startActivity(Intent(this, SosActivity::class.java)) }
        b.ivSettings.setOnClickListener { startActivity(Intent(this, SettingsActivity::class.java)) }
        b.btnNotification.setOnClickListener {
            NotificationHelper(this).sendDailyReminder()
            Toast.makeText(this, "Safety reminder sent!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupNavigation() {
        b.btnLogout.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Logout") { _, _ ->
                    authVm.logout()
                    startActivity(Intent(this, LoginActivity::class.java))
                    finishAffinity()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }
}
