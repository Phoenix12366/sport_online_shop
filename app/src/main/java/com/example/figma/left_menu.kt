package com.example.figma

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity

class left_menu : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_left_menu2)

        // Нахождение элементов меню
        val profileButton = findViewById<View>(R.id.profile)
        val trashButton = findViewById<View>(R.id.trash)
        val favoritesButton = findViewById<View>(R.id.button6)
        val notificationsButton = findViewById<View>(R.id.notifications)
        val exitButton = findViewById<View>(R.id.exit)
        val orders : Button = findViewById(R.id.orders)

        // Обработчик нажатия на "Профиль"
        profileButton.setOnClickListener {
            startActivity(Intent(this, ProfileFragment::class.java))
        }

        // Обработчик нажатия на "Корзина"
        trashButton.setOnClickListener {
            startActivity(Intent(this, BagActivity::class.java))
        }

        // Обработчик нажатия на "Избранное"
        favoritesButton.setOnClickListener {
            startActivity(Intent(this, LovelyFragment::class.java))
        }

        orders.setOnClickListener {
            startActivity(Intent(this, OrdersActivity::class.java))
        }

        // Обработчик нажатия на "Выйти"
        exitButton.setOnClickListener {
            startActivity(Intent(this, AuthActivity::class.java))
            finish() // Завершаем текущее приложение
        }
    }
}