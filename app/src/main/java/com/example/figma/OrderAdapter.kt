package com.example.figma

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.figma.databinding.ItemOrderBinding
import com.example.figma.databinding.ItemOrderHeaderBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.*

class OrderAdapter(private val actions: OrderActions) : ListAdapter<Any, RecyclerView.ViewHolder>(OrdersDiffCallback()) {

    private val headerViewType = 0
    private val orderViewType = 1

    var activeReplayPosition = -1
    var activeDeletePosition = -1

    private val db = FirebaseFirestore.getInstance()
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    interface OrderActions {
        fun onOrderDeleted(orderId: String)
        fun onOrderReplayed(order: Order)
        fun onOrderClicked(orderId: String)
    }

    override fun getItemViewType(position: Int): Int {
        return if (getItem(position) is String) headerViewType else orderViewType
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == headerViewType) {
            val binding = ItemOrderHeaderBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            HeaderViewHolder(binding)
        } else {
            val binding = ItemOrderBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            OrderViewHolder(binding)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = getItem(position)
        if (holder is OrderViewHolder && item is Order) {
            holder.bind(item)
        } else if (holder is HeaderViewHolder && item is String) {
            holder.bind(item)
        }
    }

    inner class HeaderViewHolder(private val binding: ItemOrderHeaderBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(date: String) {
            binding.dateText.text = date
        }
    }

    inner class OrderViewHolder(private val binding: ItemOrderBinding) :
        RecyclerView.ViewHolder(binding.root) {

        private var currentPosition = -1
        private var currentOrder: Order? = null

        init {
            binding.deleteButton.post {
                binding.deleteButton.layoutParams.width = 58.dpToPx()
            }
            binding.replayButton.post {
                binding.replayButton.layoutParams.width = 58.dpToPx()
            }
        }

        private fun Int.dpToPx(): Int {
            return (this * itemView.resources.displayMetrics.density).toInt()
        }

        private fun setupSwipeStates() {
            val params = binding.orderCard.layoutParams as ViewGroup.LayoutParams

            when {
                activeDeletePosition == currentPosition -> {
                    params.width = binding.root.width - 58.dpToPx()
                    binding.orderCard.translationX = -58.dpToPx().toFloat()
                }
                activeReplayPosition == currentPosition -> {
                    params.width = binding.root.width - 58.dpToPx()
                    binding.orderCard.translationX = 58.dpToPx().toFloat()
                }
                else -> {
                    params.width = ViewGroup.LayoutParams.MATCH_PARENT
                    binding.orderCard.translationX = 0f
                }
            }
            binding.orderCard.layoutParams = params
            setupDeleteButton()
            setupReplayButton()
        }

        private fun setupDeleteButton() {
            binding.deleteButton.visibility = if (activeDeletePosition == currentPosition) View.VISIBLE else View.GONE
            binding.deleteButton1.setOnClickListener {
                currentOrder?.let { order ->
                    actions.onOrderDeleted(order.orderId)
                    deleteAssociatedNotification(order.orderId)
                    resetItem(currentPosition)
                }
            }
        }

        private fun setupReplayButton() {
            binding.replayButton.visibility = if (activeReplayPosition == currentPosition) View.VISIBLE else View.GONE
            binding.replayButton1.setOnClickListener {
                currentOrder?.let { order ->
                    actions.onOrderReplayed(order)
                    resetItem(currentPosition)
                }
            }
        }

        @SuppressLint("SetTextI18n")
        fun bind(order: Order) {
            currentPosition = bindingAdapterPosition
            currentOrder = order

            val firstProduct = order.products.firstOrNull() ?: return
            val documentId = firstProduct.productId

            // Загрузка изображения (приоритет: Base64 из Firestore, затем цвет по ID)
            loadProductImage(firstProduct, documentId)

            binding.orderNumberCard.text = "№ ${order.orderNumber}"

            val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
            val time = sdf.format(order.timestamp?.toDate() ?: Date())
            binding.time.text = time

            binding.productName.text = firstProduct.name

            val decimalFormat = DecimalFormat("#.##")
            binding.totalAmount.text = "Р${decimalFormat.format(order.totalAmount)}"

            binding.deliveryAmount.text = "Р${decimalFormat.format(order.deliveryAmount)}"

            binding.root.setOnClickListener {
                actions.onOrderClicked(order.orderId)
            }

            setupSwipeStates()
        }

        private fun loadProductImage(product: Order.Product, documentId: String) {
            // Проверяем, есть ли Base64 изображение в продукте
            product.imageBase64?.let { base64String ->
                try {
                    val imageBytes = Base64.decode(base64String, Base64.DEFAULT)
                    val bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
                    binding.productImage.setImageBitmap(bitmap)
                    return
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            // Если Base64 нет или декодирование не удалось, используем цвет
            val color = getColorFromId(documentId)
            val resourceId = getResourceId(color)
            Glide.with(binding.root.context)
                .load(resourceId)
                .into(binding.productImage)
        }

        private fun deleteAssociatedNotification(orderId: String) {
            val userId = auth.currentUser?.uid ?: return
            db.collection("users").document(userId).collection("notifications").document(orderId).delete()
        }

        private fun getColorFromId(documentId: String): String {
            return documentId.split("_").lastOrNull() ?: ""
        }

        private fun getResourceId(color: String): Int {
            return when (color.lowercase()) {
                "blue" -> R.drawable.placeholder_product_blue
                "red" -> R.drawable.placeholder_product_red
                "white" -> R.drawable.placeholder_product_white
                "black" -> R.drawable.placeholder_product_black
                "beige" -> R.drawable.placeholder_product_beige
                else -> R.drawable.placeholder_product
            }
        }
    }

    // ... остальные методы класса OrderAdapter остаются без изменений ...
    fun showReplayButton(position: Int) {
        if (activeReplayPosition == position) {
            resetItem(position)
            return
        }

        resetActiveItems()
        activeReplayPosition = position
        notifyItemChanged(position)
    }

    fun showDeleteButton(position: Int) {
        if (activeDeletePosition == position) {
            resetItem(position)
            return
        }

        resetActiveItems()
        activeDeletePosition = position
        notifyItemChanged(position)
    }

    fun resetItem(position: Int) {
        activeReplayPosition = -1
        activeDeletePosition = -1
        notifyItemChanged(position)
    }

    private fun resetActiveItems() {
        val oldDelete = activeDeletePosition
        val oldReplay = activeReplayPosition
        activeDeletePosition = -1
        activeReplayPosition = -1
        if (oldDelete != -1) notifyItemChanged(oldDelete)
        if (oldReplay != -1) notifyItemChanged(oldReplay)
    }

    private class OrdersDiffCallback : DiffUtil.ItemCallback<Any>() {
        override fun areItemsTheSame(oldItem: Any, newItem: Any): Boolean {
            if (oldItem is String && newItem is String) {
                return oldItem == newItem
            } else if (oldItem is Order && newItem is Order) {
                return oldItem.orderId == newItem.orderId
            }
            return false
        }

        override fun areContentsTheSame(oldItem: Any, newItem: Any): Boolean {
            if (oldItem is String && newItem is String) {
                return oldItem == newItem
            } else if (oldItem is Order && newItem is Order) {
                return oldItem.orderId == newItem.orderId &&
                        oldItem.products.size == newItem.products.size &&
                        oldItem.products.zip(newItem.products).all { (oldOrder, newOrder) -> oldOrder == newOrder }
            }
            return false
        }
    }
}