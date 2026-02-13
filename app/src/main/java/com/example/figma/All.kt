package com.example.figma

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.figma.databinding.ActivityAllBinding

class All : AppCompatActivity() {
    private lateinit var binding2: ActivityAllBinding
    private val productViewModelPopular by viewModels<ProductViewModelAll>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding2 = ActivityAllBinding.inflate(layoutInflater)
        setContentView(binding2.root)

        val layoutManager = GridLayoutManager(this, 2)
        binding2.recyclerView2.layoutManager = layoutManager

        productViewModelPopular.productList.observe(this) { products ->
            binding2.recyclerView2.adapter = ProductAdapter(products)
            var productAdapter: ProductAdapter = ProductAdapter(products)
            var recyclerView: RecyclerView = findViewById(R.id.recyclerView2)
            recyclerView.adapter = productAdapter
        }

        productViewModelPopular.fetchProducts()

        val btn_outdoor : Button = findViewById(R.id.btn_outdoor)
        val btn_tennis : Button = findViewById(R.id.btn_tennis)
        val btn_running : Button = findViewById(R.id.btn_running)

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