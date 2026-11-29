package com.example.unifit

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.text.method.PasswordTransformationMethod
import android.text.method.HideReturnsTransformationMethod
import android.view.MotionEvent
import android.widget.EditText
import android.content.Intent
import android.widget.TextView
import android.widget.Button
import android.util.Log
import android.util.Patterns
import android.widget.Toast
import com.example.unifit.data.SessaoRepository
import com.example.unifit.util.Constantes
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException

// Tela de Login (RF03): entra com e-mail institucional e senha pelo Firebase Auth.
// Quem tem papel "admin" em users/{uid} vai para o Painel Admin (RNF17)
class LoginActivity : TelaBase() {

    private val sessao = SessaoRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContentView(R.layout.activity_login)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())

            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )

            insets
        }

        val senha = findViewById<EditText>(R.id.senhaSenha)

        var senhaVisivel = false

        senha.setOnTouchListener { _, event ->

            if (event.action == MotionEvent.ACTION_UP &&
                event.x > senha.width - senha.paddingRight - 60
            ) {

                if (senhaVisivel) {
                    senha.transformationMethod =
                        PasswordTransformationMethod.getInstance()

                    senhaVisivel = false

                } else {
                    senha.transformationMethod =
                        HideReturnsTransformationMethod.getInstance()

                    senhaVisivel = true
                }

                senha.setSelection(senha.text.length)

                true

            } else {
                false
            }
        }

        val campoEmail = findViewById<EditText>(R.id.emailSenha)

        // Esqueci minha senha -> Recuperar Senha (RF03.2), já com o e-mail digitado
        findViewById<TextView>(R.id.esqueciSenha).setOnClickListener {
            val intent = Intent(this, RecuperarSenhaActivity::class.java)
            intent.putExtra(RecuperarSenhaActivity.EXTRA_EMAIL, campoEmail.text.toString().trim())
            startActivity(intent)
        }

        // Criar conta -> Criar Conta (RF03.3)
        findViewById<TextView>(R.id.criarConta).setOnClickListener {
            abrirTela(this, SignUpActivity::class.java)
        }

        // Entrar -> Início (aluno) ou Painel Admin (papel "admin")
        val btnEntrar = findViewById<Button>(R.id.entrar)
        btnEntrar.setOnClickListener {
            val email = campoEmail.text.toString().trim()
            val senhaDigitada = senha.text.toString()

            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                campoEmail.error = "Digite seu e-mail institucional"
                return@setOnClickListener
            }
            // Erro no próprio campo, como na versão da Celina
            if (senhaDigitada.isEmpty()) {
                senha.error = "Informe sua senha"
                return@setOnClickListener
            }

            btnEntrar.isEnabled = false // evita dois logins com toque duplo
            sessao.entrar(
                email,
                senhaDigitada,
                onSuccess = { perfil ->
                    if (isFinishing || isDestroyed) return@entrar
                    abrirTelaInicial(this, perfil)
                },
                onError = { erro ->
                    Log.w(Constantes.TAG_FIREBASE, "Falha no login", erro)
                    if (isFinishing || isDestroyed) return@entrar
                    btnEntrar.isEnabled = true
                    Toast.makeText(this, mensagemDeErro(erro), Toast.LENGTH_LONG).show()
                }
            )
        }
    }

    // Mensagem genérica para conta/senha errada: não revela se o e-mail tem conta
    private fun mensagemDeErro(erro: Exception): String = when (erro) {
        is FirebaseAuthInvalidCredentialsException,
        is FirebaseAuthInvalidUserException -> "E-mail ou senha incorretos"
        is FirebaseNetworkException -> "Sem conexão com a internet. Tente de novo."
        is FirebaseTooManyRequestsException -> "Muitas tentativas. Aguarde um pouco e tente de novo."
        else -> "Não foi possível entrar. Tente de novo."
    }
}