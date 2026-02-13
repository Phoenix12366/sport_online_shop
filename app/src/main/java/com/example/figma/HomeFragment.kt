package com.example.figma

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageButton

class HomeFragment : Fragment() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_home, container, false)
        /*
        // Обработка нажатия на кнопку каталога
        view.findViewById<ImageButton>(R.id.CatalogButtonId).setOnClickListener {
            // Переход на экран каталога
            val intent = Intent(requireContext(), left_menu::class.java)
            startActivity(intent)
        }

        // Обработка нажатия на кнопку корзины
        view.findViewById<ImageButton>(R.id.TrashButtonId).setOnClickListener {
            // Переход на экран корзины
            val intent = Intent(requireContext(), TrashFragment::class.java)
            startActivity(intent)
        }

        // Обработка нажатия на кнопку "Все"
        view.findViewById<Button>(R.id.btn_all).setOnClickListener {
            // Переход на экран со всеми товарами
            val intent = Intent(requireContext(), All::class.java)
            startActivity(intent)
        }

        // Обработка нажатия на кнопку "Outdoors"
        view.findViewById<Button>(R.id.btn_outdoor).setOnClickListener {
            // Переход на экран с товарами категории "Outdoors"
            val intent = Intent(requireContext(), Outdoor::class.java)
            startActivity(intent)
        }

        // Обработка нажатия на кнопку "Tennis"
        view.findViewById<Button>(R.id.btn_tennis).setOnClickListener {
            // Переход на экран с товарами категории "Tennis"
            val intent = Intent(requireContext(), Tennis::class.java)
            startActivity(intent)
        }

        // Обработка нажатия на кнопку "Running"
        view.findViewById<Button>(R.id.btn_running).setOnClickListener {
            // Переход на экран с товарами категории "Running"
            val intent = Intent(requireContext(), Running::class.java)
            startActivity(intent)
        }

        // Обработка нажатия на кнопку поиска
        view.findViewById<ImageButton>(R.id.PoiskButtonId).setOnClickListener {
            // Переход на экран поиска
            val intent = Intent(requireContext(), Poisk::class.java)
            startActivity(intent)
        }*/

        return view
    }
}
