package com.rakshakavachpro.presentation.ppe

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.widget.NestedScrollView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.textfield.TextInputEditText
import com.rakshakavachpro.R
import com.rakshakavachpro.core.base.PpeViewModel
import com.rakshakavachpro.data.model.PpeItem
import com.rakshakavachpro.data.model.WorkProfile
import com.rakshakavachpro.databinding.ItemPpeItemBinding
import com.rakshakavachpro.databinding.ItemWorkProfileBinding

class PpeRecommendationActivity : AppCompatActivity() {

    private val vm: PpeViewModel by viewModels()
    private lateinit var profileAdapter: WorkProfileAdapter
    private lateinit var ppeAdapter: PpeItemAdapter

    // Views via findViewById
    private lateinit var toolbar: Toolbar
    private lateinit var layoutSearch: LinearLayout
    private lateinit var layoutDetail: NestedScrollView
    private lateinit var etSearch: TextInputEditText
    private lateinit var rvProfiles: RecyclerView
    private lateinit var rvPpeItems: RecyclerView
    private lateinit var tvProfileEmoji: TextView
    private lateinit var tvProfileTitle: TextView
    private lateinit var tvProfileDesc: TextView
    private lateinit var tvRiskLevel: TextView
    private lateinit var tvHazards: TextView
    private lateinit var tvPrecautions: TextView
    private lateinit var tvEmergency: TextView
    private lateinit var tvTraining: TextView
    private lateinit var btnBack: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ppe_recommendation)

        // Find all views
        toolbar         = findViewById(R.id.toolbar)
        layoutSearch    = findViewById(R.id.layoutSearch)
        layoutDetail    = findViewById(R.id.layoutDetail)
        etSearch        = findViewById(R.id.etSearch)
        rvProfiles      = findViewById(R.id.rvProfiles)
        rvPpeItems      = findViewById(R.id.rvPpeItems)
        tvProfileEmoji  = findViewById(R.id.tvProfileEmoji)
        tvProfileTitle  = findViewById(R.id.tvProfileTitle)
        tvProfileDesc   = findViewById(R.id.tvProfileDesc)
        tvRiskLevel     = findViewById(R.id.tvRiskLevel)
        tvHazards       = findViewById(R.id.tvHazards)
        tvPrecautions   = findViewById(R.id.tvPrecautions)
        tvEmergency     = findViewById(R.id.tvEmergency)
        tvTraining      = findViewById(R.id.tvTraining)
        btnBack         = findViewById(R.id.btnBack)

        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }

        setupRecyclers()
        setupSearch()
        setupObservers()
    }

    private fun setupRecyclers() {
        profileAdapter = WorkProfileAdapter { vm.select(it) }
        rvProfiles.layoutManager = LinearLayoutManager(this)
        rvProfiles.adapter = profileAdapter

        ppeAdapter = PpeItemAdapter()
        rvPpeItems.layoutManager = LinearLayoutManager(this)
        rvPpeItems.adapter = ppeAdapter
    }

    private fun setupSearch() {
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) { vm.search(s.toString()) }
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
        })
    }

    private fun setupObservers() {
        vm.results.observe(this) { profiles ->
            profileAdapter.submitList(profiles)
        }
        vm.selected.observe(this) { profile ->
            if (profile != null) {
                layoutDetail.visibility = View.VISIBLE
                layoutSearch.visibility = View.GONE
                showProfile(profile)
            } else {
                layoutDetail.visibility = View.GONE
                layoutSearch.visibility = View.VISIBLE
            }
        }
    }

    private fun showProfile(p: WorkProfile) {
        tvProfileEmoji.text = p.emoji
        tvProfileTitle.text = p.workType
        tvProfileDesc.text  = p.description
        tvRiskLevel.text    = "⚠️ Risk Level: ${p.riskLevel}"

        val riskColor = when (p.riskLevel) {
            "Critical" -> 0xFF9C0000.toInt()
            "High"     -> 0xFFFF1744.toInt()
            "Medium"   -> 0xFFFF8C00.toInt()
            else       -> 0xFF00C853.toInt()
        }
        tvRiskLevel.setTextColor(riskColor)

        ppeAdapter.submitList(p.requiredPpe)

        tvHazards.text     = p.commonHazards.joinToString("\n") { "• $it" }
        tvPrecautions.text = p.safetyPrecautions.joinToString("\n") { "✓ $it" }
        tvEmergency.text   = p.emergencyMeasures.joinToString("\n") { "🆘 $it" }
        tvTraining.text    = p.recommendedTraining.joinToString("\n") { "📚 $it" }

        btnBack.setOnClickListener { vm.clearSelection() }
    }
}

// ─── WorkProfile Adapter ──────────────────────────────────────
class WorkProfileAdapter(private val onClick: (WorkProfile) -> Unit) :
    RecyclerView.Adapter<WorkProfileAdapter.VH>() {

    private var list = listOf<WorkProfile>()
    fun submitList(l: List<WorkProfile>) { list = l; notifyDataSetChanged() }

    inner class VH(val b: ItemWorkProfileBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(p: WorkProfile) {
            b.tvEmoji.text    = p.emoji
            b.tvTitle.text    = p.workType
            b.tvDesc.text     = p.description
            b.tvRisk.text     = p.riskLevel
            b.tvPpeCount.text = "${p.requiredPpe.size} PPE items required"
            val col = when (p.riskLevel) {
                "Critical" -> 0xFF9C0000.toInt()
                "High"     -> 0xFFFF1744.toInt()
                "Medium"   -> 0xFFFF8C00.toInt()
                else       -> 0xFF00C853.toInt()
            }
            b.tvRisk.setTextColor(col)
            b.root.setOnClickListener { onClick(p) }
        }
    }

    override fun onCreateViewHolder(p: ViewGroup, t: Int) =
        VH(ItemWorkProfileBinding.inflate(LayoutInflater.from(p.context), p, false))
    override fun onBindViewHolder(h: VH, pos: Int) = h.bind(list[pos])
    override fun getItemCount() = list.size
}

// ─── PPE Item Adapter ─────────────────────────────────────────
class PpeItemAdapter : RecyclerView.Adapter<PpeItemAdapter.VH>() {

    private var list = listOf<PpeItem>()
    fun submitList(l: List<PpeItem>) { list = l; notifyDataSetChanged() }

    inner class VH(val b: ItemPpeItemBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(item: PpeItem) {
            b.tvIcon.text      = item.icon
            b.tvName.text      = item.name
            b.tvDesc.text      = item.description
            b.tvMandatory.text = if (item.isMandatory) "MANDATORY" else "OPTIONAL"
            b.tvPenalty.text   = "-${item.riskPenalty} pts if missing"
            val col = if (item.isMandatory) 0xFFFF1744.toInt() else 0xFFFF8C00.toInt()
            b.tvMandatory.setTextColor(col)
        }
    }

    override fun onCreateViewHolder(p: ViewGroup, t: Int) =
        VH(ItemPpeItemBinding.inflate(LayoutInflater.from(p.context), p, false))
    override fun onBindViewHolder(h: VH, pos: Int) = h.bind(list[pos])
    override fun getItemCount() = list.size
}