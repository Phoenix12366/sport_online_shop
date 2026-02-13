package com.example.figma

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.database.*

class ProductViewModelPoisk : ViewModel() {
    private val _productList = MutableLiveData<List<Product>>()
    private val _allProducts = MutableLiveData<List<Product>>() // Хранение всех продуктов
    val productList: LiveData<List<Product>> = _productList

    init {
        fetchProducts()
    }

    private fun fetchProducts() {
        val database = FirebaseDatabase.getInstance().getReference("products")
        database.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val products = mutableListOf<Product>()
                for (categorySnapshot in snapshot.children) {
                    for (productSnapshot in categorySnapshot.children) {
                        val product = productSnapshot.getValue(Product::class.java)
                        product?.let {
                            products.add(it)
                        }
                    }
                }
                _allProducts.value = products
                _productList.value = products // Изначально отображаем все продукты
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("ProductViewModel", "Database error: ${error.message}")
            }
        })
    }

    fun searchProducts(query: String) {
        val filteredProducts = _allProducts.value?.filter {
            it.name.contains(query, ignoreCase = true) // Фильтрация по имени
        } ?: emptyList()
        _productList.value = filteredProducts
    }
}
