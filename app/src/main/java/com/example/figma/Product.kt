package com.example.figma

import java.io.Serializable

data class Product(
    val idproduct: String = "",
    val name: String = "",
    val mark: String = "",
    val description: String = "",
    val imageBase64: String = "",
    val price: Double = 0.0,
    val colorImages: List<String> = listOf() // Список изображений для разных цветов
) : Serializable
