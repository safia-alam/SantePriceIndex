package com.example.santepriceindex.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.santepriceindex.R
import com.example.santepriceindex.models.MandiPrice

class PriceAdapter(
    private var priceList: List<MandiPrice>
) : RecyclerView.Adapter<PriceAdapter.PriceViewHolder>() {

    class PriceViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvCommodity: TextView = view.findViewById(R.id.tvCommodity)
        val tvUnit: TextView = view.findViewById(R.id.tvUnit)
        val tvPrice: TextView = view.findViewById(R.id.tvPrice)
        val tvTrend: TextView = view.findViewById(R.id.tvTrend)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PriceViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_price, parent, false)
        return PriceViewHolder(view)
    }

    override fun onBindViewHolder(holder: PriceViewHolder, position: Int) {
        val item = priceList[position]
        holder.tvCommodity.text = item.commodity
        holder.tvUnit.text = item.unit
        holder.tvPrice.text = String.format("Rs. %.0f", item.mandiPrice)

        when (item.trend) {
            "up" -> {
                holder.tvTrend.text = "▲ Up"
                holder.tvTrend.setTextColor(holder.itemView.context.getColor(R.color.trend_up))
                holder.tvTrend.setBackgroundResource(R.drawable.bg_trend_up)
            }
            "down" -> {
                holder.tvTrend.text = "▼ Down"
                holder.tvTrend.setTextColor(holder.itemView.context.getColor(R.color.trend_down))
                holder.tvTrend.setBackgroundResource(R.drawable.bg_trend_down)
            }
            else -> {
                holder.tvTrend.text = "— Stable"
                holder.tvTrend.setTextColor(holder.itemView.context.getColor(R.color.trend_stable))
                holder.tvTrend.setBackgroundResource(R.drawable.bg_trend_up)
            }
        }
    }

    override fun getItemCount() = priceList.size

    fun updateList(newList: List<MandiPrice>) {
        priceList = newList
        notifyDataSetChanged()
    }
}
