package com.example.figma

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.database.*

class ProductViewModelPopular : ViewModel() {
    private val _productList = MutableLiveData<List<Product>>()
    val productList: LiveData<List<Product>> = _productList

    fun fetchProducts() {
        val database = FirebaseDatabase.getInstance().getReference("products/popular")
        database.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val products = mutableListOf<Product>()
                for (productSnapshot in snapshot.children) {
                    val product = productSnapshot.getValue(Product::class.java)
                    product?.let { products.add(it) }
                }
                _productList.value = products
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("ProductViewModel", "Database error: ${error.message}")
            }
        })
    }
}
