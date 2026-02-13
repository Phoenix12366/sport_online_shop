package com.example.figma

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Base64
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.figma.databinding.ActivityBagBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import timber.log.Timber
import java.io.ByteArrayOutputStream

class BagActivity : AppCompatActivity() {
    private lateinit var binding: ActivityBagBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    private lateinit var adapter: BagAdapter
    private lateinit var snapshotListener: ListenerRegistration
    private val cartItems = mutableListOf<CartItem>()

    @SuppressLint("SetTextI18n", "NotifyDataSetChanged")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBagBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        setupRecyclerView()
        setupSwipeGestures()
        setupBackButton()
        loadCartItems()
    }

    private fun setupRecyclerView() {
        adapter = BagAdapter(cartItems, object : BagAdapter.CartActions {
            override fun onQuantityChanged(item: CartItem, newQuantity: Int) {
                updateCartItemQuantity(item.productId, newQuantity)
            }

            override fun onItemRemoved(item: CartItem) {
                removeCartItem(item.productId)
            }
        })

        binding.cartRecycler.apply {
            layoutManager = LinearLayoutManager(this@BagActivity)
            adapter = this@BagActivity.adapter
        }
    }

    // Метод для сохранения изображения в Firestore
    private fun saveImageToFirestore(productId: String, bitmap: Bitmap) {
        val userId = auth.currentUser?.uid ?: return
        val imageBase64 = convertBitmapToBase64(bitmap)

        db.collection("users").document(userId).collection("orders").document(productId)
            .update("imageBase64", imageBase64)
            .addOnSuccessListener {
                Timber.d("Image saved successfully for product $productId")
            }
            .addOnFailureListener { e ->
                Timber.e(e, "Error saving image for product $productId")
            }
    }

    // Конвертация Bitmap в Base64
    private fun convertBitmapToBase64(bitmap: Bitmap): String {
        val byteArrayOutputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, byteArrayOutputStream)
        val byteArray = byteArrayOutputStream.toByteArray()
        return Base64.encodeToString(byteArray, Base64.DEFAULT)
    }

    private fun setupSwipeGestures() {
        val swipeHelper = object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {
            override fun onMove(recyclerView: RecyclerView, viewHolder: RecyclerView.ViewHolder, target: RecyclerView.ViewHolder) = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.bindingAdapterPosition
                when (direction) {
                    ItemTouchHelper.LEFT -> {
                        if (adapter.activeDeletePosition == position) {
                            adapter.resetItem(position)
                        } else {
                            adapter.showDeleteButton(position)
                        }
                    }
                    ItemTouchHelper.RIGHT -> {
                        if (adapter.activePlusMinusPosition == position) {
                            adapter.resetItem(position)
                        } else {
                            adapter.showPlusMinusMenu(position)
                        }
                    }
                }
            }

            override fun getSwipeDirs(recyclerView: RecyclerView, viewHolder: RecyclerView.ViewHolder): Int {
                return if (viewHolder is BagAdapter.CartViewHolder) {
                    super.getSwipeDirs(recyclerView, viewHolder)
                } else 0
            }
        }

        ItemTouchHelper(swipeHelper).attachToRecyclerView(binding.cartRecycler)
    }

    private fun setupBackButton() {
        binding.backButton.setOnClickListener { finish() }
        binding.placeAnOrder.setOnClickListener {
            startActivity(Intent(this, CheckoutActivity::class.java))
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    private fun loadCartItems() {
        val userId = auth.currentUser?.uid ?: return
        snapshotListener = db.collection("users").document(userId).collection("bag")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Timber.e(error, "Error loading cart items")
                    return@addSnapshotListener
                }

                cartItems.clear()
                snapshot?.documents?.forEach { doc ->
                    try {
                        val price = when (val priceValue = doc["price"]) {
                            is Double -> priceValue
                            is Long -> priceValue.toDouble()
                            is Int -> priceValue.toDouble()
                            is String -> priceValue.toDoubleOrNull() ?: 0.0
                            else -> 0.0
                        }

                        val item = CartItem(
                            productId = doc.id,
                            quantity = doc.getLong("quantity")?.toInt() ?: 1,
                            price = price,
                            name = doc.getString("name") ?: doc.getString("name") ?: "",
                            imageBase64 = doc.getString("imageBase64") ?: ""
                        )
                        cartItems.add(item)
                    } catch (e: Exception) {
                        Timber.e(e, "Error parsing cart item: ${doc.id}")
                    }
                }

                updateUI()
                adapter.notifyDataSetChanged()
            }
    }

    @SuppressLint("SetTextI18n")
    private fun updateUI() {
        binding.itemsCount.text = "${cartItems.size} товаров"
        val total = cartItems.sumOf { it.price * it.quantity }
        val delivery = cartItems.size * 20
        val totalWithDelivery = total + delivery

        binding.totalAmount.text = "₽${"%.2f".format(total)}"
        binding.deliveryAmount.text = "₽$delivery"
        binding.totalWithDelivery.text = "₽${"%.2f".format(totalWithDelivery)}"
    }

    private fun updateCartItemQuantity(productId: String, newQuantity: Int) {
        val userId = auth.currentUser?.uid ?: return
        db.collection("users").document(userId).collection("bag").document(productId)
            .update("quantity", newQuantity)
    }

    private fun removeCartItem(productId: String) {
        val userId = auth.currentUser?.uid ?: return
        db.collection("users").document(userId)
            .collection("bag").document(productId)
            .delete()
            .addOnSuccessListener {
            }
            .addOnFailureListener { e ->
                Timber.tag("BagActivity").e(e, "Ошибка удаления товара")
            }
    }

    override fun onDestroy() {
        super.onDestroy()
        snapshotListener.remove()
    }

    data class CartItem(
        val productId: String,
        var quantity: Int,
        val price: Double,
        val name: String,
        val imageBase64: String
    ) {
        fun getImageBitmap(): Bitmap? {
            return try {
                val decodedBytes = Base64.decode(imageBase64, Base64.DEFAULT)
                BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size)
            } catch (e: Exception) {
                Timber.e(e, "Error decoding Base64 image")
                null
            }
        }
    }
}