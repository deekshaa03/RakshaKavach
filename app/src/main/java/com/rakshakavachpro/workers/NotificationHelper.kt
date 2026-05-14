package com.rakshakavachpro.workers

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.rakshakavachpro.R
import com.rakshakavachpro.utils.Constants

class NotificationHelper(private val ctx: Context) {
    init { createChannel() }
    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val ch = NotificationChannel(Constants.CHANNEL_ID, Constants.CHANNEL_NAME, NotificationManager.IMPORTANCE_HIGH)
            (ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).createNotificationChannel(ch)
        }
    }
    fun sendSafetyAlert(level: String, score: Int) {
        val (title, msg) = when(level) {
            "Critical","High" -> "🚨 $level Risk!" to "Score: $score. Immediate action required!"
            "Medium" -> "⚠️ Medium Risk" to "Score: $score. Some PPE missing."
            else -> "✅ Safety Check Done" to "Score: $score. All clear!"
        }
        notify(1001, title, msg)
    }
    fun sendIncidentAlert(type: String) = notify(1002, "📋 Incident Reported", "$type incident filed successfully.")
    fun sendDailyReminder() = notify(1003, "⛑️ Daily Safety Check", "Don't forget your PPE check before starting work!")
    private fun notify(id: Int, title: String, msg: String) {
        val n = NotificationCompat.Builder(ctx, Constants.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_shield)
            .setContentTitle(title).setContentText(msg)
            .setStyle(NotificationCompat.BigTextStyle().bigText(msg))
            .setPriority(NotificationCompat.PRIORITY_HIGH).setAutoCancel(true).build()
        try { NotificationManagerCompat.from(ctx).notify(id, n) } catch (e: SecurityException) {}
    }
}

class NotificationReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, i: Intent) { NotificationHelper(ctx).sendDailyReminder() }
}
