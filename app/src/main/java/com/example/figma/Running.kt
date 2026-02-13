package com.example.figma

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import com.example.figma.databinding.ActivityRunningBinding

class Running : AppCompatActivity() {
    private lateinit var binding4: ActivityRunningBinding
    private val productViewModelRunning by viewModels<ProductViewModelRunning>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding4 = ActivityRunningBinding.inflate(layoutInflater)
        setContentView(binding4.root)

        val layoutManager = GridLayoutManager(this, 2)
        binding4.recyclerView4.layoutManager = layoutManager

        productViewModelRunning.productList.observe(this) { products ->
            binding4.recyclerView4.adapter = ProductAdapter(products)
        }

        productViewModelRunning.fetchProducts()

        val btn_all : Button = findViewById(R.id.btn_all)
        val btn_outdoor : Button = findViewById(R.id.btn_outdoor)
        val btn_tennis : Button = findViewById(R.id.btn_tennis)


        btn_all.setOnClickListener() {
            val Intent = Intent(this, All::class.java)
            startActivity(Intent)
            finish()
        }
        btn_outdoor.setOnClickListener() {
            val Intent = Intent(this, Outdoor::class.java)
            startActivity(Intent)
            finish()
        }
        btn_tennis.setOnClickListener() {
            val Intent = Intent(this, Tennis::class.java)
            startActivity(Intent)
            finish()
        }

        setupViews()
    }
    private fun setupViews() {
        binding4.backButton2.setOnClickListener { finish() }
    }
}