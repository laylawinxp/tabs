package com.laylawinxp.tabs.presentation.fragment

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.laylawinxp.tabs.R
import com.laylawinxp.tabs.presentation.vievmodel.EmailState
import com.laylawinxp.tabs.presentation.vievmodel.EmailViewModel
import kotlinx.coroutines.launch

class EmailFragment : Fragment() {

    private lateinit var emailEditText: EditText
    private lateinit var subjectEditText: EditText
    private lateinit var messageEditText: EditText
    private val viewModel: EmailViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_email, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        emailEditText = view.findViewById(R.id.emailEditText)
        subjectEditText = view.findViewById(R.id.subjectEditText)
        messageEditText = view.findViewById(R.id.messageEditText)
        val sendEmailButton = view.findViewById<Button>(R.id.sendEmailButton)
        val clearButton = view.findViewById<Button>(R.id.clearButton)
        val testButton = view.findViewById<Button>(R.id.testButton)

        setupTextListeners()

        sendEmailButton.setOnClickListener {
            sendEmail()
        }

        clearButton.setOnClickListener {
            viewModel.clear()
            showToast("Все поля очищены")
        }

        testButton.setOnClickListener {
            viewModel.setDefaultValues()
            showToast("Заполнены тестовые данные")
        }

        lifecycleScope.launch {
            viewModel.state.collect { state ->
                updateUI(state)
            }
        }

        if (savedInstanceState == null) {
            viewModel.setDefaultValues()
        }
    }

    private fun setupTextListeners() {
        emailEditText.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus) {
                viewModel.setEmail(emailEditText.text.toString().trim())
            }
        }

        subjectEditText.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus) {
                viewModel.setSubject(subjectEditText.text.toString().trim())
            }
        }

        messageEditText.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus) {
                viewModel.setMessage(messageEditText.text.toString().trim())
            }
        }
    }

    private fun updateUI(state: EmailState) {
        if (emailEditText.text.toString() != state.email) {
            emailEditText.setText(state.email)
        }
        if (subjectEditText.text.toString() != state.subject) {
            subjectEditText.setText(state.subject)
        }
        if (messageEditText.text.toString() != state.message) {
            messageEditText.setText(state.message)
        }
    }

    private fun sendEmail() {
        val state = viewModel.state.value

        if (!state.isValid) {
            when {
                state.email.isEmpty() -> {
                    showToast("Введите email адрес получателя")
                    emailEditText.requestFocus()
                }

                state.subject.isEmpty() -> {
                    showToast("Введите тему письма")
                    subjectEditText.requestFocus()
                }

                state.message.isEmpty() -> {
                    showToast("Введите текст письма")
                    messageEditText.requestFocus()
                }
            }
            return
        }

        try {
            val emailIntent = Intent(Intent.ACTION_SEND).apply {
                type = "message/rfc822"
                putExtra(Intent.EXTRA_EMAIL, arrayOf(state.email))
                putExtra(Intent.EXTRA_SUBJECT, state.subject)
                putExtra(Intent.EXTRA_TEXT, state.message)
            }

            val chooserIntent = Intent.createChooser(emailIntent, "Выберите почтовое приложение")

            if (emailIntent.resolveActivity(requireActivity().packageManager) != null) {
                startActivity(chooserIntent)
                showToast("Открываю почтовый клиент...")
            } else {
                showToast("На устройстве нет почтового приложения")
                openGmailInBrowser(state.email, state.subject, state.message)
            }

        } catch (e: Exception) {
            showToast("Ошибка: ${e.message ?: "Неизвестная ошибка"}")
        }
    }

    private fun openGmailInBrowser(email: String, subject: String, message: String) {
        try {
            val encodedSubject = Uri.encode(subject)
            val encodedMessage = Uri.encode(message)
            val gmailUrl =
                "https://mail.google.com/mail/?view=cm&fs=1&to=$email&su=$encodedSubject&body=$encodedMessage"

            val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(gmailUrl))

            if (browserIntent.resolveActivity(requireActivity().packageManager) != null) {
                startActivity(browserIntent)
                showToast("Открываю Gmail в браузере...")
            } else {
                showToast("Не удалось открыть браузер")
            }
        } catch (e: Exception) {
            showToast("Не удалось открыть Gmail: ${e.message}")
        }
    }

    private fun showToast(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        val state = viewModel.state.value
        outState.putString("email", state.email)
        outState.putString("subject", state.subject)
        outState.putString("message", state.message)
    }

    override fun onViewStateRestored(savedInstanceState: Bundle?) {
        super.onViewStateRestored(savedInstanceState)
        savedInstanceState?.let {
            viewModel.setData(
                it.getString("email", ""),
                it.getString("subject", ""),
                it.getString("message", "")
            )
        }
    }
}