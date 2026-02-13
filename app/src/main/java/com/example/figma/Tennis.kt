package com.example.figma

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import com.example.figma.databinding.ActivityTennisBinding

class Tennis : AppCompatActivity() {
    private lateinit var binding3: ActivityTennisBinding
    private val ProductViewModelTennis by viewModels<ProductViewModelTennis>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding3 = ActivityTennisBinding.inflate(layoutInflater)
        setContentView(binding3.root)

        val layoutManager = GridLayoutManager(this, 2)
        binding3.recyclerView5.layoutManager = layoutManager

        ProductViewModelTennis.productList.observe(this) { products ->
            binding3.recyclerView5.adapter = ProductAdapter(products)
        }

        ProductViewModelTennis.fetchProducts()

        val btn_all : Button = findViewById(R.id.btn_all)
        val btn_outdoor : Button = findViewById(R.id.btn_outdoor)
        val btn_running : Button = findViewById(R.id.btn_running)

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
        btn_running.setOnClickListener() {
            val Intent = Intent(this, Running::class.java)
            startActivity(Intent)
            finish()
        }

        setupViews()
    }
    private fun setupViews() {
        binding3.backButton2.setOnClickListener { finish() }
    }
}