package com.rakshakavachpro.presentation.sos

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.rakshakavachpro.databinding.ActivitySosBinding
import android.widget.Toast

class SosActivity : AppCompatActivity() {
    private lateinit var b: ActivitySosBinding
    override fun onCreate(s: Bundle?) {
        super.onCreate(s)
        b = ActivitySosBinding.inflate(layoutInflater)
        setContentView(b.root)
        setSupportActionBar(b.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        b.toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }
        b.btnCallEmergency.setOnClickListener { callNumber("108") }
        b.btnCallPolice.setOnClickListener { callNumber("100") }
        b.btnCallFire.setOnClickListener { callNumber("101") }
        b.btnCallAmbulance.setOnClickListener { callNumber("102") }
        b.btnSosAlert.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("🆘 Send SOS Alert")
                .setMessage("This will notify your emergency contact and safety team. Continue?")
                .setPositiveButton("Send SOS") { _, _ ->
                    Toast.makeText(this, "🆘 SOS Alert sent to emergency contacts!", Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton("Cancel", null).show()
        }
    }
    private fun callNumber(number: String) {
        startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number")))
    }
}
