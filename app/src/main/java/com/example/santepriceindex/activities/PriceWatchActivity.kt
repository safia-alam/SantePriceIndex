package com.example.santepriceindex.activities

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.santepriceindex.adapters.PriceAdapter
import com.example.santepriceindex.databinding.ActivityPriceWatchBinding
import com.example.santepriceindex.models.MandiPrice
import com.google.firebase.firestore.FirebaseFirestore

class PriceWatchActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPriceWatchBinding
    private lateinit var db: FirebaseFirestore
    private lateinit var adapter: PriceAdapter
    private var allPrices = mutableListOf<MandiPrice>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPriceWatchBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.setNavigationOnClickListener { finish() }

        db = FirebaseFirestore.getInstance()

        adapter = PriceAdapter(emptyList())
        binding.rvPrices.layoutManager = LinearLayoutManager(this)
        binding.rvPrices.adapter = adapter

        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterPrices(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        loadPrices()
    }

    private fun loadPrices() {
        binding.progressBar.visibility = View.VISIBLE
        db.collection("mandi_prices").get()
            .addOnSuccessListener { snapshot ->
                binding.progressBar.visibility = View.GONE
                if (snapshot.isEmpty) {
                    seedMockData()
                } else {
                    allPrices.clear()
                    for (doc in snapshot) {
                        val price = MandiPrice(
                            id = doc.id,
                            commodity = doc.getString("commodity") ?: "",
                            mandiPrice = doc.getDouble("mandiPrice") ?: 0.0,
                            unit = doc.getString("unit") ?: "per kg",
                            lastUpdated = doc.getString("lastUpdated") ?: "",
                            trend = doc.getString("trend") ?: "stable"
                        )
                        allPrices.add(price)
                    }
                    adapter.updateList(allPrices)
                }
            }
            .addOnFailureListener {
                binding.progressBar.visibility = View.GONE
                Toast.makeText(this, "Failed to load prices", Toast.LENGTH_SHORT).show()
            }
    }

    private fun seedMockData() {
        val commodities = listOf(
            mapOf("commodity" to "Onion", "mandiPrice" to 25.0, "unit" to "per kg", "trend" to "up", "lastUpdated" to "2026-05-14"),
            mapOf("commodity" to "Tomato", "mandiPrice" to 30.0, "unit" to "per kg", "trend" to "down", "lastUpdated" to "2026-05-14"),
            mapOf("commodity" to "Potato", "mandiPrice" to 18.0, "unit" to "per kg", "trend" to "stable", "lastUpdated" to "2026-05-14"),
            mapOf("commodity" to "Rice", "mandiPrice" to 42.0, "unit" to "per kg", "trend" to "up", "lastUpdated" to "2026-05-14"),
            mapOf("commodity" to "Wheat", "mandiPrice" to 28.0, "unit" to "per kg", "trend" to "stable", "lastUpdated" to "2026-05-14"),
            mapOf("commodity" to "Dal", "mandiPrice" to 95.0, "unit" to "per kg", "trend" to "up", "lastUpdated" to "2026-05-14"),
            mapOf("commodity" to "Sugar", "mandiPrice" to 40.0, "unit" to "per kg", "trend" to "down", "lastUpdated" to "2026-05-14"),
            mapOf("commodity" to "Green Chilli", "mandiPrice" to 60.0, "unit" to "per kg", "trend" to "up", "lastUpdated" to "2026-05-14"),
            mapOf("commodity" to "Garlic", "mandiPrice" to 120.0, "unit" to "per kg", "trend" to "stable", "lastUpdated" to "2026-05-14"),
            mapOf("commodity" to "Ginger", "mandiPrice" to 150.0, "unit" to "per kg", "trend" to "down", "lastUpdated" to "2026-05-14")
        )

        val historyData = listOf(
            mapOf("commodity" to "Onion", "prices" to listOf(22.0, 23.0, 24.0, 25.0, 24.0, 25.0, 26.0), "dates" to listOf("2026-05-08","2026-05-09","2026-05-10","2026-05-11","2026-05-12","2026-05-13","2026-05-14")),
            mapOf("commodity" to "Tomato", "prices" to listOf(35.0, 34.0, 33.0, 32.0, 31.0, 30.0, 30.0), "dates" to listOf("2026-05-08","2026-05-09","2026-05-10","2026-05-11","2026-05-12","2026-05-13","2026-05-14")),
            mapOf("commodity" to "Potato", "prices" to listOf(18.0, 18.0, 19.0, 18.0, 18.0, 17.0, 18.0), "dates" to listOf("2026-05-08","2026-05-09","2026-05-10","2026-05-11","2026-05-12","2026-05-13","2026-05-14")),
            mapOf("commodity" to "Rice", "prices" to listOf(38.0, 39.0, 40.0, 40.0, 41.0, 41.0, 42.0), "dates" to listOf("2026-05-08","2026-05-09","2026-05-10","2026-05-11","2026-05-12","2026-05-13","2026-05-14")),
            mapOf("commodity" to "Wheat", "prices" to listOf(27.0, 28.0, 28.0, 27.0, 28.0, 28.0, 28.0), "dates" to listOf("2026-05-08","2026-05-09","2026-05-10","2026-05-11","2026-05-12","2026-05-13","2026-05-14")),
            mapOf("commodity" to "Dal", "prices" to listOf(88.0, 89.0, 90.0, 92.0, 93.0, 94.0, 95.0), "dates" to listOf("2026-05-08","2026-05-09","2026-05-10","2026-05-11","2026-05-12","2026-05-13","2026-05-14")),
            mapOf("commodity" to "Sugar", "prices" to listOf(44.0, 43.0, 42.0, 42.0, 41.0, 40.0, 40.0), "dates" to listOf("2026-05-08","2026-05-09","2026-05-10","2026-05-11","2026-05-12","2026-05-13","2026-05-14")),
            mapOf("commodity" to "Green Chilli", "prices" to listOf(50.0, 52.0, 54.0, 55.0, 57.0, 58.0, 60.0), "dates" to listOf("2026-05-08","2026-05-09","2026-05-10","2026-05-11","2026-05-12","2026-05-13","2026-05-14")),
            mapOf("commodity" to "Garlic", "prices" to listOf(118.0, 119.0, 120.0, 120.0, 121.0, 120.0, 120.0), "dates" to listOf("2026-05-08","2026-05-09","2026-05-10","2026-05-11","2026-05-12","2026-05-13","2026-05-14")),
            mapOf("commodity" to "Ginger", "prices" to listOf(160.0, 158.0, 156.0, 155.0, 153.0, 152.0, 150.0), "dates" to listOf("2026-05-08","2026-05-09","2026-05-10","2026-05-11","2026-05-12","2026-05-13","2026-05-14"))
        )

        val batch = db.batch()
        commodities.forEachIndexed { index, data ->
            val docRef = db.collection("mandi_prices").document("commodity_$index")
            batch.set(docRef, data)
        }
        historyData.forEachIndexed { index, data ->
            val docRef = db.collection("price_history").document("commodity_$index")
            batch.set(docRef, data)
        }

        batch.commit()
            .addOnSuccessListener {
                loadPrices()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to seed data", Toast.LENGTH_SHORT).show()
            }
    }

    private fun filterPrices(query: String) {
        if (query.isEmpty()) {
            adapter.updateList(allPrices)
        } else {
            val filtered = allPrices.filter {
                it.commodity.contains(query, ignoreCase = true)
            }
            adapter.updateList(filtered)
        }
    }
}
