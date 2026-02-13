package com.example.figma

import android.content.Intent
import android.graphics.BitmapFactory
import android.util.Base64
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ProductDetailAdapter(private val productList: List<Product>) : RecyclerView.Adapter<ProductDetailAdapter.ProductViewHolder>() {

    class ProductViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imageView: ImageView = itemView.findViewById(R.id.imageProductDetail)
        val textViewName: TextView = itemView.findViewById(R.id.tvProductNameDetail)
        val textViewPrice: TextView = itemView.findViewById(R.id.tvProductPriceDetail)
        val textViewDescription: TextView = itemView.findViewById(R.id.tvProductDescriptionDetail)
        val textViewMark: TextView = itemView.findViewById(R.id.tvProductMarkDetail)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_product, parent, false)
        return ProductViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        val product = productList[position]
        holder.textViewName.text = product.name
        holder.textViewPrice.text = "$${product.price}"
        holder.textViewDescription.text = product.description
        holder.textViewMark.text = product.mark

        // Декодирование изображения из Base64
        if (product.imageBase64.isNotEmpty()) {
            val decodedString = Base64.decode(product.imageBase64, Base64.DEFAULT)
            val decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.size)
            holder.imageView.setImageBitmap(decodedByte)
        } else {
            holder.imageView.setImageResource(R.drawable.aksii)
        }

        // Обработка нажатия на элемент
        holder.itemView.setOnClickListener {
            val context = holder.itemView.context
            val intent = Intent(context, ProductDetailActivity::class.java)
            intent.putExtra("PRODUCT", product) // Передача объекта Product
            context.startActivity(intent)
        }
    }

    override fun getItemCount() = productList.size
}
