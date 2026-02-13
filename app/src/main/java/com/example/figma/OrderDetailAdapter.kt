package com.example.figma

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.figma.databinding.ItemOrderDetailBinding
import kotlin.text.format

class OrderDetailAdapter : ListAdapter<Order.Product, OrderDetailAdapter.ProductViewHolder>(ProductDiffCallback()) {

    class ProductViewHolder(private val binding: ItemOrderDetailBinding) : RecyclerView.ViewHolder(binding.root) {

        @SuppressLint("SetTextI18n")
        fun bind(product: Order.Product) {
            // Сначала пробуем загрузить Base64 изображение
            product.imageBase64?.let { base64String ->
                if (base64String.isNotEmpty()) {
                    try {
                        Log.d("OrderDetailAdapter", "Decoding Base64 image")
                        val decodedBytes = Base64.decode(base64String, Base64.DEFAULT)
                        val bitmap = BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size)

                        Glide.with(binding.root)
                            .load(bitmap)
                            .placeholder(R.drawable.placeholder_product)
                            .error(getColorImageResource(product.toString()))
                            .into(binding.productImage)

                        setupProductInfo(product)
                        return
                    } catch (e: Exception) {
                        Log.e("OrderDetailAdapter", "Error decoding Base64 image", e)
                    }
                }
            }

            loadFallbackImage(product)
            setupProductInfo(product)
        }

        private fun loadFallbackImage(product: Order.Product) {
            val colorParts = product.productId.split("_")
            val color = if (colorParts.size > 1) colorParts[1] else "default"
            val resourceId = getColorImageResource(color)

            Glide.with(binding.root)
                .load(resourceId)
                .into(binding.productImage)
        }

        private fun setupProductInfo(product: Order.Product) {
            binding.productName.text = product.name
            val totalPrice = product.price * product.quantity
            binding.productPriceTextView.text = "₽${"%.2f".format(totalPrice)}"
            binding.quantityText.text = "${product.quantity} шт"
        }

        private fun getColorImageResource(color: String): Int {
            val normalizedColor = color.lowercase().replace(" ", "_").replace("[^a-z_]".toRegex(), "")
            return when (normalizedColor) {
                "beige" -> R.drawable.placeholder_product_beige
                "red" -> R.drawable.placeholder_product_red
                "white" -> R.drawable.placeholder_product_white
                "blue" -> R.drawable.placeholder_product_blue
                "black" -> R.drawable.placeholder_product_black
                else -> R.drawable.placeholder_product
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val binding = ItemOrderDetailBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ProductViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class ProductDiffCallback : DiffUtil.ItemCallback<Order.Product>() {
        override fun areItemsTheSame(oldItem: Order.Product, newItem: Order.Product): Boolean {
            return oldItem.productId == newItem.productId
        }

        override fun areContentsTheSame(oldItem: Order.Product, newItem: Order.Product): Boolean {
            return oldItem == newItem
        }
    }
}