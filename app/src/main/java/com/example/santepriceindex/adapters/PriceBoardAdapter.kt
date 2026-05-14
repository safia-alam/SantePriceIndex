package com.example.santepriceindex.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.santepriceindex.R

class PriceBoardAdapter(
    private var items: List<Pair<String, Double>>
) : RecyclerView.Adapter<PriceBoardAdapter.BoardViewHolder>() {

    class BoardViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvCommodity: TextView = view.findViewById(R.id.tvCommodity)
        val tvPrice: TextView = view.findViewById(R.id.tvPrice)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BoardViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_price_board, parent, false)
        return BoardViewHolder(view)
    }

    override fun onBindViewHolder(holder: BoardViewHolder, position: Int) {
        val (commodity, price) = items[position]
        holder.tvCommodity.text = commodity
        holder.tvPrice.text = String.format("Rs.%.0f/kg", price)
    }

    override fun getItemCount() = items.size

    fun updateList(newItems: List<Pair<String, Double>>) {
        items = newItems
        notifyDataSetChanged()
    }
}
