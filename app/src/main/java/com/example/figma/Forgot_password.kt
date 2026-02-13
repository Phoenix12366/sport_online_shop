package com.example.figma

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Patterns
import android.view.LayoutInflater
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class Forgot_password : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var sendButton: Button
    private lateinit var emailInput: EditText
    private lateinit var backButton: ImageButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_forgot_password) // Убедитесь, что имя layout файла совпадает

        // Инициализация Firebase Auth
        auth = FirebaseAuth.getInstance()

        // Инициализация UI элементов
        sendButton = findViewById(R.id.buttonReset)
        emailInput = findViewById(R.id.editTextTextEmailForgot)
        backButton = findViewById(R.id.back_button)

        // Обработчик кнопки отправки
        sendButton.setOnClickListener {
            val email = emailInput.text.toString().trim()

            if (email.isEmpty()) {
                Toast.makeText(this, "Введите ваш email", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                Toast.makeText(this, "Введите корректный email", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            sendPasswordResetEmail(email)
        }

        // Обработчик кнопки "Назад"
        backButton.setOnClickListener {
            finish() // Закрываем текущую активность
        }

    }

    private fun sendPasswordResetEmail(email: String) {
        auth.sendPasswordResetEmail(email)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    showSuccessDialog()
                } else {
                    Toast.makeText(
                        this,
                        "Ошибка: ${task.exception?.message ?: "Неизвестная ошибка"}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
    }

    private fun showSuccessDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_success, null)
        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(false) // Чтобы нельзя было закрыть диалог кнопкой "Назад"
            .create()

        // Настройка внешнего вида диалога
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        dialog.show()

        // Автоматическое закрытие через 5 секунд
        Handler(Looper.getMainLooper()).postDelayed({
            dialog.dismiss()
            // Возврат на экран авторизации
            startActivity(Intent(this, AuthActivity::class.java))
            finish()
        }, 5000)
    }
}