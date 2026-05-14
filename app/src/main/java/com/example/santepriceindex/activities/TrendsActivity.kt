package com.example.santepriceindex.activities

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import com.example.santepriceindex.R
import com.example.santepriceindex.databinding.ActivityTrendsBinding
import com.example.santepriceindex.models.PriceHistory
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.google.firebase.firestore.FirebaseFirestore

class TrendsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTrendsBinding
    private lateinit var db: FirebaseFirestore
    private var historyList = mutableListOf<PriceHistory>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTrendsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.setNavigationOnClickListener { finish() }

        db = FirebaseFirestore.getInstance()

        setupChart()
        loadHistory()
    }

    private fun setupChart() {
        binding.lineChart.apply {
            description.isEnabled = false
            setTouchEnabled(true)
            setDragEnabled(true)
            setScaleEnabled(false)
            setPinchZoom(false)
            setDrawGridBackground(false)
            legend.isEnabled = false

            xAxis.position = XAxis.XAxisPosition.BOTTOM
            xAxis.setDrawGridLines(false)
            xAxis.granularity = 1f

            axisLeft.setDrawGridLines(true)
            axisLeft.gridColor = Color.parseColor("#E0E0E0")
            axisRight.isEnabled = false
        }
    }

    @Suppress("UNCHECKED_CAST")
    private fun loadHistory() {
        db.collection("price_history").get()
            .addOnSuccessListener { snapshot ->
                historyList.clear()
                for (doc in snapshot) {
                    val commodity = doc.getString("commodity") ?: ""
                    val prices = (doc.get("prices") as? List<Number>)?.map { it.toDouble() } ?: emptyList()
                    val dates = (doc.get("dates") as? List<String>) ?: emptyList()
                    historyList.add(PriceHistory(commodity, prices, dates))
                }

                val commodityNames = listOf("Select Commodity") + historyList.map { it.commodity }
                val spinnerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, commodityNames)
                spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                binding.spinnerCommodity.adapter = spinnerAdapter

                binding.spinnerCommodity.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                    override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                        if (position > 0) {
                            showTrend(historyList[position - 1])
                        }
                    }
                    override fun onNothingSelected(parent: AdapterView<*>?) {}
                }
            }
    }

    private fun showTrend(history: PriceHistory) {
        binding.cardTrend.visibility = View.VISIBLE

        val currentPrice = history.prices.lastOrNull() ?: 0.0
        val firstPrice = history.prices.firstOrNull() ?: 0.0
        binding.tvCurrentPrice.text = String.format("Rs. %.0f/kg", currentPrice)

        when {
            currentPrice > firstPrice -> {
                binding.tvTrendIndicator.text = getString(R.string.rising)
                binding.tvTrendIndicator.setTextColor(getColor(R.color.trend_up))
                binding.tvTrendIndicator.setBackgroundResource(R.drawable.bg_trend_up)
            }
            currentPrice < firstPrice -> {
                binding.tvTrendIndicator.text = getString(R.string.falling)
                binding.tvTrendIndicator.setTextColor(getColor(R.color.trend_down))
                binding.tvTrendIndicator.setBackgroundResource(R.drawable.bg_trend_down)
            }
            else -> {
                binding.tvTrendIndicator.text = getString(R.string.stable)
                binding.tvTrendIndicator.setTextColor(getColor(R.color.trend_stable))
                binding.tvTrendIndicator.setBackgroundResource(R.drawable.bg_trend_up)
            }
        }

        // Build chart
        val entries = history.prices.mapIndexed { index, price ->
            Entry(index.toFloat(), price.toFloat())
        }

        val dataSet = LineDataSet(entries, history.commodity).apply {
            color = getColor(R.color.primary)
            lineWidth = 2.5f
            setCircleColor(getColor(R.color.primary))
            circleRadius = 4f
            setDrawCircleHole(true)
            circleHoleRadius = 2f
            valueTextSize = 10f
            setDrawFilled(true)
            fillColor = getColor(R.color.primary)
            fillAlpha = 30
            mode = LineDataSet.Mode.CUBIC_BEZIER
        }

        // Short date labels (MM-dd)
        val shortDates = history.dates.map {
            if (it.length >= 10) it.substring(5) else it
        }
        binding.lineChart.xAxis.valueFormatter = IndexAxisValueFormatter(shortDates)

        binding.lineChart.data = LineData(dataSet)
        binding.lineChart.animateX(500)
        binding.lineChart.invalidate()
    }
}
