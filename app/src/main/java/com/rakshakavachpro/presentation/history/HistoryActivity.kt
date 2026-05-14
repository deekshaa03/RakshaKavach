package com.rakshakavachpro.presentation.history

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.tabs.TabLayout
import com.google.firebase.auth.FirebaseAuth
import com.rakshakavachpro.core.base.HistoryViewModel
import com.rakshakavachpro.data.model.IncidentReport
import com.rakshakavachpro.data.model.SafetyAudit
import com.rakshakavachpro.databinding.ActivityHistoryBinding
import com.rakshakavachpro.databinding.ItemAuditBinding
import com.rakshakavachpro.databinding.ItemIncidentBinding
import com.rakshakavachpro.utils.*

class HistoryActivity : AppCompatActivity() {
    private lateinit var b: ActivityHistoryBinding
    private val vm: HistoryViewModel by viewModels()
    private lateinit var auditAdapter: AuditAdapter
    private lateinit var incidentAdapter: IncidentAdapter

    override fun onCreate(s: Bundle?) {
        super.onCreate(s)
        b = ActivityHistoryBinding.inflate(layoutInflater)
        setContentView(b.root)
        setSupportActionBar(b.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        b.toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }
        setupAdapters()
        setupTabs()
        setupObservers()
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        vm.load(uid)
    }

    private fun setupAdapters() {
        auditAdapter = AuditAdapter()
        incidentAdapter = IncidentAdapter()
        b.recyclerView.layoutManager = LinearLayoutManager(this)
        b.recyclerView.adapter = auditAdapter
    }

    private fun setupTabs() {
        b.tabLayout.addTab(b.tabLayout.newTab().setText("Audits"))
        b.tabLayout.addTab(b.tabLayout.newTab().setText("Incidents"))
        b.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(t: TabLayout.Tab) {
                b.recyclerView.adapter = if (t.position == 0) auditAdapter else incidentAdapter
                updateSummary()
            }
            override fun onTabUnselected(t: TabLayout.Tab) {}
            override fun onTabReselected(t: TabLayout.Tab) {}
        })
    }

    private fun setupObservers() {
        vm.loading.observe(this) { loading -> if (loading) b.progressBar.show() else b.progressBar.hide() }
        vm.audits.observe(this) { audits ->
            auditAdapter.submitList(audits)
            b.tvEmpty.visibility = if (audits.isEmpty() && b.tabLayout.selectedTabPosition==0) android.view.View.VISIBLE else android.view.View.GONE
            updateSummary()
        }
        vm.incidents.observe(this) { incidents ->
            incidentAdapter.submitList(incidents)
        }
    }

    private fun updateSummary() {
        val stats = vm.getStats()
        b.tvStat1.text = "Total: ${stats.totalAudits}"
        b.tvStat2.text = "Avg Score: ${stats.avgSafetyScore}%"
        b.tvStat3.text = "High Risk: ${stats.highRiskCount}"
    }
}

class AuditAdapter : ListAdapter<SafetyAudit, AuditAdapter.VH>(object : DiffUtil.ItemCallback<SafetyAudit>() {
    override fun areItemsTheSame(a: SafetyAudit, b: SafetyAudit) = a.id == b.id
    override fun areContentsTheSame(a: SafetyAudit, b: SafetyAudit) = a == b
}) {
    inner class VH(val b: ItemAuditBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(a: SafetyAudit) {
            b.tvDate.text = a.timestamp.toFormattedDate()
            b.tvLocation.text = "📍 ${a.location.ifEmpty{"N/A"}}"
            b.tvWorkType.text = if (a.workType.isNotEmpty()) "💼 ${a.workType}" else ""
            b.tvRiskLevel.text = a.riskLevel
            b.tvSafetyScore.text = "Safety: ${a.safetyScore}%"
            b.tvPpe.text = buildString {
                append(if (a.helmetWorn) "⛑️ " else "❌ ")
                append(if (a.glovesWorn) "🧤 " else "❌ ")
                append(if (a.bootsWorn)  "👢 " else "❌ ")
                append(if (a.gogglesWorn)"🥽" else "❌")
            }
            val col = RiskEngine.color(a.riskLevel)
            b.tvRiskLevel.setTextColor(col)
            b.viewBar.setBackgroundColor(col)
        }
    }
    override fun onCreateViewHolder(p: ViewGroup, t: Int) = VH(ItemAuditBinding.inflate(LayoutInflater.from(p.context), p, false))
    override fun onBindViewHolder(h: VH, pos: Int) = h.bind(getItem(pos))
}

class IncidentAdapter : ListAdapter<IncidentReport, IncidentAdapter.VH>(object : DiffUtil.ItemCallback<IncidentReport>() {
    override fun areItemsTheSame(a: IncidentReport, b: IncidentReport) = a.id == b.id
    override fun areContentsTheSame(a: IncidentReport, b: IncidentReport) = a == b
}) {
    inner class VH(val b: ItemIncidentBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(r: IncidentReport) {
            b.tvType.text = r.incidentType
            b.tvDate.text = r.timestamp.toTimeAgo()
            b.tvLocation.text = "📍 ${r.location}"
            b.tvDesc.text = r.description
            b.tvSeverity.text = r.severity
            b.tvStatus.text = r.status
            b.tvInjuries.text = if (r.injuriesReported) "⚠️ Injuries reported" else "No injuries"
            val col = when(r.severity) {
                "Critical" -> Color.parseColor("#9C0000"); "High" -> 0xFFFF1744.toInt()
                "Medium" -> 0xFFFF8C00.toInt(); else -> 0xFF00C853.toInt()
            }
            b.tvSeverity.setTextColor(col)
        }
    }
    override fun onCreateViewHolder(p: ViewGroup, t: Int) = VH(ItemIncidentBinding.inflate(LayoutInflater.from(p.context), p, false))
    override fun onBindViewHolder(h: VH, pos: Int) = h.bind(getItem(pos))
}
