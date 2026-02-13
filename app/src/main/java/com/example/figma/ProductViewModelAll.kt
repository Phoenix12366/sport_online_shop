package com.example.figma

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.database.*

class ProductViewModelAll : ViewModel() {
    private val _productList = MutableLiveData<List<Product>>()
    val productList: LiveData<List<Product>> = _productList

    fun fetchProducts() {
        val database = FirebaseDatabase.getInstance().getReference("products")
        database.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val products = mutableListOf<Product>()
                for (categorySnapshot in snapshot.children) {
                    for (productSnapshot in categorySnapshot.children) {
                        val product = productSnapshot.getValue(Product::class.java)
                        product?.let { products.add(it) }
                    }
                }
                _productList.value = products
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("ProductViewModel", "Database error: ${error.message}")
            }
        })
    }
}
