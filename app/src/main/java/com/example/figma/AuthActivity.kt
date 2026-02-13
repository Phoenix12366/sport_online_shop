package com.example.figma

import android.annotation.SuppressLint
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import com.google.firebase.auth.FirebaseAuth

class AuthActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_auth)

        val create_user: TextView = findViewById(R.id.create_user)
        val recover: TextView = findViewById(R.id.recover)
        val backButton : ImageButton = findViewById(R.id.back_button)

        create_user.setOnClickListener() {
            val intent = Intent(this, RegistrationActivity::class.java)
            startActivity(intent)
        }

        recover.setOnClickListener() {
            val intent = Intent(this, Forgot_password::class.java)
            startActivity(intent)
        }
        backButton.setOnClickListener() {
            onBackPressed()
            finish()
        }

        auth = FirebaseAuth.getInstance()

        val emailEditText = findViewById<EditText>(R.id.editTextTextEmail2)
        val passwordEditText = findViewById<EditText>(R.id.editTextTextPassword2)
        val loginButton = findViewById<Button>(R.id.buttonAuthorisation)

        loginButton.setOnClickListener {
            val email = emailEditText.text.toString()
            val password = passwordEditText.text.toString()

            loginUser(email, password)
        }
    }

    override fun onBackPressed() {
        super.onBackPressed() // Обрабатываем нажатие кнопки "Назад" по умолчанию
    }

    private fun loginUser(email: String, password: String) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    Toast.makeText(this, "Login successful.", Toast.LENGTH_SHORT).show()
                    navigateToHomeScreen() // Перенаправление на главный экран
                } else {
                    Toast.makeText(this, "Login failed: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                }
            }
    }

    private fun navigateToHomeScreen() {
        val intent = Intent(this, MainScreen::class.java)
        startActivity(intent)
        finish() // Закрываем текущую активность
    }
}