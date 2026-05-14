package com.example.santepriceindex.activities

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.santepriceindex.databinding.ActivityProfitCalcBinding
import com.example.santepriceindex.models.MandiPrice
import com.example.santepriceindex.utils.PricingCalculator
import com.google.firebase.firestore.FirebaseFirestore

class ProfitCalcActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfitCalcBinding
    private lateinit var db: FirebaseFirestore
    private var priceList = mutableListOf<MandiPrice>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfitCalcBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.setNavigationOnClickListener { finish() }

        db = FirebaseFirestore.getInstance()

        loadCommodities()

        binding.btnCalculate.setOnClickListener {
            calculatePrice()
        }
    }

    private fun loadCommodities() {
        db.collection("mandi_prices").get()
            .addOnSuccessListener { snapshot ->
                priceList.clear()
                for (doc in snapshot) {
                    priceList.add(
                        MandiPrice(
                            id = doc.id,
                            commodity = doc.getString("commodity") ?: "",
                            mandiPrice = doc.getDouble("mandiPrice") ?: 0.0,
                            unit = doc.getString("unit") ?: "per kg",
                            trend = doc.getString("trend") ?: "stable"
                        )
                    )
                }

                val commodityNames = listOf("Select Commodity") + priceList.map { it.commodity }
                val spinnerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, commodityNames)
                spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                binding.spinnerCommodity.adapter = spinnerAdapter

                binding.spinnerCommodity.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                    override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                        if (position > 0) {
                            val selected = priceList[position - 1]
                            binding.etMandiPrice.setText(String.format("%.0f", selected.mandiPrice))
                        }
                    }
                    override fun onNothingSelected(parent: AdapterView<*>?) {}
                }
            }
    }

    private fun calculatePrice() {
        val mandiPrice = binding.etMandiPrice.text.toString().toDoubleOrNull()
        val quantity = binding.etQuantity.text.toString().toDoubleOrNull()
        val transportCost = binding.etTransportCost.text.toString().toDoubleOrNull()
        val wastePercent = binding.etWastePercent.text.toString().toDoubleOrNull()
        val profitPercent = binding.etProfitPercent.text.toString().toDoubleOrNull()

        if (mandiPrice == null || quantity == null || transportCost == null ||
            wastePercent == null || profitPercent == null) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        if (quantity <= 0) {
            Toast.makeText(this, "Quantity must be greater than 0", Toast.LENGTH_SHORT).show()
            return
        }

        val result = PricingCalculator.calculate(
            mandiPrice = mandiPrice,
            quantity = quantity,
            totalTransportCost = transportCost,
            wastePercent = wastePercent,
            profitPercent = profitPercent
        )

        binding.cardResult.visibility = View.VISIBLE
        binding.tvTotalCost.text = String.format("Rs. %.2f", result.totalCost)
        binding.tvCostPerUnit.text = String.format("Rs. %.2f/kg", result.costPerUnit)
        binding.tvRecommendedPrice.text = String.format("Rs. %.2f/kg", result.recommendedPrice)
        binding.tvExpectedProfit.text = String.format("Rs. %.2f", result.expectedProfit)
    }
}
