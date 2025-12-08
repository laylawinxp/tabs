package com.laylawinxp.tabs.presentation.fragment

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import coil.load
import com.laylawinxp.tabs.R
import com.laylawinxp.tabs.presentation.vievmodel.CameraViewModel
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CameraFragment : Fragment() {

    private lateinit var imageView: ImageView
    private val viewModel: CameraViewModel by viewModels(
        ownerProducer = { requireActivity() }
    )
    private var currentPhotoPath: String? = null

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
            currentPhotoPath?.let { path ->
                val photoFile = File(path)
                if (photoFile.exists()) {
                    val uri = Uri.fromFile(photoFile)
                    viewModel.setImageUri(uri)
                    showToast("Фото сохранено!")
                } else {
                    showToast("Фото не найдено")
                }
            }
        } else {
            currentPhotoPath = null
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
            currentPhotoPath = null
        }

        lifecycleScope.launch {
            viewModel.capturedImageUri.collect { uri ->
                updateUI(uri)
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (viewModel.capturedImageUri.value == null) {
            currentPhotoPath?.let { path ->
                File(path).delete()
            }
        }
    }

    private fun updateUI(uri: Uri?) {
        if (uri != null) {
            imageView.load(uri) {
                crossfade(true)
                placeholder(R.drawable.rounded_corner)
                error(R.drawable.rounded_corner)
            }
            imageView.visibility = View.VISIBLE
            view?.findViewById<Button>(R.id.clearPhotoButton)?.visibility = View.VISIBLE
        } else {
            imageView.setImageDrawable(null)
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
        try {
            val photoFile = createImageFile()
            currentPhotoPath = photoFile.absolutePath

            val photoUri: Uri = FileProvider.getUriForFile(
                requireContext(),
                "${requireContext().packageName}.fileprovider",
                photoFile
            )

            val takePictureIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE).apply {
                putExtra(MediaStore.EXTRA_OUTPUT, photoUri)
                addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            if (takePictureIntent.resolveActivity(requireActivity().packageManager) != null) {
                takePhotoLauncher.launch(takePictureIntent)
            } else {
                showToast("На устройстве нет приложения камеры")
                currentPhotoPath = null
            }
        } catch (e: Exception) {
            showToast("Ошибка: ${e.message}")
            e.printStackTrace()
            currentPhotoPath = null
        }
    }

    @Throws(Exception::class)
    private fun createImageFile(): File {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val imageFileName = "JPEG_${timeStamp}_"

        val storageDir = if (Environment.getExternalStorageState() == Environment.MEDIA_MOUNTED) {
            requireContext().externalCacheDir
        } else {
            requireContext().cacheDir
        }

        val cameraDir = File(storageDir, "camera")
        if (!cameraDir.exists()) {
            cameraDir.mkdirs()
        }

        return File.createTempFile(
            imageFileName,
            ".jpg",
            cameraDir
        )
    }

    private fun showToast(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }
}