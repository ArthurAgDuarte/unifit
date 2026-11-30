package com.example.unifit

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.unifit.data.SessaoRepository
import com.example.unifit.util.Constantes
import com.example.unifit.util.Validacoes
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.FirebaseAuthUserCollisionException

// Tela "Editar dados" (RF19.1): nome, e-mail, telefone e foto; matrícula bloqueada.
// Nome e telefone ficam em users/{uid}; o e-mail é o da conta (Firebase Auth)
class EditarDadosActivity : TelaBase() {
    lateinit var btnVoltar: ImageView
    lateinit var txtIniciais: TextView
    lateinit var btnCamera: ImageView
    lateinit var btnAlterarFoto: TextView
    lateinit var tilNome: TextInputLayout
    lateinit var tilEmail: TextInputLayout
    lateinit var etNome: TextInputEditText
    lateinit var etEmail: TextInputEditText
    lateinit var etTelefone: TextInputEditText
    lateinit var etMatricula: TextInputEditText
    lateinit var btnSalvar: MaterialButton

    private val sessao = SessaoRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_editar_dados)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        btnVoltar = findViewById(R.id.btnVoltar)
        txtIniciais = findViewById(R.id.txtIniciais)
        btnCamera = findViewById(R.id.btnCamera)
        btnAlterarFoto = findViewById(R.id.btnAlterarFoto)
        tilNome = findViewById(R.id.tilNome)
        tilEmail = findViewById(R.id.tilEmail)
        etNome = findViewById(R.id.etNome)
        etEmail = findViewById(R.id.etEmail)
        etTelefone = findViewById(R.id.etTelefone)
        etMatricula = findViewById(R.id.etMatricula)
        btnSalvar = findViewById(R.id.btnSalvar)

        // Preenche com os dados atuais
        etNome.setText(nomeUsuario)
        etEmail.setText(emailUsuario)
        etTelefone.setText(telefoneUsuario)
        etMatricula.setText(matriculaUsuario)
        // Conta sem matrícula (ex.: aluno de fora da Unifor): o campo bloqueado e vazio não aparece
        if (matriculaUsuario.isBlank()) {
            findViewById<View>(R.id.txtLabelMatricula).visibility = View.GONE
            findViewById<View>(R.id.tilMatricula).visibility = View.GONE
        }
        txtIniciais.text = iniciaisDe(nomeUsuario)

        btnVoltar.setOnClickListener { finish() }
        btnCamera.setOnClickListener { alterarFoto() }
        btnAlterarFoto.setOnClickListener { alterarFoto() }
        btnSalvar.setOnClickListener { salvar() }
    }

    fun alterarFoto() {
        // TODO: abrir a galeria/câmera
        Toast.makeText(this, "Alterar foto: em breve", Toast.LENGTH_SHORT).show()
    }

    // RF19.1: nome e telefone vão para users/{uid}; o e-mail é trocado no Firebase Auth
    fun salvar() {
        val nome = etNome.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val telefone = etTelefone.text.toString().trim()
        val trocouEmail = !email.equals(emailUsuario, ignoreCase = true)

        tilNome.error = if (nome.isEmpty()) "Digite seu nome" else null
        // RNF08: qualquer e-mail válido; conta com papel de administrador só com e-mail da Unifor
        tilEmail.error = when {
            !Validacoes.emailValido(email) -> "E-mail inválido"
            trocouEmail && papelAdminUsuario && !Validacoes.emailUnifor(email) ->
                "Contas de administrador precisam de e-mail da Unifor (unifor.br)"
            else -> null
        }
        if (tilNome.error != null || tilEmail.error != null) return

        // Sem internet o Firestore guarda a gravação e envia quando a conexão voltar
        sessao.salvarDadosPessoais(
            nome,
            telefone,
            onSuccess = { },
            onError = { erro ->
                Log.e(Constantes.TAG_FIREBASE, "Erro ao salvar os dados pessoais", erro)
                Toast.makeText(applicationContext, "Não foi possível salvar seus dados. Tente de novo.", Toast.LENGTH_LONG).show()
            }
        )
        nomeUsuario = nome
        telefoneUsuario = telefone

        if (!trocouEmail) {
            Toast.makeText(this, "Dados salvos", Toast.LENGTH_SHORT).show()
            finish() // volta para o Perfil, que se atualiza no onResume
            return
        }
        trocarEmail(email)
    }

    // O e-mail só muda depois que o usuário toca no link enviado para o endereço novo
    private fun trocarEmail(email: String) {
        btnSalvar.isEnabled = false
        sessao.trocarEmail(
            email,
            onSuccess = {
                if (isFinishing || isDestroyed) return@trocarEmail
                Toast.makeText(
                    this,
                    "Dados salvos. Enviamos um link de confirmação para $email: o e-mail muda quando você tocar nele.",
                    Toast.LENGTH_LONG
                ).show()
                finish()
            },
            onError = { erro ->
                Log.w(Constantes.TAG_FIREBASE, "E-mail não alterado", erro)
                if (isFinishing || isDestroyed) return@trocarEmail
                btnSalvar.isEnabled = true
                when (erro) {
                    // O Firebase pede um login recente para mudar o e-mail
                    is FirebaseAuthRecentLoginRequiredException -> MaterialAlertDialogBuilder(this)
                        .setTitle("Entre de novo para trocar o e-mail")
                        .setMessage("Por segurança, saia da conta e entre de novo antes de trocar o e-mail. Nome e telefone já foram salvos.")
                        .setPositiveButton("Entendi", null)
                        .show()
                    is FirebaseAuthUserCollisionException -> tilEmail.error = "Este e-mail já está em uso"
                    is FirebaseAuthInvalidCredentialsException -> tilEmail.error = "E-mail inválido"
                    is FirebaseNetworkException ->
                        Toast.makeText(this, "Sem conexão com a internet. Tente de novo.", Toast.LENGTH_LONG).show()
                    else ->
                        Toast.makeText(this, "Não foi possível trocar o e-mail. Tente de novo.", Toast.LENGTH_LONG).show()
                }
            }
        )
    }
}
