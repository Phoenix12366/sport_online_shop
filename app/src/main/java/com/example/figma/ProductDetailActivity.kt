package com.example.figma

import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Base64
import android.util.Log
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ProductDetailActivity : AppCompatActivity() {
    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth
    private lateinit var imageView: ImageView
    private lateinit var imageButtonCart: ImageButton
    private lateinit var imageButtonCartIMG: ImageButton
    private lateinit var imageButtonFavorite: ImageButton // Новая кнопка избранного
    private lateinit var textViewName: TextView
    private lateinit var textViewMark: TextView
    private lateinit var textViewDescription: TextView
    private lateinit var textViewPrice: TextView
    private lateinit var recyclerViewColorOptions: RecyclerView
    private lateinit var colorAdapter: ColorAdapter
    private var isFavorite = false
    private lateinit var currentProduct: Product

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_product_detail)

        // Инициализация Firebase
        db = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()

        // Инициализация view элементов
        initViews()

        // Получение продукта из intent
        currentProduct = intent.getSerializableExtra("PRODUCT") as? Product ?: run {
            finish()
            return
        }

        // Установка данных продукта
        setupProductData(currentProduct)

        // Настройка кнопок
        setupButtons()

        // Проверка состояния избранного
        checkFavoriteStatus()
    }

    private fun initViews() {
        imageView = findViewById(R.id.imageProductDetail)
        textViewName = findViewById(R.id.tvProductNameDetail)
        textViewMark = findViewById(R.id.tvProductMarkDetail)
        textViewDescription = findViewById(R.id.tvProductDescriptionDetail)
        textViewPrice = findViewById(R.id.tvProductPriceDetail)
        recyclerViewColorOptions = findViewById(R.id.recyclerViewColorOptions)
        imageButtonCart = findViewById(R.id.imageButton3)
        imageButtonCartIMG = findViewById(R.id.cart_btn)
        imageButtonFavorite = findViewById(R.id.favorite_btn) // Инициализация кнопки избранного

        val backBtn: ImageButton = findViewById(R.id.back_button)
        backBtn.setOnClickListener { finish() }
    }

    private fun setupProductData(product: Product) {
        textViewName.text = product.name
        textViewMark.text = product.mark
        textViewDescription.text = product.description
        textViewPrice.text = "$${product.price}"

        // Загрузка изображения
        if (!product.imageBase64.isNullOrEmpty()) {
            try {
                val decodedString = Base64.decode(product.imageBase64, Base64.DEFAULT)
                val decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.size)
                imageView.setImageBitmap(decodedByte)
            } catch (e: Exception) {
                imageView.setImageResource(R.drawable.aksii)
            }
        } else {
            imageView.setImageResource(R.drawable.aksii)
        }

        // Настройка RecyclerView для цветов
        recyclerViewColorOptions.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        colorAdapter = ColorAdapter(product.colorImages) { colorImage ->
            val decodedString = Base64.decode(colorImage, Base64.DEFAULT)
            val decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.size)
            imageView.setImageBitmap(decodedByte)
        }
        recyclerViewColorOptions.adapter = colorAdapter
    }

    private fun setupButtons() {
        imageButtonCartIMG.setOnClickListener {
            startActivity(Intent(this, BagActivity::class.java))
        }

        imageButtonCart.setOnClickListener {
            addToCart()
        }

        imageButtonFavorite.setOnClickListener {
            toggleFavorite()
        }
    }

    private fun addToCart() {
        val userId = auth.currentUser?.uid ?: return

        val order = hashMapOf(
            "IdProduct" to currentProduct.idproduct.toString(),
            "name" to currentProduct.name,
            "mark" to currentProduct.mark,
            "description" to currentProduct.description,
            "imageBase64" to currentProduct.imageBase64,
            "price" to currentProduct.price.toDouble()
        )

        db.collection("users").document(userId).collection("bag").add(order)
            .addOnSuccessListener {
                Toast.makeText(this, "Товар добавлен в корзину", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Ошибка: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun checkFavoriteStatus() {
        val userId = auth.currentUser?.uid ?: return
        val productId = currentProduct.idproduct.toString()

        db.collection("users").document(userId).collection("love")
            .whereEqualTo("IdProduct", productId)
            .get()
            .addOnSuccessListener { documents ->
                isFavorite = !documents.isEmpty
                updateFavoriteButton()
            }
            .addOnFailureListener { e ->
                Log.e("ProductDetail", "Error checking favorite status", e)
            }
    }

    private fun toggleFavorite() {
        val userId = auth.currentUser?.uid ?: return
        val productId = currentProduct.idproduct.toString()

        val productData = hashMapOf(
            "IdProduct" to productId,
            "name" to currentProduct.name,
            "mark" to currentProduct.mark,
            "description" to currentProduct.description,
            "imageBase64" to currentProduct.imageBase64,
            "price" to currentProduct.price.toDouble()
        )

        if (isFavorite) {
            // Удаляем из избранного
            db.collection("users").document(userId).collection("love")
                .whereEqualTo("IdProduct", productId)
                .get()
                .addOnSuccessListener { documents ->
                    for (document in documents) {
                        db.collection("users").document(userId).collection("love")
                            .document(document.id)
                            .delete()
                            .addOnSuccessListener {
                                isFavorite = false
                                updateFavoriteButton()
                                Toast.makeText(this, "Удалено из избранного", Toast.LENGTH_SHORT).show()
                            }
                    }
                }
        } else {
            // Добавляем в избранное
            db.collection("users").document(userId).collection("love")
                .add(productData)
                .addOnSuccessListener {
                    isFavorite = true
                    updateFavoriteButton()
                    Toast.makeText(this, "Добавлено в избранное", Toast.LENGTH_SHORT).show()
                }
        }
    }

    private fun updateFavoriteButton() {
        val drawableRes = if (isFavorite) {
            R.drawable.r_serdse
        } else {
            R.drawable.a_serdse
        }
        imageButtonFavorite.setImageResource(drawableRes)
    }
}