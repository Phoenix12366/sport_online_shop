package com.example.figma

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.GridLayoutManager
import com.example.figma.databinding.ActivityMainScreenBinding
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainScreen : AppCompatActivity() {
    private lateinit var binding: ActivityMainScreenBinding
    private val productViewModelPopular by viewModels<ProductViewModelPopular>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainScreenBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val layoutManager = GridLayoutManager(this, 2)
        binding.recyclerView.layoutManager = layoutManager

        productViewModelPopular.productList.observe(this) { products ->
            binding.recyclerView.adapter = ProductAdapter(products)
        }

        productViewModelPopular.fetchProducts()

        val btn_all : Button = findViewById(R.id.btn_all)
        val btn_outdoor : Button = findViewById(R.id.btn_outdoor)
        val btn_tennis : Button = findViewById(R.id.btn_tennis)
        val btn_running : Button = findViewById(R.id.btn_running)
        val btn_poisk : ImageButton = findViewById(R.id.PoiskButtonId)
        val btn_left_menu : ImageButton = findViewById(R.id.CatalogButtonId)
        val btn_trash : ImageButton = findViewById(R.id.TrashButtonId)
        val btn_vse_pop : ImageButton = findViewById(R.id.vse1ButtonId)

        btn_vse_pop.setOnClickListener {
            val Intent = Intent(this, Popular::class.java)
            startActivity(Intent)
        }
        btn_trash.setOnClickListener() {
            val Intent = Intent(this, BagActivity::class.java)
            startActivity(Intent)
        }
        btn_left_menu.setOnClickListener() {
            val Intent = Intent(this, left_menu::class.java)
            startActivity(Intent)
        }
        btn_all.setOnClickListener() {
            val Intent = Intent(this, All::class.java)
            startActivity(Intent)
        }
        btn_outdoor.setOnClickListener() {
            val Intent = Intent(this, Outdoor::class.java)
            startActivity(Intent)
        }
        btn_tennis.setOnClickListener() {
            val Intent = Intent(this, Tennis::class.java)
            startActivity(Intent)
        }
        btn_running.setOnClickListener() {
            val Intent = Intent(this, Running::class.java)
            startActivity(Intent)
        }
        btn_poisk.setOnClickListener() {
            val Intent = Intent(this, Poisk::class.java)
            startActivity(Intent)
        }

        // Configure window insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Настройка FloatingActionButton
        val fabCart = findViewById<FloatingActionButton>(R.id.fab_cart)
        fabCart.setOnClickListener {
            val Intent = Intent(this, BagActivity::class.java)
            startActivity(Intent)
        }
    }
}