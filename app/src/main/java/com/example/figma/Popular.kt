package com.example.figma

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.figma.databinding.ActivityPopularBinding

class Popular : AppCompatActivity() {
    private lateinit var binding7: ActivityPopularBinding
    private val productViewModelPopular by viewModels<ProductViewModelPopular>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding7 = ActivityPopularBinding.inflate(layoutInflater)
        setContentView(binding7.root)

        val layoutManager = GridLayoutManager(this, 2)
        binding7.recyclerView2.layoutManager = layoutManager

        productViewModelPopular.productList.observe(this) { products ->
            binding7.recyclerView2.adapter = ProductAdapter(products)
            var productAdapter: ProductAdapter = ProductAdapter(products)
            var recyclerView: RecyclerView = findViewById(R.id.recyclerView2)
            recyclerView.adapter = productAdapter
        }

        productViewModelPopular.fetchProducts()

        setupViews()
    }
    private fun setupViews() {
        binding7.backButton2.setOnClickListener { finish() }
    }
}