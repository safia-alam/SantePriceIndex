package com.example.santepriceindex.activities

import android.os.Bundle
import android.view.WindowManager
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.santepriceindex.adapters.PriceBoardAdapter
import com.example.santepriceindex.databinding.ActivityPriceBoardBinding
import com.google.firebase.firestore.FirebaseFirestore

class PriceBoardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPriceBoardBinding
    private lateinit var db: FirebaseFirestore
    private lateinit var adapter: PriceBoardAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPriceBoardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Keep screen on
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        db = FirebaseFirestore.getInstance()

        adapter = PriceBoardAdapter(emptyList())
        binding.rvPriceBoard.layoutManager = LinearLayoutManager(this)
        binding.rvPriceBoard.adapter = adapter

        binding.btnClose.setOnClickListener { finish() }

        loadPrices()
    }

    private fun loadPrices() {
        db.collection("mandi_prices").get()
            .addOnSuccessListener { snapshot ->
                val items = mutableListOf<Pair<String, Double>>()
                for (doc in snapshot) {
                    val commodity = doc.getString("commodity") ?: ""
                    val price = doc.getDouble("mandiPrice") ?: 0.0
                    items.add(Pair(commodity, price))
                }
                adapter.updateList(items)
            }
    }

    override fun onDestroy() {
        super.onDestroy()
        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }
}
