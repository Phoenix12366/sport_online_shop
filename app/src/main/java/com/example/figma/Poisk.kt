package com.example.figma

import android.R
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.KeyEvent
import android.view.View
import android.widget.ArrayAdapter
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import com.example.figma.databinding.ActivityPoiskBinding

class Poisk : AppCompatActivity() {
    private lateinit var binding: ActivityPoiskBinding
    private val productViewModel by viewModels<ProductViewModelPoisk>()
    private val searchHistory = mutableListOf<String>()
    private lateinit var adapter: ArrayAdapter<String>
    private var searchDebounceTimer: android.os.Handler? = null
    private val SEARCH_DELAY = 300L // Задержка перед поиском в миллисекундах

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPoiskBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Инициализация RecyclerView с GridLayoutManager для 2-х колонок
        binding.recyclerView.layoutManager = GridLayoutManager(this, 2)
        binding.recyclerView.visibility = View.GONE // Скрываем RecyclerView изначально

        // Наблюдение за изменениями в списке продуктов
        productViewModel.productList.observe(this) { products ->
            val query = binding.editTextSearch.text.toString().trim()
            updateRecyclerViewVisibility(products, query)
        }

        // Инициализация AutoCompleteTextView для истории поиска
        adapter = ArrayAdapter(this, R.layout.simple_dropdown_item_1line, searchHistory)
        binding.editTextSearch.setAdapter(adapter)

        // Обработка нажатия Enter
        binding.editTextSearch.setOnKeyListener { _, keyCode, event ->
            if (event.action == KeyEvent.ACTION_DOWN && keyCode == KeyEvent.KEYCODE_ENTER) {
                performSearch(binding.editTextSearch.text.toString().trim())
                true
            } else {
                false
            }
        }

        // Обработка изменений текста с debounce
        binding.editTextSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                // Обновление адаптера истории поиска
                adapter.filter.filter(s)

                // Отменяем предыдущий поиск, если он был запланирован
                searchDebounceTimer?.removeCallbacksAndMessages(null)

                // Запускаем новый таймер для поиска с задержкой
                searchDebounceTimer = android.os.Handler().apply {
                    postDelayed({
                        s?.toString()?.trim()?.let { query ->
                            if (query.isNotEmpty()) {
                                performSearch(query)
                            } else {
                                binding.recyclerView.visibility = View.GONE
                            }
                        }
                    }, SEARCH_DELAY)
                }
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        setupViews()
    }

    private fun performSearch(query: String) {
        if (query.length >= 2) { // Минимальная длина для поиска - 2 символа
            // Добавляем запрос в историю, если его там нет
            if (!searchHistory.contains(query)) {
                searchHistory.add(query)
                adapter.notifyDataSetChanged()
            }
            productViewModel.searchProducts(query)
        } else if (query.isEmpty()) {
            binding.recyclerView.visibility = View.GONE
        }
    }

    private fun updateRecyclerViewVisibility(products: List<Product>, query: String) {
        if (query.isNotEmpty()) {
            if (products.isNotEmpty()) {
                binding.recyclerView.adapter = ProductAdapter(products)
                binding.recyclerView.visibility = View.VISIBLE
            } else {
                binding.recyclerView.visibility = View.GONE
            }
        } else {
            binding.recyclerView.visibility = View.GONE
        }
    }

    private fun setupViews() {
        binding.backButton2.setOnClickListener { finish() }
    }

    override fun onDestroy() {
        searchDebounceTimer?.removeCallbacksAndMessages(null)
        super.onDestroy()
    }
}