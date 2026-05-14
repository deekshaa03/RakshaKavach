package com.rakshakavachpro.presentation.settings

import android.content.SharedPreferences
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.preference.PreferenceManager
import com.rakshakavachpro.databinding.ActivitySettingsBinding
import com.rakshakavachpro.utils.Constants
import com.rakshakavachpro.utils.toast

class SettingsActivity : AppCompatActivity() {
    private lateinit var b: ActivitySettingsBinding
    private lateinit var prefs: SharedPreferences

    override fun onCreate(s: Bundle?) {
        super.onCreate(s)
        b = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(b.root)
        setSupportActionBar(b.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        b.toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }
        prefs = PreferenceManager.getDefaultSharedPreferences(this)
        loadSettings()
        setupListeners()
    }

    private fun loadSettings() {
        b.switchDarkMode.isChecked = prefs.getBoolean(Constants.PREF_DARK_MODE, false)
        b.switchNotifications.isChecked = prefs.getBoolean(Constants.PREF_NOTIFICATIONS, true)
        b.etEmergencyContact.setText(prefs.getString(Constants.PREF_EMERGENCY_CONTACT, ""))
    }

    private fun setupListeners() {
        b.switchDarkMode.setOnCheckedChangeListener { _, checked ->
            prefs.edit().putBoolean(Constants.PREF_DARK_MODE, checked).apply()
            AppCompatDelegate.setDefaultNightMode(
                if (checked) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO)
        }
        b.switchNotifications.setOnCheckedChangeListener { _, checked ->
            prefs.edit().putBoolean(Constants.PREF_NOTIFICATIONS, checked).apply()
        }
        b.btnSaveContact.setOnClickListener {
            val contact = b.etEmergencyContact.text.toString().trim()
            prefs.edit().putString(Constants.PREF_EMERGENCY_CONTACT, contact).apply()
            toast("Emergency contact saved!")
        }
    }
}
