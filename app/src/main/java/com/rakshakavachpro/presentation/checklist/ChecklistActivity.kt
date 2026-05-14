package com.rakshakavachpro.presentation.checklist

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.rakshakavachpro.core.base.ChecklistViewModel
import com.rakshakavachpro.core.base.UiState
import com.rakshakavachpro.databinding.ActivityChecklistBinding
import com.rakshakavachpro.presentation.result.ResultActivity
import com.rakshakavachpro.utils.*
import com.rakshakavachpro.workers.NotificationHelper

class ChecklistActivity : AppCompatActivity() {
    private lateinit var b: ActivityChecklistBinding
    private val vm: ChecklistViewModel by viewModels()

    override fun onCreate(s: Bundle?) {
        super.onCreate(s)
        b = ActivityChecklistBinding.inflate(layoutInflater)
        setContentView(b.root)
        setSupportActionBar(b.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        b.toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }
        setupSwitches()
        setupSubmit()
        setupObservers()
    }

    private fun setupSwitches() {
        fun update() {
            val score = vm.getRiskScore()
            val level = vm.getRiskLevel()
            b.tvLiveScore.text = "Risk Score: $score"
            b.tvLiveLevel.text = level
            val col = RiskEngine.color(level)
            b.tvLiveLevel.setTextColor(col)
            b.progressRisk.progress = score
            b.progressRisk.progressTintList = android.content.res.ColorStateList.valueOf(col)
        }
        b.switchHelmet.setOnCheckedChangeListener  { _, c -> vm.helmetWorn.value=c; update() }
        b.switchGloves.setOnCheckedChangeListener  { _, c -> vm.glovesWorn.value=c; update() }
        b.switchBoots.setOnCheckedChangeListener   { _, c -> vm.bootsWorn.value=c;  update() }
        b.switchGoggles.setOnCheckedChangeListener { _, c -> vm.gogglesWorn.value=c; update() }
        update()
    }

    private fun setupSubmit() {
        b.btnSubmit.setOnClickListener {
            val loc = b.etLocation.text.toString().trim()
            val notes = b.etNotes.text.toString().trim()
            if (loc.isEmpty()) { b.tilLocation.error="Location required"; return@setOnClickListener }
            b.tilLocation.error = null
            val user = FirebaseAuth.getInstance().currentUser ?: return@setOnClickListener
            val name = user.displayName ?: user.email?.substringBefore("@") ?: "Worker"
            vm.selectedWorkType = b.etWorkType.text.toString().trim()
            vm.submit(user.uid, name, loc, notes)
        }
    }

    private fun setupObservers() {
        vm.saveState.observe(this) { state ->
            when (state) {
                is UiState.Loading -> { b.btnSubmit.isEnabled=false; b.progressBar.show() }
                is UiState.Success -> {
                    b.progressBar.hide()
                    val score = vm.getRiskScore()
                    val level = vm.getRiskLevel()
                    NotificationHelper(this).sendSafetyAlert(level, score)
                    startActivity(Intent(this, ResultActivity::class.java).apply {
                        putExtra(Constants.KEY_RISK_SCORE, score)
                        putExtra(Constants.KEY_RISK_LEVEL, level)
                        putExtra(Constants.KEY_SAFETY_SCORE, vm.getSafetyScore())
                        putExtra(Constants.KEY_HELMET, vm.helmetWorn.value ?: true)
                        putExtra(Constants.KEY_GLOVES, vm.glovesWorn.value ?: true)
                        putExtra(Constants.KEY_BOOTS, vm.bootsWorn.value ?: true)
                        putExtra(Constants.KEY_GOGGLES, vm.gogglesWorn.value ?: true)
                        putExtra(Constants.KEY_LOCATION, b.etLocation.text.toString())
                        putExtra(Constants.KEY_WORK_TYPE, vm.selectedWorkType)
                    })
                    finish()
                }
                is UiState.Error -> {
                    b.progressBar.hide(); b.btnSubmit.isEnabled=true
                    b.root.snack("❌ ${state.message}")
                }
                else -> {}
            }
        }
    }
}
