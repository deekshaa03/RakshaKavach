package com.rakshakavachpro.presentation.incident

import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.rakshakavachpro.R
import com.rakshakavachpro.core.base.IncidentViewModel
import com.rakshakavachpro.core.base.UiState
import com.rakshakavachpro.workers.NotificationHelper
import com.rakshakavachpro.utils.snack
import android.view.View
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.ProgressBar
import com.google.android.material.switchmaterial.SwitchMaterial
import com.google.android.material.textfield.TextInputLayout
import com.google.android.material.textfield.TextInputEditText

class IncidentReportActivity : AppCompatActivity() {

    private val vm: IncidentViewModel by viewModels()

    // Views declared manually — no binding
    private lateinit var toolbar: androidx.appcompat.widget.Toolbar
    private lateinit var actvType: AutoCompleteTextView
    private lateinit var actvSeverity: AutoCompleteTextView
    private lateinit var etLocation: TextInputEditText
    private lateinit var etDescription: TextInputEditText
    private lateinit var etAction: TextInputEditText
    private lateinit var etWitnesses: TextInputEditText
    private lateinit var tilLocation: TextInputLayout
    private lateinit var tilDescription: TextInputLayout
    private lateinit var switchInjuries: SwitchMaterial
    private lateinit var progressBar: ProgressBar
    private lateinit var btnSubmit: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_incident_report)

        // Find all views by ID
        toolbar         = findViewById(R.id.toolbar)
        actvType        = findViewById(R.id.actvType)
        actvSeverity    = findViewById(R.id.actvSeverity)
        etLocation      = findViewById(R.id.etLocation)
        etDescription   = findViewById(R.id.etDescription)
        etAction        = findViewById(R.id.etAction)
        etWitnesses     = findViewById(R.id.etWitnesses)
        tilLocation     = findViewById(R.id.tilLocation)
        tilDescription  = findViewById(R.id.tilDescription)
        switchInjuries  = findViewById(R.id.switchInjuries)
        progressBar     = findViewById(R.id.progressBar)
        btnSubmit       = findViewById(R.id.btnSubmit)

        // Toolbar
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }

        setupDropdowns()
        setupObservers()

        btnSubmit.setOnClickListener { submitReport() }
    }

    private fun setupDropdowns() {
        val types = listOf(
            "Fall from Height", "Slip/Trip", "Equipment Failure",
            "Chemical Exposure", "Electrical Hazard", "Fire/Explosion",
            "Struck by Object", "Ergonomic Injury", "Near Miss",
            "Vehicle Incident", "Other"
        )
        val severities = listOf("Low", "Medium", "High", "Critical")

        actvType.setAdapter(
            ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, types)
        )
        actvSeverity.setAdapter(
            ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, severities)
        )
        actvSeverity.setText("Medium", false)
    }

    private fun submitReport() {
        val incidentType  = actvType.text?.toString()?.trim() ?: ""
        val location      = etLocation.text?.toString()?.trim() ?: ""
        val severity      = actvSeverity.text?.toString()?.trim().let {
            if (it.isNullOrEmpty()) "Medium" else it
        }
        val description   = etDescription.text?.toString()?.trim() ?: ""
        val action        = etAction.text?.toString()?.trim() ?: ""
        val witnesses     = etWitnesses.text?.toString()?.trim()?.toIntOrNull() ?: 0
        val injuries      = switchInjuries.isChecked

        // Validation
        if (incidentType.isEmpty()) {
            actvType.error = "Please select incident type"
            actvType.requestFocus()
            return
        }
        if (location.isEmpty()) {
            tilLocation.error = "Location is required"
            etLocation.requestFocus()
            return
        }
        if (description.isEmpty()) {
            tilDescription.error = "Please describe what happened"
            etDescription.requestFocus()
            return
        }

        tilLocation.error   = null
        tilDescription.error = null

        val user = FirebaseAuth.getInstance().currentUser
        if (user == null) {
            window.decorView.rootView.snack("Please log in again")
            return
        }

        val userName = user.displayName
            ?: user.email?.substringBefore("@")
            ?: "Worker"

        vm.submit(
            userId    = user.uid,
            name      = userName,
            type      = incidentType,
            desc      = description,
            loc       = location,
            severity  = severity,
            injuries  = injuries,
            action    = action,
            witnesses = witnesses
        )
    }

    private fun setupObservers() {
        vm.state.observe(this) { state ->
            when (state) {
                is UiState.Loading -> {
                    progressBar.visibility = View.VISIBLE
                    btnSubmit.isEnabled    = false
                    btnSubmit.text         = "Submitting..."
                }
                is UiState.Success -> {
                    progressBar.visibility = View.GONE
                    btnSubmit.isEnabled    = true
                    btnSubmit.text         = "SUBMIT INCIDENT REPORT"

                    try {
                        NotificationHelper(this).sendIncidentAlert(
                            actvType.text?.toString() ?: "Incident"
                        )
                    } catch (e: Exception) { /* ignore */ }

                    AlertDialog.Builder(this)
                        .setTitle("✅ Report Submitted")
                        .setMessage("Your incident report has been filed successfully. The safety team will review it within 24 hours.")
                        .setPositiveButton("OK") { dialog, _ ->
                            dialog.dismiss()
                            finish()
                        }
                        .setCancelable(false)
                        .show()
                }
                is UiState.Error -> {
                    progressBar.visibility = View.GONE
                    btnSubmit.isEnabled    = true
                    btnSubmit.text         = "SUBMIT INCIDENT REPORT"
                    window.decorView.rootView.snack("❌ ${state.message}")
                }
                else -> {
                    progressBar.visibility = View.GONE
                    btnSubmit.isEnabled    = true
                }
            }
        }
    }
}