package com.rakshakavachpro.presentation.result

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.rakshakavachpro.databinding.ActivityResultBinding
import com.rakshakavachpro.presentation.dashboard.DashboardActivity
import com.rakshakavachpro.utils.*

class ResultActivity : AppCompatActivity() {
    private lateinit var b: ActivityResultBinding
    override fun onCreate(s: Bundle?) {
        super.onCreate(s)
        b = ActivityResultBinding.inflate(layoutInflater)
        setContentView(b.root)
        val score = intent.getIntExtra(Constants.KEY_RISK_SCORE, 0)
        val level = intent.getStringExtra(Constants.KEY_RISK_LEVEL) ?: "Safe"
        val safety = intent.getIntExtra(Constants.KEY_SAFETY_SCORE, 100)
        val helmet = intent.getBooleanExtra(Constants.KEY_HELMET, true)
        val gloves = intent.getBooleanExtra(Constants.KEY_GLOVES, true)
        val boots  = intent.getBooleanExtra(Constants.KEY_BOOTS, true)
        val goggles = intent.getBooleanExtra(Constants.KEY_GOGGLES, true)
        val location = intent.getStringExtra(Constants.KEY_LOCATION) ?: ""
        val workType = intent.getStringExtra(Constants.KEY_WORK_TYPE) ?: ""
        display(score, level, safety, helmet, gloves, boots, goggles, location, workType)
        b.btnDashboard.setOnClickListener {
            startActivity(Intent(this, DashboardActivity::class.java).apply { flags=Intent.FLAG_ACTIVITY_CLEAR_TOP })
            finish()
        }
        b.btnNewAudit.setOnClickListener { finish() }
    }

    private fun display(score: Int, level: String, safety: Int, helmet: Boolean, gloves: Boolean,
                        boots: Boolean, goggles: Boolean, loc: String, work: String) {
        b.tvEmoji.text = RiskEngine.emoji(level)
        b.tvRiskLevel.text = "$level Risk"
        b.tvRiskScore.text = "Risk Score: $score / 100"
        b.tvSafetyScore.text = "Safety Score: $safety%"
        b.progressSafety.progress = safety
        if (loc.isNotEmpty()) b.tvLocation.text = "📍 $loc"
        if (work.isNotEmpty()) b.tvWorkType.text = "💼 $work"
        val col = RiskEngine.color(level)
        b.cardHeader.setCardBackgroundColor(col)
        b.progressSafety.progressTintList = android.content.res.ColorStateList.valueOf(col)
        val msg = when(level) {
            "Safe","Low" -> "✅ Excellent! All PPE requirements met. You're cleared to work safely."
            "Medium" -> "⚠️ Some PPE missing. Equip all required gear before starting work."
            "High" -> "🔴 HIGH RISK: Multiple PPE items missing. Do not start work until compliant."
            "Critical" -> "🚨 CRITICAL: Stop work immediately! Severe safety violations detected."
            else -> "Safety check complete."
        }
        b.tvMessage.text = msg
        b.tvHelmet.text  = if (helmet) "✅ Safety Helmet" else "❌ Safety Helmet"
        b.tvGloves.text  = if (gloves) "✅ Gloves" else "❌ Gloves"
        b.tvBoots.text   = if (boots)  "✅ Safety Boots" else "❌ Safety Boots"
        b.tvGoggles.text = if (goggles)"✅ Goggles" else "❌ Goggles"
        val missing = mutableListOf<String>()
        if (!helmet) missing.add("Helmet (+40)"); if (!gloves) missing.add("Gloves (+20)")
        if (!boots) missing.add("Boots (+20)"); if (!goggles) missing.add("Goggles (+20)")
        b.tvMissing.text = if (missing.isEmpty()) "All PPE compliant ✅" else "Missing: ${missing.joinToString(", ")}"
    }
}
