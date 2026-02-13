package com.example.figma

import android.annotation.SuppressLint
import android.graphics.BitmapFactory
import android.util.Base64
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.figma.databinding.ItemCartBinding
import com.google.firebase.firestore.FirebaseFirestore

class BagAdapter(
    private val items: MutableList<BagActivity.CartItem>,
    private val actions: CartActions
) : RecyclerView.Adapter<BagAdapter.CartViewHolder>() {

    interface CartActions {
        fun onQuantityChanged(item: BagActivity.CartItem, newQuantity: Int)
        fun onItemRemoved(item: BagActivity.CartItem)
    }

    var activeDeletePosition = -1
    var activePlusMinusPosition = -1

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val binding = ItemCartBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CartViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        holder.bind(items[position], position)
    }

    override fun getItemCount() = items.size

    fun showDeleteButton(position: Int) {
        if (activeDeletePosition == position) {
            resetItem(position)
            return
        }

        resetActiveItems()
        activeDeletePosition = position
        notifyItemChanged(position)
    }

    fun showPlusMinusMenu(position: Int) {
        if (activePlusMinusPosition == position) {
            resetItem(position)
            return
        }

        resetActiveItems()
        activePlusMinusPosition = position
        notifyItemChanged(position)
    }

    private fun resetActiveItems() {
        val oldDelete = activeDeletePosition
        val oldPlusMinus = activePlusMinusPosition
        activeDeletePosition = -1
        activePlusMinusPosition = -1
        if (oldDelete != -1) notifyItemChanged(oldDelete)
        if (oldPlusMinus != -1) notifyItemChanged(oldPlusMinus)
    }

    fun resetItem(position: Int) {
        activeDeletePosition = -1
        activePlusMinusPosition = -1
        notifyItemChanged(position)
    }

    inner class CartViewHolder(private val binding: ItemCartBinding) :
        RecyclerView.ViewHolder(binding.root) {

        private var currentPosition = -1
        private lateinit var currentItem: BagActivity.CartItem

        fun bind(item: BagActivity.CartItem, position: Int) {
            currentPosition = position
            currentItem = item

            setupProductInfo()
            setupDeleteButton()
            setupPlusMinusMenu()
            setupSwipeStates()
            updateQuantityText()
        }

        private fun updateQuantityText() {
            binding.quantityText.text = currentItem.quantity.toString()
        }

        init {
            binding.deleteButton.post {
                binding.deleteButton.layoutParams.width = 58.dpToPx()
            }
            binding.plusMinusMenu.post {
                binding.plusMinusMenu.layoutParams.width = 58.dpToPx()
            }
        }

        private fun Int.dpToPx(): Int {
            return (this * itemView.resources.displayMetrics.density).toInt()
        }

        @SuppressLint("SetTextI18n")
        private fun setupProductInfo() {
            binding.productNameTextView.text = currentItem.name
            binding.productPriceTextView.text = "₽${"%.2f".format(currentItem.price * currentItem.quantity)}"

            // Устанавливаем изображение из Base64
            val bitmap = currentItem.getImageBitmap()
            if (bitmap != null) {
                binding.productImageView.setImageBitmap(bitmap)
            } else {
                // Если нет изображения, загружаем из Firestore по ID
                loadProductImageFromFirestore()
            }
        }

        private fun loadProductImageFromFirestore() {
            val sneakerId = currentItem.productId.split("_")[0]
            val color = currentItem.productId.split("_").getOrNull(1) ?: ""

            FirebaseFirestore.getInstance().collection("sneakers")
                .document(sneakerId)
                .get()
                .addOnSuccessListener { document ->
                    val imageBase64 = document.getString("imageBase64")
                    if (!imageBase64.isNullOrEmpty()) {
                        val bitmap = try {
                            val decodedBytes = Base64.decode(imageBase64, Base64.DEFAULT)
                            BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size)
                        } catch (e: Exception) {
                            null
                        }
                        bitmap?.let {
                            binding.productImageView.setImageBitmap(it)
                        } ?: setPlaceholderImage(color)
                    } else {
                        setPlaceholderImage(color)
                    }
                }
                .addOnFailureListener {
                    setPlaceholderImage(color)
                }
        }

        @SuppressLint("DiscouragedApi")
        private fun setPlaceholderImage(color: String) {
            val normalizedColor = color.lowercase().replace(" ", "_").replace("[^a-z_]".toRegex(), "")
            val resourceName = "placeholder_product_$normalizedColor"
            val resourceId = binding.root.context.resources.getIdentifier(
                resourceName, "drawable", binding.root.context.packageName
            )
            binding.productImageView.setImageResource(
                if (resourceId != 0) resourceId else R.drawable.placeholder_product
            )
        }

        private fun setupDeleteButton() {
            binding.deleteButton.visibility = if (activeDeletePosition == currentPosition) View.VISIBLE else View.GONE
            binding.deleteButton1.setOnClickListener {
                actions.onItemRemoved(currentItem)
                resetItem(currentPosition)
            }
        }

        private fun setupPlusMinusMenu() {
            binding.plusMinusMenu.visibility = if (activePlusMinusPosition == currentPosition) View.VISIBLE else View.GONE
            binding.plusButton.setOnClickListener {
                val newQuantity = currentItem.quantity + 1
                actions.onQuantityChanged(currentItem, newQuantity)
            }
            binding.minusButton.setOnClickListener {
                if (currentItem.quantity > 1) {
                    val newQuantity = currentItem.quantity - 1
                    actions.onQuantityChanged(currentItem, newQuantity)
                }
            }
        }

        private fun setupSwipeStates() {
            val params = binding.contentLayout.layoutParams as ViewGroup.LayoutParams

            when {
                activeDeletePosition == currentPosition -> {
                    params.width = binding.root.width - 58.dpToPx()
                    binding.contentLayout.translationX = -58.dpToPx().toFloat()
                }
                activePlusMinusPosition == currentPosition -> {
                    params.width = binding.root.width - 58.dpToPx()
                    binding.contentLayout.translationX = 58.dpToPx().toFloat()
                }
                else -> {
                    params.width = ViewGroup.LayoutParams.MATCH_PARENT
                    binding.contentLayout.translationX = 0f
                }
            }
            binding.contentLayout.layoutParams = params
        }
    }
}