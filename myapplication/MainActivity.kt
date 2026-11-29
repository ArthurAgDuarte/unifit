package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.view.MotionEvent
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        val email = findViewById<EditText>(R.id.emailSenha)
        val password = findViewById<EditText>(R.id.senhaSenha)
        var passwordVisible = false

        password.setOnTouchListener { _, event ->
            if (event.action == MotionEvent.ACTION_UP &&
                event.x >= password.width - password.paddingRight - 72
            ) {
                passwordVisible = !passwordVisible
                password.transformationMethod =
                    if (passwordVisible) HideReturnsTransformationMethod.getInstance()
                    else PasswordTransformationMethod.getInstance()
                password.setSelection(password.text.length)
                true
            } else {
                false
            }
        }

        findViewById<Button>(R.id.entrar).setOnClickListener {
            val mail = email.text.toString().trim()
            val pass = password.text.toString()

            email.error = null
            password.error = null

            if (mail.isBlank()) {
                email.error = "Informe seu e-mail ou matrícula"
                return@setOnClickListener
            }
            if (pass.isBlank()) {
                password.error = "Informe sua senha"
                return@setOnClickListener
            }
            if (mail.contains("@") && !android.util.Patterns.EMAIL_ADDRESS.matcher(mail).matches()) {
                email.error = "E-mail inválido"
                return@setOnClickListener
            }

            openHome()
        }

    }

    private fun openHome() {
        startActivity(Intent(this, HomeActivity::class.java))
        finish()
    }
}
