package com.example.figma

import android.graphics.BitmapFactory
import android.util.Base64
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView

class ColorAdapter(
    private val colorImages: List<String>,
    private val onColorClick: (String) -> Unit // Интерфейс для обработки нажатий
) : RecyclerView.Adapter<ColorAdapter.ColorViewHolder>() {

    class ColorViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imageView: ImageView = itemView.findViewById(R.id.imageColorOption)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ColorViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_color_option, parent, false)
        return ColorViewHolder(view)
    }

    override fun onBindViewHolder(holder: ColorViewHolder, position: Int) {
        val colorImage = colorImages[position]
        if (colorImage.isNotEmpty()) {
            val decodedString = Base64.decode(colorImage, Base64.DEFAULT)
            val decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.size)
            holder.imageView.setImageBitmap(decodedByte)
        } else {
            holder.imageView.setImageResource(R.drawable.aksii) // Укажите изображение-заполнитель
        }

        // Обработка нажатия на изображение
        holder.itemView.setOnClickListener {
            onColorClick(colorImage) // Вызов обработчика нажатия
        }
    }

    override fun getItemCount() = colorImages.size
}
