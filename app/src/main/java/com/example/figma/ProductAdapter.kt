package com.example.figma

import android.content.Intent
import android.graphics.BitmapFactory
import android.util.Base64
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ProductAdapter(private val productList: List<Product>) : RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    private val favoritesMap = mutableMapOf<String, Boolean>() // Хранит productId -> isFavorite

    class ProductViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imageView: ImageView = itemView.findViewById(R.id.imageProduct)
        val textViewName: TextView = itemView.findViewById(R.id.tvProductName)
        val textViewPrice: TextView = itemView.findViewById(R.id.tvProductPrice)
        val btnAddToCart: ImageButton = itemView.findViewById(R.id.add_to_cart)
        val btnFavorite: ImageButton = itemView.findViewById(R.id.serdse)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_product, parent, false)
        return ProductViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        val product = productList[position]
        holder.textViewName.text = product.name
        holder.textViewPrice.text = "$${product.price}"

        // Декодирование изображения продукта
        if (product.imageBase64.isNotEmpty()) {
            try {
                val decodedString = Base64.decode(product.imageBase64, Base64.DEFAULT)
                val decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.size)
                holder.imageView.setImageBitmap(decodedByte)
            } catch (e: Exception) {
                Log.e("ProductAdapter", "Error decoding image", e)
                holder.imageView.setImageResource(R.drawable.aksii)
            }
        } else {
            holder.imageView.setImageResource(R.drawable.aksii)
        }

        // Инициализация Firebase
        db = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()
        val userId = auth.currentUser?.uid ?: return

        val productId = product.idproduct.toString()
        val productData = hashMapOf<String, Any>(
            "IdProduct" to productId,
            "name" to product.name,
            "mark" to product.mark,
            "description" to product.description,
            "imageBase64" to product.imageBase64,
            "price" to product.price.toDouble(),
            "timestamp" to System.currentTimeMillis() // Добавляем timestamp для сортировки
        )

        // Проверяем текущее состояние избранного
        checkFavoriteStatus(userId, productId, holder)

        // Обработчик кнопки избранного
        holder.btnFavorite.setOnClickListener {
            toggleFavorite(userId, productId, productData, holder)
        }

        // Остальные обработчики...
        holder.btnAddToCart.setOnClickListener {
            db.collection("users").document(userId).collection("bag")
                .add(productData)
                .addOnSuccessListener {
                    Log.d("ProductAdapter", "Product added to cart")
                }
                .addOnFailureListener { e ->
                    Log.e("ProductAdapter", "Error adding to cart", e)
                }
        }

        holder.itemView.setOnClickListener {
            val context = holder.itemView.context
            val intent = Intent(context, ProductDetailActivity::class.java)
            intent.putExtra("PRODUCT", product)
            context.startActivity(intent)
        }
    }

    private fun checkFavoriteStatus(userId: String, productId: String, holder: ProductViewHolder) {
        db.collection("users").document(userId).collection("love")
            .whereEqualTo("IdProduct", productId)
            .limit(1) // Ограничиваем одним документом
            .get()
            .addOnSuccessListener { documents ->
                if (!documents.isEmpty) {
                    // Продукт в избранном
                    favoritesMap[productId] = true
                    updateFavoriteButton(holder, true)
                } else {
                    // Продукт не в избранном
                    favoritesMap[productId] = false
                    updateFavoriteButton(holder, false)
                }
            }
            .addOnFailureListener { e ->
                Log.e("ProductAdapter", "Error checking favorite status", e)
                updateFavoriteButton(holder, false)
            }
    }

    private fun toggleFavorite(
        userId: String,
        productId: String,
        productData: HashMap<String, Any>,
        holder: ProductViewHolder
    ) {
        val isCurrentlyFavorite = favoritesMap[productId] ?: false

        if (isCurrentlyFavorite) {
            // Удаляем из избранного
            db.collection("users").document(userId).collection("love")
                .whereEqualTo("IdProduct", productId)
                .limit(1)
                .get()
                .addOnSuccessListener { documents ->
                    if (!documents.isEmpty) {
                        val documentId = documents.documents[0].id
                        db.collection("users").document(userId).collection("love")
                            .document(documentId)
                            .delete()
                            .addOnSuccessListener {
                                favoritesMap[productId] = false
                                updateFavoriteButton(holder, false)
                                Log.d("ProductAdapter", "Removed from favorites")
                            }
                            .addOnFailureListener { e ->
                                Log.e("ProductAdapter", "Error removing from favorites", e)
                            }
                    }
                }
        } else {
            // Добавляем в избранное (создаем новый документ)
            db.collection("users").document(userId).collection("love")
                .add(productData)
                .addOnSuccessListener { documentReference ->
                    favoritesMap[productId] = true
                    updateFavoriteButton(holder, true)
                    Log.d("ProductAdapter", "Added to favorites with ID: ${documentReference.id}")
                }
                .addOnFailureListener { e ->
                    Log.e("ProductAdapter", "Error adding to favorites", e)
                }
        }
    }

    private fun updateFavoriteButton(holder: ProductViewHolder, isFavorite: Boolean) {
        val drawableRes = if (isFavorite) {
            R.drawable.a_serdse // Заполненное сердце
        } else {
            R.drawable.r_serdse // Контур сердца
        }
        holder.btnFavorite.setImageResource(drawableRes)
    }

    override fun getItemCount() = productList.size
}
