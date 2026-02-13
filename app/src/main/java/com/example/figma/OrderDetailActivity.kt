package com.example.figma

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.figma.databinding.ActivityOrderDetailBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class OrderDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOrderDetailBinding
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val orderDetailAdapter = OrderDetailAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOrderDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val orderId = intent.getStringExtra("ORDER_ID") ?: run {
            finish()
            return
        }

        setupViews()
        loadOrderDetails(orderId)
    }

    private fun setupViews() {
        binding.backButton.setOnClickListener { finish() }

        binding.orderItemsRecycler.apply {
            layoutManager = LinearLayoutManager(this@OrderDetailActivity).apply {
                isItemPrefetchEnabled = true
                initialPrefetchItemCount = 4
            }
            adapter = orderDetailAdapter
            setHasFixedSize(true)
            addItemDecoration(DividerItemDecoration(context, LinearLayoutManager.VERTICAL))
            itemAnimator = null
        }
    }

    private fun loadOrderDetails(orderId: String) {
        val userId = auth.currentUser?.uid ?: run {
            finish()
            return
        }

        db.collection("users").document(userId)
            .collection("orders").document(orderId)
            .get()
            .addOnSuccessListener { document ->
                if (!document.exists()) {
                    finish()
                    return@addOnSuccessListener
                }

                val orderData = document.data ?: run {
                    finish()
                    return@addOnSuccessListener
                }

                displayOrderInfo(document.id, orderData)
                loadOrderProducts(userId, orderId)
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Ошибка загрузки заказа", Toast.LENGTH_SHORT).show()
                finish()
            }
    }

    private fun displayOrderInfo(orderId: String, orderData: Map<String, Any>) {
        binding.orderNumber.text = orderId
        binding.orderTime.text = formatDate((orderData["timestamp"] as? com.google.firebase.Timestamp)?.toDate())

        binding.emailText.text = orderData["email"] as? String ?: "Не указано"
        binding.phoneText.text = orderData["phoneNumber"] as? String ?: "Не указано"
        binding.addressText.text = orderData["address"] as? String ?: "Не указано"

        val cardNumber = orderData["cardNumber"] as? String ?: ""
        binding.cardNumberText.text = maskCardNumber(cardNumber)
    }

    private fun loadOrderProducts(userId: String, orderId: String) {
        db.collection("users").document(userId)
            .collection("orders").document(orderId)
            .collection("products")
            .get()
            .addOnSuccessListener { querySnapshot ->
                val products = querySnapshot.documents.mapNotNull { doc ->
                    try {
                        Order.Product(
                            productId = doc.id,
                            name = doc.getString("name") ?: "",
                            price = doc.getDouble("price") ?: 0.0,
                            quantity = (doc.get("quantity") as? Number)?.toInt() ?: 1,
                            imageBase64 = doc.getString("imageBase64").toString() // Добавляем загрузку Base64
                        )
                    } catch (e: Exception) {
                        null
                    }
                }

                orderDetailAdapter.submitList(products)
                adjustRecyclerViewHeight(products.size)
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Ошибка загрузки товаров", Toast.LENGTH_SHORT).show()
            }
    }

    private fun adjustRecyclerViewHeight(itemCount: Int) {
        val maxItemsHeight = if (itemCount > 1) {
            resources.getDimensionPixelSize(R.dimen.max_recycler_height_multi_items)
        } else {
            resources.getDimensionPixelSize(R.dimen.max_recycler_height_single_item)
        }

        binding.orderItemsRecycler.layoutParams.height = maxItemsHeight
        binding.orderItemsRecycler.requestLayout()
    }

    private fun formatDate(date: Date?): String {
        return date?.let {
            SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(it)
        } ?: "Не указано"
    }

    private fun maskCardNumber(cardNumber: String): String {
        if (cardNumber.isEmpty() || cardNumber.isBlank()) {
            return "Не указано"
        }

        val digitsOnly = cardNumber.replace("[^0-9]".toRegex(), "")

        return when {
            digitsOnly.length >= 4 -> "•••• •••• •••• ${digitsOnly.takeLast(4)}"
            digitsOnly.isNotEmpty() -> digitsOnly
            else -> "Не указано"
        }
    }
}