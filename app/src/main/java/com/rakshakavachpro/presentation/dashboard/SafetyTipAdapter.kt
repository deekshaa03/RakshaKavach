package com.rakshakavachpro.presentation.dashboard

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.rakshakavachpro.data.model.SafetyTip
import com.rakshakavachpro.databinding.ItemSafetyTipBinding

class SafetyTipAdapter(private val tips: List<SafetyTip>) :
    RecyclerView.Adapter<SafetyTipAdapter.VH>() {
    inner class VH(val b: ItemSafetyTipBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(tip: SafetyTip) {
            b.tvTipIcon.text = tip.icon
            b.tvTipTitle.text = tip.title
            b.tvTipDesc.text = tip.description
            try { b.cardTip.setCardBackgroundColor(Color.parseColor(tip.color)) } catch (e: Exception) {}
        }
    }
    override fun onCreateViewHolder(p: ViewGroup, t: Int) = VH(ItemSafetyTipBinding.inflate(LayoutInflater.from(p.context), p, false))
    override fun onBindViewHolder(h: VH, pos: Int) = h.bind(tips[pos])
    override fun getItemCount() = tips.size
}
