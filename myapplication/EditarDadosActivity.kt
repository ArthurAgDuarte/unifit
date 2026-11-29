package com.example.myapplication

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class EditarDadosActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_editar_dados)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        val name = findViewById<EditText>(R.id.editNome)
        val email = findViewById<EditText>(R.id.editEmail)
        val phone = findViewById<EditText>(R.id.editTelefone)
        val registrationId = findViewById<EditText>(R.id.editMatricula)

        findViewById<View>(R.id.btnVoltar).setOnClickListener { finish() }

        findViewById<View>(R.id.btnAlterarFoto).setOnClickListener {
            Toast.makeText(this, "A seleção de foto será integrada em outra etapa.", Toast.LENGTH_SHORT).show()
        }

        findViewById<View>(R.id.btnSalvar).setOnClickListener {
            val nameValue = name.text.toString().trim()
            val emailValue = email.text.toString().trim()

            name.error = null
            email.error = null

            if (nameValue.isBlank()) {
                name.error = "Informe seu nome"
                return@setOnClickListener
            }
            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(emailValue).matches()) {
                email.error = "Informe um e-mail válido"
                return@setOnClickListener
            }

            Toast.makeText(this, "Dados não serão armazenados nesta versão.", Toast.LENGTH_SHORT).show()
            setResult(RESULT_OK)
            finish()
        }
    }
}
