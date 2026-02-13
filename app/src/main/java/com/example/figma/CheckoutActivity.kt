package com.example.figma

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.text.method.PasswordTransformationMethod
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.figma.databinding.ActivityCheckoutBinding
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FirebaseFirestore
import timber.log.Timber
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CheckoutActivity : AppCompatActivity() {
    private lateinit var binding: ActivityCheckoutBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    private var isEmailVisible = false
    private var isPhoneVisible = false
    private var isAddressVisible = false
    private var isCardVisible = false
    private var cartItems = mutableListOf<Order.Product>()
    private var totalAmount = 0.0
    private var deliveryAmount = 0
    private var totalWithDelivery = 0.0
    private var originalEmail = ""
    private var originalPhone = ""
    private var originalAddress = ""
    private var originalCardNumber = ""
    private var isRepeatingOrder = false

    @SuppressLint("SetTextI18n")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCheckoutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        setupViews()
        loadUserData()
        setupButtons()

        @Suppress("DEPRECATION") val orderToRepeat = intent.getParcelableExtra<Order>("REPEAT_ORDER")
        if (orderToRepeat != null) {
            loadOrderData(orderToRepeat)
            isRepeatingOrder = true
        } else {
            loadCartData()
        }
    }

    private fun loadOrderData(order: Order) {
        val userId = auth.currentUser?.uid ?: return
        val orderRef = db.collection("users").document(userId).collection("orders").document(order.orderId)
        orderRef.get().addOnSuccessListener { document ->
            if (document.exists()) {
                val data = document.data ?: return@addOnSuccessListener
                val email = data["email"] as? String ?: ""
                val phone = data["phoneNumber"] as? String ?: ""
                val address = data["address"] as? String ?: ""
                val cardNumber = data["cardNumber"] as? String ?: ""

                binding.emailText.text = maskEmail(email)
                binding.phoneText.text = maskPhone(phone)
                binding.addressText.text = address
                updateCardInfo(cardNumber)
                originalEmail = email
                originalPhone = phone
                originalAddress = address
                originalCardNumber = cardNumber

                val productsRef = db.collection("users").document(userId)
                    .collection("orders").document(order.orderId).collection("products")
                productsRef.get().addOnSuccessListener { productsSnapshot ->
                    cartItems.clear()
                    productsSnapshot.documents.forEach { productDoc ->
                        val product = Order.Product(
                            productId = productDoc.id,
                            name = productDoc.getString("name") ?: "",
                            price = productDoc.getDouble("price") ?: 0.0,
                            quantity = productDoc.getLong("quantity")?.toInt() ?: 1,
                            imageBase64 = productDoc.getString("imageBase64").toString()
                        )
                        Log.d("orderId", "order.orderId: ${order.orderId}")
                        cartItems.add(product)
                    }
                    updateTotalAmount()
                }
            }
        }
    }

    private fun loadCartData() {
        val userId = auth.currentUser?.uid ?: return
        db.collection("users").document(userId).collection("bag")
            .addSnapshotListener { snapshot, _ ->
                cartItems.clear()
                snapshot?.documents?.forEach { doc ->
                    val item = Order.Product(
                        productId = doc.id,
                        name = doc.getString("name") ?: "",
                        price = doc.getDouble("price") ?: 0.0,
                        quantity = doc.getLong("quantity")?.toInt() ?: 1,
                        imageBase64 = doc.getString("imageBase64").toString()
                    )
                    cartItems.add(item)
                }
                updateTotalAmount()
            }
    }

    @SuppressLint("SetTextI18n")
    private fun updateTotalAmount() {
        totalAmount = cartItems.sumOf { it.price * it.quantity }
        deliveryAmount = cartItems.size * 20
        totalWithDelivery = totalAmount + deliveryAmount

        binding.totalAmount.text = "Р${"%.2f".format(totalAmount)}"
        binding.deliveryAmount.text = "Р$deliveryAmount"
        binding.totalWithDelivery.text = "Р${"%.2f".format(totalWithDelivery)}"
    }

    private fun setupViews() {
        binding.backButton.setOnClickListener { finish() }
        binding.bagTitle.text = "Сегодня"
    }

    private fun loadUserData() {
        val userId = auth.currentUser?.uid ?: return
        db.collection("users").document(userId)
            .addSnapshotListener { document, _ ->
                document?.let {
                    originalEmail = it.getString("email") ?: ""
                    originalPhone = it.getString("phoneNumber") ?: ""
                    originalAddress = it.getString("address") ?: ""
                    originalCardNumber = it.getString("cardNumber") ?: ""

                    binding.emailText.text = maskEmail(originalEmail)
                    binding.phoneText.text = maskPhone(originalPhone)
                    binding.addressText.text = originalAddress
                    updateCardInfo(originalCardNumber)
                }
            }
    }

    private fun setupButtons() {
        binding.emailEditButton.setOnClickListener { showInputDialog("email") }
        binding.phoneEditButton.setOnClickListener { showInputDialog("phone") }
        binding.addressEditButton.setOnClickListener { showInputDialog("address") }
        binding.cardEditButton.setOnClickListener { showInputDialog("card") }
        binding.checkoutButton.setOnClickListener {
            placeOrder()
        }
    }


    private fun showInputDialog(type: String) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_input, null)
        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()

        val inputEditText = dialogView.findViewById<EditText>(R.id.inputEditText)
        val saveButton = dialogView.findViewById<Button>(R.id.saveButton)

        when (type) {
            "email" -> {
                inputEditText.hint = "Введите email"
                inputEditText.inputType = InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
            }
            "phone" -> {
                inputEditText.hint = "Введите телефон"
                inputEditText.inputType = InputType.TYPE_CLASS_PHONE
            }
            "address" -> {
                inputEditText.hint = "Введите адресс"
                inputEditText.inputType = InputType.TYPE_TEXT_VARIATION_POSTAL_ADDRESS
            }
            "card" -> {
                inputEditText.hint = "Введите номер карты"
                inputEditText.transformationMethod = PasswordTransformationMethod.getInstance()
            }
        }

        saveButton.setOnClickListener {
            val input = inputEditText.text.toString()
            when (type) {
                "email" -> {
                    binding.emailText.text = input
                    originalEmail = input
                }
                "phone" -> {
                    binding.phoneText.text = input
                    originalPhone = input
                }
                "address" -> {
                    binding.addressText.text = input
                    originalAddress = input
                }
                "card" -> {
                    binding.cardNumberText.text = input
                    originalCardNumber = input
                    updateCardInfo(input)
                    val userId = auth.currentUser?.uid ?: return@setOnClickListener
                    db.collection("users").document(userId)
                        .update("cardNumber", input)
                        .addOnSuccessListener {
                            Timber.d("Card number updated successfully")
                        }
                        .addOnFailureListener { e ->
                            Timber.e("Failed to update card number: ${e.message}")
                        }
                }
            }
            updateAllFieldsVisibility()
            dialog.dismiss()
        }
        dialog.show()
    }

    private fun updateAllFieldsVisibility() {
        isEmailVisible = true
        isPhoneVisible = true
        isAddressVisible = true
        isCardVisible = true

        binding.emailText.text = originalEmail
        binding.phoneText.text = originalPhone
        binding.addressText.text = originalAddress
        binding.cardNumberText.text = originalCardNumber
    }

    private fun maskEmail(email: String): String {
        return if (!isEmailVisible) {
            val parts = email.split("@")
            if (parts.size != 2 || parts[0].isEmpty() || parts[1].isEmpty()) {
                return email
            }
            val localPart = parts[0]
            val domain = parts[1]

            // Handle short email local parts
            when {
                localPart.length <= 2 -> "${localPart.first()}***@$domain"
                else -> "${localPart.first()}***${localPart.last()}@$domain"
            }
        } else {
            email
        }
    }

    private fun maskPhone(phone: String): String {
        return if (!isPhoneVisible) {
            when {
                phone.length <= 4 -> phone // Don't mask very short numbers
                else -> "${phone.take(2)}****${phone.takeLast(2)}"
            }
        } else {
            phone
        }
    }

    private fun maskCardNumber(cardNumber: String): String {
        return if (!isCardVisible) {
            val parts = cardNumber.split(" ")
            if (parts.size == 4) {
                "**** **** ${parts[2]} ${parts[3]}"
            } else {
                cardNumber
            }
        } else {
            cardNumber
        }
    }

    @SuppressLint("SetTextI18n")
    private fun updateCardInfo(cardNumber: String) {
        if (cardNumber.isNotEmpty()) {
            binding.cardNameText.text = "DbL Card"
            binding.cardNumberText.text = maskCardNumber(cardNumber)
        } else {
            binding.cardNameText.text = "Номер карты"
            binding.cardNumberText.text = ""
        }
    }

    @SuppressLint("DefaultLocale")
    private fun placeOrder() {
        val userId = auth.currentUser?.uid ?: return
        val email = originalEmail
        val phone = originalPhone
        val address = originalAddress
        val cardNumber = originalCardNumber

        if (email.isEmpty() || phone.isEmpty() || address.isEmpty() || cardNumber.isEmpty()) {
            Toast.makeText(this, "Пожалуйста, заполните все поля", Toast.LENGTH_SHORT).show()
            return
        }

        // Генерация уникального числового ID
        val orderId = generateUniqueNumericId()

        val orderData = hashMapOf(
            "email" to email,
            "phoneNumber" to phone,
            "address" to address,
            "cardNumber" to cardNumber,
            "total_amount" to totalAmount,
            "delivery_amount" to deliveryAmount,
            "total_with_delivery" to totalWithDelivery,
            "timestamp" to Timestamp.now(),
            "orderId" to orderId
        )

        val batch = db.batch()
        val orderRef = db.collection("users").document(userId)
            .collection("orders").document(orderId)
        batch.set(orderRef, orderData)

        // Сохранение товаров заказа
        cartItems.forEach { item ->
            val productRef = orderRef.collection("products").document(item.productId)
            batch.set(productRef, hashMapOf(
                "price" to item.price,
                "productId" to item.productId,
                "quantity" to item.quantity,
                "name" to item.name,
                "imageBase64" to item.imageBase64
            ))
            Log.d("name", "name: ${item.name}")
        }

        // Очистка корзины, если это не повторный заказ
        if (!isRepeatingOrder) {
            val bagRef = db.collection("users").document(userId).collection("bag")
            bagRef.get().addOnSuccessListener { bagSnapshot ->
                val bagBatch = db.batch()
                bagSnapshot.forEach { document ->
                    bagBatch.delete(document.reference)
                }
                bagBatch.commit()
            }
        }

        batch.commit()
            .addOnSuccessListener {
                addNotification(orderId)
                showSuccessDialog()
            }
            .addOnFailureListener { e ->
                Timber.tag("CheckoutActivity").e(e, "Ошибка при оформлении заказа")
                Toast.makeText(this, "Ошибка при оформлении заказа", Toast.LENGTH_SHORT).show()
            }
    }

    // Генерация уникального числового ID
    private fun generateUniqueNumericId(): String {
        // Получаем текущее время в миллисекундах (13 цифр)
        val timestampPart = System.currentTimeMillis().toString()

        // Добавляем 4 случайных цифры для уникальности
        val randomPart = (1000..9999).random().toString()

        // Объединяем и возвращаем (всего 17 цифр)
        return timestampPart + randomPart
    }

    private fun addNotification(orderId: String) {
        val userId = auth.currentUser?.uid ?: return
        val timestamp = Timestamp.now()
        val sdf = SimpleDateFormat("dd.MM.yyyy, HH:mm", Locale.getDefault())
        val formattedDate = sdf.format(Date())

        val notification = Notification(
            heading = "Заказ № $orderId успешно оформлен!",
            info = "Уважаемый клиент! Рады сообщить, что ваш заказ успешно оформлен. Доставка займет от 1 до 3 дней. Благодарим за доверие!",
            data = formattedDate,
            timestamp = timestamp
        )

        val notificationsRef = db.collection("users").document(userId).collection("notifications")
        notificationsRef.document(orderId).set(notification)
    }

    private fun showSuccessDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_success_order, null)
        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()

        dialogView.findViewById<ImageButton>(R.id.back_to_buy_button).setOnClickListener {
            startActivity(Intent(this, MainScreen::class.java))
            finish()
        }

        dialog.show()
    }
}