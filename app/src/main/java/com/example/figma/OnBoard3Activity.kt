package com.example.figma

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class OnBoard3Activity : AppCompatActivity() {
    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_on_board3)

        val startButton: Button = findViewById(R.id.ContinueButton2)

        startButton.setOnClickListener() {
            val intent = Intent(this, AuthActivity::class.java)
            startActivity(intent)
        }
    }
}