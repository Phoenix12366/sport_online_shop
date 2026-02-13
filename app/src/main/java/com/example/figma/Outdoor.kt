package com.example.figma

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import com.example.figma.databinding.ActivityOutdoorBinding

class Outdoor : AppCompatActivity() {
    private lateinit var binding2: ActivityOutdoorBinding
    private val productViewModelPopular by viewModels<ProductViewModelPopular>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding2 = ActivityOutdoorBinding.inflate(layoutInflater)
        setContentView(binding2.root)

        val layoutManager = GridLayoutManager(this, 2)
        binding2.recyclerView3.layoutManager = layoutManager

        productViewModelPopular.productList.observe(this) { products ->
            binding2.recyclerView3.adapter = ProductAdapter(products)
        }

        productViewModelPopular.fetchProducts()

        val btn_all : Button = findViewById(R.id.btn_all)
        val btn_tennis : Button = findViewById(R.id.btn_tennis)
        val btn_running : Button = findViewById(R.id.btn_running)

        btn_all.setOnClickListener() {
            val Intent = Intent(this, All::class.java)
            startActivity(Intent)
            finish()
        }
        btn_tennis.setOnClickListener() {
            val Intent = Intent(this, Tennis::class.java)
            startActivity(Intent)
            finish()
        }
        btn_running.setOnClickListener() {
            val Intent = Intent(this, Running::class.java)
            startActivity(Intent)
            finish()
        }
        setupViews()
    }
    private fun setupViews() {
        binding2.backButton2.setOnClickListener { finish() }
    }
}