@file:Suppress("DEPRECATION")

package com.example.figma

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

@SuppressLint("CustomSplashScreen")
class SplashScreen : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        auth = FirebaseAuth.getInstance()

        if (auth.currentUser != null) {
            val intent = Intent(this, MainScreen::class.java)
            startActivity(intent)
            finish()
        } else {
            // Пользователь не авторизован, перенаправляем на экран авторизации
            val intent = Intent(this, OnBoard1Activity::class.java)
            startActivity(intent)
            finish()
        }
    }
}