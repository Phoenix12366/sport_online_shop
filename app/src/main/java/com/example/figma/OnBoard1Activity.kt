package com.example.figma

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class OnBoard1Activity : AppCompatActivity() {
    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_on_board1)

        val startButton: Button = findViewById(R.id.ContinueButton2)

        startButton.setOnClickListener() {
            val intent = Intent(this, OnBoard2Activity::class.java)
            startActivity(intent)
        }
    }
}