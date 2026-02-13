package com.example.figma

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.figma.databinding.ActivityOrdersBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import android.view.View
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import timber.log.Timber
import java.util.Locale

class OrdersActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOrdersBinding
    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth
    private lateinit var adapter: OrderAdapter
    private val orders = mutableListOf<Order>()
    private var ordersListener: ListenerRegistration? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOrdersBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()

        setupRecyclerView()
        setupSwipeGestures()
        loadOrders()
        setupBackButton()
    }

    private fun setupRecyclerView() {
        adapter = OrderAdapter(object : OrderAdapter.OrderActions {
            override fun onOrderDeleted(orderId: String) {
                deleteOrder(orderId)
            }

            override fun onOrderReplayed(order: Order) {
                replayOrder(order)
            }

            override fun onOrderClicked(orderId: String) {
                val intent = Intent(this@OrdersActivity, OrderDetailActivity::class.java)
                intent.putExtra("ORDER_ID", orderId)
                startActivity(intent)
            }
        })

        binding.ordersRecycler.apply {
            layoutManager = LinearLayoutManager(this@OrdersActivity)
            adapter = this@OrdersActivity.adapter
        }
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
                        if (adapter.activeReplayPosition == position) {
                            adapter.resetItem(position)
                        } else {
                            adapter.showReplayButton(position)
                        }
                    }
                }
                adapter.notifyItemChanged(position)
            }

            override fun getSwipeDirs(recyclerView: RecyclerView, viewHolder: RecyclerView.ViewHolder): Int {
                return if (viewHolder is OrderAdapter.OrderViewHolder) {
                    super.getSwipeDirs(recyclerView, viewHolder)
                } else 0
            }
        }
        ItemTouchHelper(swipeHelper).attachToRecyclerView(binding.ordersRecycler)
    }

    private fun loadOrders() {
        val userId = auth.currentUser?.uid ?: return

        ordersListener = db.collection("users").document(userId).collection("orders")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, _ ->
                val orders = mutableListOf<Order>()
                val orderNumbers = mutableListOf<String>()

                snapshot?.documents?.forEach { doc ->
                    orderNumbers.add(doc.id)
                }

                if (orderNumbers.isEmpty()) {
                    binding.emptyOrdersText.visibility = View.VISIBLE
                    binding.ordersRecycler.visibility = View.GONE
                    binding.ordersProgressBar.visibility = View.GONE
                    return@addSnapshotListener
                }

                loadOrdersSequentially(userId, orderNumbers, orders)
            }
    }

    private fun loadOrdersSequentially(userId: String, orderNumbers: List<String>, currentOrders: MutableList<Order>) {
        if (orderNumbers.isEmpty()) {
            adapter.submitList(groupOrdersByDate(currentOrders))
            binding.ordersProgressBar.visibility = View.GONE
            binding.ordersRecycler.visibility = View.VISIBLE
            return
        }

        val orderId = orderNumbers.first()
        val orderRef = db.collection("users").document(userId).collection("orders").document(orderId)

        orderRef.get().addOnSuccessListener { document ->
            if (document.exists()) {
                val order = Order(
                    orderId = document.id,
                    orderNumber = document.id,
                    timestamp = document.getTimestamp("timestamp"),
                    totalAmount = document.getDouble("total_amount") ?: 0.0,
                    deliveryAmount = (document.get("delivery_amount") as? Number)?.toInt() ?: 0,
                    products = mutableListOf()
                )

                val productsRef = db.collection("users").document(userId)
                    .collection("orders").document(orderId).collection("products")

                productsRef.get().addOnSuccessListener { productsSnapshot ->
                    productsSnapshot.documents.forEach { productDoc ->
                        val product = Order.Product(
                            productId = productDoc.id,
                            name = productDoc.getString("name") ?: "",
                            price = productDoc.getDouble("price") ?: 0.0,
                            quantity = productDoc.getLong("quantity")?.toInt() ?: 1,
                            imageBase64 = productDoc.getString("imageBase64").toString() ?: ""
                        )
                        order.products.add(product)
                    }
                    currentOrders.add(order)
                    loadOrdersSequentially(userId, orderNumbers.drop(1), currentOrders)
                }
            }
        }
    }

    private fun groupOrdersByDate(orders: List<Order>): List<Any> {
        val calendar = Calendar.getInstance()
        val today = calendar.time
        calendar.add(Calendar.DAY_OF_YEAR, -1)
        val yesterday = calendar.time

        val sdfDate = SimpleDateFormat("dd.MM.yy", Locale.getDefault())
        val recentlyOrders = mutableListOf<Order>()
        val yesterdayOrders = mutableListOf<Order>()
        val otherOrders = mutableMapOf<String, MutableList<Order>>()

        orders.forEach { order ->
            val orderDate = order.timestamp?.toDate() ?: return@forEach

            if (isSameDay(orderDate, today)) {
                recentlyOrders.add(order)
            } else if (isSameDay(orderDate, yesterday)) {
                yesterdayOrders.add(order)
            } else {
                val dateKey = sdfDate.format(orderDate)
                if (!otherOrders.containsKey(dateKey)) {
                    otherOrders[dateKey] = mutableListOf()
                }
                otherOrders[dateKey]?.add(order)
            }
        }

        val result = mutableListOf<Any>()
        if (recentlyOrders.isNotEmpty()) {
            result.add("Недавно")
            result.addAll(recentlyOrders)
        }
        if (yesterdayOrders.isNotEmpty()) {
            result.add("Вчера")
            result.addAll(yesterdayOrders)
        }
        otherOrders.forEach { (date, orders) ->
            result.add(date)
            result.addAll(orders)
        }

        return result
    }

    private fun isSameDay(date1: Date, date2: Date): Boolean {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(date1) == sdf.format(date2)
    }

    private fun setupBackButton() {
        binding.backButton.setOnClickListener {
            finish()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        ordersListener?.remove()
    }

    private fun deleteOrder(orderId: String) {
        val userId = auth.currentUser?.uid ?: return
        val orderRef = db.collection("users").document(userId).collection("orders").document(orderId)

        val productsRef = orderRef.collection("products")
        productsRef.get().addOnSuccessListener { productsSnapshot ->
            val batch = db.batch()
            productsSnapshot.documents.forEach { productDoc ->
                batch.delete(productDoc.reference)
            }
            batch.commit().addOnSuccessListener {
                orderRef.delete()
                    .addOnSuccessListener {
                        Timber.d("Order and its products deleted successfully")
                        adapter.submitList(groupOrdersByDate(orders.filter { it.orderId != orderId }))
                    }
                    .addOnFailureListener { e ->
                        Timber.e("Error deleting order: ${e.message}")
                    }
            }.addOnFailureListener { e ->
                Timber.e("Error getting products: ${e.message}")
            }
        }.addOnFailureListener { e ->
            Timber.e("Error getting products: ${e.message}")
        }
    }

    private fun replayOrder(order: Order) {
        val intent = Intent(this, CheckoutActivity::class.java)
        intent.putExtra("REPEAT_ORDER", order)
        startActivity(intent)
    }
}