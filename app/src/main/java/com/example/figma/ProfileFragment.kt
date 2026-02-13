package com.example.figma

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import com.example.figma.R

class ProfileFragment : Fragment() {

    private lateinit var profileAvatarImageView: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            val backButton: ImageView = requireView().findViewById(R.id.back_button)
            backButton.setOnClickListener {
                // Переключение на главный экран
                val intent = Intent(requireContext(), MainScreen::class.java)
                startActivity(intent)
            }
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_profile, container, false)

        profileAvatarImageView = view.findViewById(R.id.profile_avatar)

        /*
        view.findViewById<EditText>(R.id.edit_first_name).setOnClickListener {
            // Переход на экран редактирования профиля
            val intent = Intent(requireContext(), ProfileEdit::class.java)
            startActivity(intent)
        }

        view.findViewById<EditText>(R.id.edit_last_name).setOnClickListener {
            // Переход на экран редактирования профиля
            val intent = Intent(requireContext(), ProfileEdit::class.java)
            startActivity(intent)
        }

        view.findViewById<EditText>(R.id.edit_address).setOnClickListener {
            // Переход на экран редактирования профиля
            val intent = Intent(requireContext(), ProfileEdit::class.java)
            startActivity(intent)
        }

        view.findViewById<EditText>(R.id.edit_phone).setOnClickListener {
            // Переход на экран редактирования профиля
            val intent = Intent(requireContext(), ProfileEdit::class.java)
            startActivity(intent)
        }*/

        view.findViewById<View>(R.id.change_avatar_link).setOnClickListener {
            openAvatarPicker(it)
        }

        return view
    }

    private fun openAvatarPicker(view: View) {
        // Открытие диалога выбора фотографии
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        startActivityForResult(intent, REQUEST_CODE_AVATAR_PICKER)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_CODE_AVATAR_PICKER && resultCode == Activity.RESULT_OK) {
            // Обработка выбранной фотографии
            val selectedImageUri = data?.data
            // Обновление фотографии профиля
            profileAvatarImageView.setImageURI(selectedImageUri)
        }
    }

    companion object {
        private const val REQUEST_CODE_AVATAR_PICKER = 123
    }
}
