package com.rakshakavachpro.utils

import android.content.Context
import android.view.View
import android.widget.Toast
import com.google.android.material.snackbar.Snackbar
import java.text.SimpleDateFormat
import java.util.*

fun View.show() { visibility = View.VISIBLE }
fun View.hide() { visibility = View.GONE }
fun View.invisible() { visibility = View.INVISIBLE }
fun Context.toast(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
fun View.snack(msg: String, duration: Int = Snackbar.LENGTH_LONG) =
    Snackbar.make(this, msg, duration).show()

fun Long.toFormattedDate(): String =
    SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(this))
fun Long.toShortDate(): String =
    SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(this))
fun Long.toTimeAgo(): String {
    val diff = System.currentTimeMillis() - this
    return when {
        diff < 60_000 -> "Just now"
        diff < 3_600_000 -> "${diff/60_000}m ago"
        diff < 86_400_000 -> "${diff/3_600_000}h ago"
        diff < 604_800_000 -> "${diff/86_400_000}d ago"
        else -> toShortDate()
    }
}

fun String.isValidEmail() = android.util.Patterns.EMAIL_ADDRESS.matcher(this).matches()
fun String.isValidPassword() = length >= 6
fun String.isValidPhone() = matches(Regex("^[+]?[0-9]{10,13}$"))

object Constants {
    const val KEY_RISK_SCORE = "risk_score"
    const val KEY_RISK_LEVEL = "risk_level"
    const val KEY_HELMET = "helmet_worn"
    const val KEY_GLOVES = "gloves_worn"
    const val KEY_BOOTS = "boots_worn"
    const val KEY_GOGGLES = "goggles_worn"
    const val KEY_LOCATION = "location"
    const val KEY_WORK_TYPE = "work_type"
    const val KEY_SAFETY_SCORE = "safety_score"
    const val CHANNEL_ID = "raksha_kavach_pro"
    const val CHANNEL_NAME = "Raksha Kavach Safety Alerts"
    const val PREF_DARK_MODE = "dark_mode"
    const val PREF_NOTIFICATIONS = "notifications_enabled"
    const val PREF_EMERGENCY_CONTACT = "emergency_contact"
}

object RiskEngine {
    fun calculate(helmet: Boolean, gloves: Boolean, boots: Boolean, goggles: Boolean,
                  extraPpe: Map<String, Boolean> = emptyMap()): Int {
        var score = 0
        if (!helmet) score += 40
        if (!gloves) score += 20
        if (!boots) score += 20
        if (!goggles) score += 20
        extraPpe.values.count { !it }.let { missing -> score += missing * 15 }
        return score.coerceAtMost(100)
    }

    fun level(score: Int) = when {
        score == 0 -> "Safe"
        score <= 20 -> "Low"
        score <= 50 -> "Medium"
        score <= 80 -> "High"
        else -> "Critical"
    }

    fun safetyScore(riskScore: Int) = (100 - riskScore).coerceIn(0, 100)

    fun emoji(level: String) = when(level) {
        "Safe" -> "✅"; "Low" -> "🟡"; "Medium" -> "🟠"; "High" -> "🔴"; "Critical" -> "🚨"; else -> "✅"
    }
    fun color(level: String) = when(level) {
        "Safe" -> 0xFF00C853.toInt()
        "Low" -> 0xFF8BC34A.toInt()
        "Medium" -> 0xFFFF8C00.toInt()
        "High" -> 0xFFFF1744.toInt()
        "Critical" -> 0xFF9C0000.toInt()
        else -> 0xFF00C853.toInt()
    }
}
