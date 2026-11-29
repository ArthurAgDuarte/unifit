package com.example.unifit

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.unifit.data.SessaoRepository
import com.example.unifit.util.Validacoes
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

// Tela "Recuperar Senha" (RF05): envia o link de redefinição do Firebase Auth
class RecuperarSenhaActivity : TelaBase() {

    private val sessao = SessaoRepository()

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

        intent.getStringExtra(EXTRA_EMAIL)?.takeIf { it.isNotBlank() }?.let { receivedEmail ->
            etEmail.setText(receivedEmail)
        }

        btnSendCode.setOnClickListener {
            val email = etEmail.text.toString().trim()
            tilEmail.error = when {
                email.isEmpty() -> "Por favor, digite seu e-mail"
                !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() -> "E-mail inválido"
                !Validacoes.emailInstitucional(email) -> "Use seu e-mail institucional (.edu.br ou unifor.br)"
                else -> null
            }
            if (tilEmail.error == null) enviarLink(email, btnSendCode)
        }
    }

    // RF05.2: o Firebase envia o link; ao abrir, o aluno define a nova senha (RF05.3)
    private fun enviarLink(email: String, botao: MaterialButton) {
        botao.isEnabled = false
        sessao.enviarLinkRedefinicao(
            email,
            onEnviado = {
                if (isFinishing || isDestroyed) return@enviarLinkRedefinicao
                botao.isEnabled = true
                mostrarVerifiqueSeuEmail(email, botao)
            },
            onSemConexao = {
                if (isFinishing || isDestroyed) return@enviarLinkRedefinicao
                botao.isEnabled = true
                Toast.makeText(this, "Sem conexão com a internet. Tente de novo.", Toast.LENGTH_LONG).show()
            }
        )
    }

    // RF05.1/RF05.2: mesma mensagem exista a conta ou não, com "Reenviar e-mail" e o aviso do spam
    private fun mostrarVerifiqueSeuEmail(email: String, botao: MaterialButton) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Verifique seu e-mail")
            .setMessage(
                "Se houver uma conta com $email, enviamos um link para você criar uma nova senha.\n\n" +
                    "Não recebeu? Verifique também a caixa de spam."
            )
            .setCancelable(false)
            .setNeutralButton("Reenviar e-mail") { _, _ -> enviarLink(email, botao) }
            .setPositiveButton("Voltar ao login") { _, _ -> finish() }
            .show()
    }
}
