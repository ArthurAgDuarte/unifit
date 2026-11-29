package com.example.unifit

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

// Tela "Recuperar Senha" (RF05 do PDF)
class RecuperarSenhaActivity : TelaBase() {

    companion object {
        const val EXTRA_EMAIL = "extra_email"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_recuperar_senha)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val etEmail = findViewById<TextInputEditText>(R.id.etEmail)
        val tilEmail = findViewById<TextInputLayout>(R.id.tilEmail)
        val btnSendCode = findViewById<MaterialButton>(R.id.btnSendCode)

        intent.getStringExtra(EXTRA_EMAIL)?.let { receivedEmail ->
            etEmail.setText(receivedEmail)
        }

        btnSendCode.setOnClickListener {
            val email = etEmail.text.toString().trim()
            if (email.isEmpty()) {
                tilEmail.error = "Por favor, digite seu e-mail"
            } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                tilEmail.error = "E-mail inválido"
            } else {
                tilEmail.error = null
                Toast.makeText(this, "Código enviado para $email!", Toast.LENGTH_SHORT).show()
                val intent = Intent(this, VerificarCodigoActivity::class.java).apply {
                    putExtra(EXTRA_EMAIL, email)
                }
                startActivity(intent)
            }
        }
    }
}