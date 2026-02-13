package com.example.figma

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class RegistrationActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registration)

        auth = FirebaseAuth.getInstance()

        val emailEditText = findViewById<EditText>(R.id.editTextTextEmail2)
        val passwordEditText = findViewById<EditText>(R.id.editTextTextPassword2)
        val registerButton = findViewById<Button>(R.id.buttonAuthorisation)
        val loginTextView = findViewById<TextView>(R.id.textView7)
        val backButton : ImageButton = findViewById(R.id.back_button)

        backButton.setOnClickListener() {
            onBackPressed()
            finish()
        }

        registerButton.setOnClickListener {
            val email = emailEditText.text.toString()
            val password = passwordEditText.text.toString()

            registerUser(email, password)
        }

        loginTextView.setOnClickListener {
            val intent = Intent(this, AuthActivity::class.java)
            startActivity(intent)
        }
    }

    override fun onBackPressed() {
        super.onBackPressed() // Обрабатываем нажатие кнопки "Назад" по умолчанию
    }

    private fun registerUser(email: String, password: String) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    Toast.makeText(this, "Registration successful.", Toast.LENGTH_SHORT).show()
                    navigateToHomeScreen() // Перенаправление на главный экран
                } else {
                    Toast.makeText(this, "Registration failed: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                }
            }
    }

    private fun navigateToHomeScreen() {
        val intent = Intent(this, MainScreen::class.java)
        startActivity(intent)
        finish() // Закрываем текущую активность
    }
}
