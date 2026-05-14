package com.example.santepriceindex.activities

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.santepriceindex.R
import com.example.santepriceindex.databinding.ActivityHomeBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        setSupportActionBar(binding.toolbar)

        loadUserName()

        binding.cardPriceWatch.setOnClickListener {
            startActivity(Intent(this, PriceWatchActivity::class.java))
        }

        binding.cardProfitCalc.setOnClickListener {
            startActivity(Intent(this, ProfitCalcActivity::class.java))
        }

        binding.cardPriceBoard.setOnClickListener {
            startActivity(Intent(this, PriceBoardActivity::class.java))
        }

        binding.cardTrends.setOnClickListener {
            startActivity(Intent(this, TrendsActivity::class.java))
        }
    }

    private fun loadUserName() {
        val userId = auth.currentUser?.uid ?: return
        db.collection("users").document(userId).get()
            .addOnSuccessListener { doc ->
                val name = doc.getString("name") ?: "Vendor"
                binding.tvWelcome.text = getString(R.string.welcome, name)
            }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_home, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_logout -> {
                auth.signOut()
                startActivity(Intent(this, LoginActivity::class.java))
                finishAffinity()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
