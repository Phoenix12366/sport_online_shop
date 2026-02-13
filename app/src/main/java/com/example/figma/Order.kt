package com.example.figma

import android.os.Parcelable
import com.google.firebase.Timestamp
import kotlinx.parcelize.Parcelize

@Parcelize
data class Order(
    val orderId: String = "",
    val orderNumber: String = "",
    val timestamp: Timestamp? = null,
    val totalAmount: Double = 0.0,
    val deliveryAmount: Int = 0,
    val products: MutableList<Product> = mutableListOf()
) : Parcelable {

    @Parcelize
    data class Product(
        val productId: String = "",
        val name: String = "",
        val price: Double = 0.0,
        val quantity: Int = 1,
        val imageBase64 : String = ""
    ) : Parcelable
}