package com.laylawinxp.tabs.presentation.fragment

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Bundle
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.laylawinxp.tabs.presentation.vievmodel.CameraViewModel
import com.laylawinxp.tabs.R
import kotlinx.coroutines.launch

class CameraFragment : Fragment() {

    private lateinit var imageView: ImageView
    private val viewModel: CameraViewModel by viewModels()

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            openCamera()
        } else {
            showToast("Нет разрешения для камеры")
        }
    }

    private val takePhotoLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val imageBitmap = result.data?.extras?.get("data") as? Bitmap
            imageBitmap?.let {
                viewModel.setImage(it)
                showToast("Фото сохранено!")
            } ?: run {
                showToast("Не удалось отобразить фото")
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_camera, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        imageView = view.findViewById(R.id.imageView)
        val takePhotoButton = view.findViewById<Button>(R.id.takePhotoButton)
        val clearPhotoButton = view.findViewById<Button>(R.id.clearPhotoButton)

        takePhotoButton.setOnClickListener {
            checkCameraPermission()
        }

        clearPhotoButton.setOnClickListener {
            viewModel.clearImage()
        }

        lifecycleScope.launch {
            viewModel.capturedImage.collect { bitmap ->
                updateUI(bitmap)
            }
        }
    }

    private fun updateUI(bitmap: Bitmap?) {
        if (bitmap != null) {
            imageView.setImageBitmap(bitmap)
            imageView.visibility = View.VISIBLE
            view?.findViewById<Button>(R.id.clearPhotoButton)?.visibility = View.VISIBLE
        } else {
            imageView.setImageBitmap(null)
            imageView.visibility = View.GONE
            view?.findViewById<Button>(R.id.clearPhotoButton)?.visibility = View.GONE
        }
    }

    private fun checkCameraPermission() {
        when {
            ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED -> {
                openCamera()
            }
            shouldShowRequestPermissionRationale(Manifest.permission.CAMERA) -> {
                showToast("Для работы камеры нужно разрешение")
                requestPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
            else -> {
                requestPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }
    }

    private fun openCamera() {
        val takePictureIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        if (takePictureIntent.resolveActivity(requireActivity().packageManager) != null) {
            takePhotoLauncher.launch(takePictureIntent)
        } else {
            showToast("На устройстве нет приложения камеры")
        }
    }

    private fun showToast(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }
}