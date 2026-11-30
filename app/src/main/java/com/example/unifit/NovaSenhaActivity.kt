package com.example.unifit

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import com.example.unifit.data.SessaoRepository
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthActionCodeException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException

// Tela "Nova Senha" (RF05.3). Abre pelo link dos e-mails do Firebase
// (https://unifit-a6be7.web.app/redefinir?mode=...&oobCode=...):
// - mode=resetPassword: confere o código, mostra o e-mail da conta e grava a nova senha
// - mode=verifyEmail, verifyAndChangeEmail ou recoverEmail: aplica o código e vai para o Login
class NovaSenhaActivity : TelaBase() {

    lateinit var btnVoltar: View
    lateinit var txtSubtitulo: TextView
    lateinit var tilNovaSenha: TextInputLayout
    lateinit var etNovaSenha: TextInputEditText
    lateinit var tilConfirmarSenha: TextInputLayout
    lateinit var etConfirmarSenha: TextInputEditText
    lateinit var imgCheckMinLength: ImageView
    lateinit var txtCheckMinLength: TextView
    lateinit var imgCheckMatch: ImageView
    lateinit var txtCheckMatch: TextView
    lateinit var btnSalvarNovaSenha: MaterialButton

    private val sessao = SessaoRepository()
    private var codigo = "" // oobCode do link

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_nova_senha)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        btnVoltar = findViewById(R.id.btnVoltar)
        txtSubtitulo = findViewById(R.id.txtSubtituloNovaSenha)
        tilNovaSenha = findViewById(R.id.tilNovaSenha)
        etNovaSenha = findViewById(R.id.etNovaSenha)
        tilConfirmarSenha = findViewById(R.id.tilConfirmarSenha)
        etConfirmarSenha = findViewById(R.id.etConfirmarSenha)
        imgCheckMinLength = findViewById(R.id.imgCheckMinLength)
        txtCheckMinLength = findViewById(R.id.txtCheckMinLength)
        imgCheckMatch = findViewById(R.id.imgCheckMatch)
        txtCheckMatch = findViewById(R.id.txtCheckMatch)
        btnSalvarNovaSenha = findViewById(R.id.btnSalvarNovaSenha)

        btnVoltar.setOnClickListener { finish() }

        // Atualização em tempo real dos critérios de senha (RF05.3)
        etNovaSenha.doAfterTextChanged {
            tilNovaSenha.error = null
            validarCriteriosEmTempoReal()
        }

        etConfirmarSenha.doAfterTextChanged {
            tilConfirmarSenha.error = null
            validarCriteriosEmTempoReal()
        }

        btnSalvarNovaSenha.setOnClickListener { salvarNovaSenha() }

        validarCriteriosEmTempoReal()

        // Dados do link: o Firebase acrescenta mode e oobCode à URL de ação
        val link = intent.data
        val modo = link?.getQueryParameter("mode").orEmpty()
        codigo = link?.getQueryParameter("oobCode").orEmpty()

        btnSalvarNovaSenha.isEnabled = false // libera depois de conferir o código
        when {
            codigo.isEmpty() -> mostrarLinkInvalido()
            modo == MODO_REDEFINIR_SENHA -> verificarCodigo()
            modo in MODOS_EMAIL -> {
                findViewById<View>(R.id.scrollConteudo).visibility = View.INVISIBLE // não é troca de senha
                aplicarCodigoDeEmail(modo)
            }
            else -> mostrarLinkInvalido()
        }
    }

    // Link de redefinição: mostra de qual conta é a senha
    private fun verificarCodigo() {
        sessao.verificarCodigoRedefinicao(
            codigo,
            onSuccess = { email ->
                if (isFinishing || isDestroyed) return@verificarCodigoRedefinicao
                txtSubtitulo.text = "Conta: $email\nEla precisa ser diferente da senha anterior."
                btnSalvarNovaSenha.isEnabled = true
            },
            onError = { erro ->
                if (isFinishing || isDestroyed) return@verificarCodigoRedefinicao
                if (erro is FirebaseNetworkException) {
                    mostrarSemConexao { verificarCodigo() }
                } else {
                    mostrarLinkInvalido()
                }
            }
        )
    }

    private fun validarCriteriosEmTempoReal() {
        val pass = etNovaSenha.text.toString()
        val confirm = etConfirmarSenha.text.toString()

        val atendeMinimo = pass.length >= 8
        val senhasCoincidem = pass.isNotEmpty() && pass == confirm

        imgCheckMinLength.setColorFilter(
            getColor(if (atendeMinimo) R.color.verde_status else R.color.texto_secundario)
        )
        txtCheckMinLength.setTextColor(
            getColor(if (atendeMinimo) R.color.texto_principal else R.color.texto_secundario)
        )

        imgCheckMatch.setColorFilter(
            getColor(if (senhasCoincidem) R.color.verde_status else R.color.texto_secundario)
        )
        txtCheckMatch.setTextColor(
            getColor(if (senhasCoincidem) R.color.texto_principal else R.color.texto_secundario)
        )
    }

    private fun salvarNovaSenha() {
        val pass = etNovaSenha.text.toString()
        val confirm = etConfirmarSenha.text.toString()

        if (pass.length < 8) {
            tilNovaSenha.error = "A senha deve ter no mínimo 8 caracteres"
            return
        }

        if (pass != confirm) {
            tilConfirmarSenha.error = "As senhas não coincidem"
            return
        }

        btnSalvarNovaSenha.isEnabled = false // evita gravar duas vezes com toque duplo
        sessao.redefinirSenha(
            codigo,
            pass,
            onSuccess = {
                if (isFinishing || isDestroyed) return@redefinirSenha
                // Uma sessão antiga neste aparelho deixa de valer com a senha nova: entra de novo pelo Login
                sessao.sair()
                // RF05.3: confirmação "Senha alterada!", que leva ao Login
                abrirTelaLimpandoHistorico(this, SenhaAlteradaActivity::class.java)
            },
            onError = { erro ->
                if (isFinishing || isDestroyed) return@redefinirSenha
                btnSalvarNovaSenha.isEnabled = true
                when (erro) {
                    is FirebaseAuthWeakPasswordException -> tilNovaSenha.error = "Senha muito fraca. Escolha outra."
                    is FirebaseAuthActionCodeException -> mostrarLinkInvalido()
                    is FirebaseNetworkException ->
                        Toast.makeText(this, "Sem conexão com a internet. Tente de novo.", Toast.LENGTH_LONG).show()
                    else ->
                        Toast.makeText(this, "Não foi possível salvar a nova senha. Tente de novo.", Toast.LENGTH_LONG).show()
                }
            }
        )
    }

    // Links de e-mail (confirmar e-mail, confirmar ou desfazer a troca de e-mail, RF19.1)
    private fun aplicarCodigoDeEmail(modo: String) {
        sessao.aplicarCodigoDoLink(
            codigo,
            onSuccess = {
                val mensagem = when (modo) {
                    MODO_TROCAR_EMAIL -> "E-mail alterado! Entre com o e-mail novo."
                    MODO_DESFAZER_TROCA -> "A troca de e-mail foi desfeita. Entre com o e-mail anterior."
                    else -> "E-mail confirmado!"
                }
                // Trocar ou desfazer muda o e-mail da conta: a sessão antiga não vale mais
                if (modo != MODO_CONFIRMAR_EMAIL) sessao.sair()
                irParaLogin(mensagem)
            },
            onError = { erro ->
                irParaLogin(
                    if (erro is FirebaseNetworkException) "Sem conexão com a internet. Abra o link de novo."
                    else "Este link é inválido ou já foi usado."
                )
            }
        )
    }

    private fun irParaLogin(mensagem: String) {
        if (isFinishing || isDestroyed) return
        Toast.makeText(applicationContext, mensagem, Toast.LENGTH_LONG).show()
        abrirTelaLimpandoHistorico(this, LoginActivity::class.java)
    }

    // Código inválido, expirado ou já usado: oferece pedir outro link
    private fun mostrarLinkInvalido() {
        if (isFinishing || isDestroyed) return
        btnSalvarNovaSenha.isEnabled = false
        MaterialAlertDialogBuilder(this)
            .setTitle("Link inválido ou expirado")
            .setMessage("Este link já foi usado ou passou do prazo. Peça um novo link para redefinir sua senha.")
            .setCancelable(false)
            .setPositiveButton("Pedir novo link") { _, _ ->
                startActivity(Intent(this, RecuperarSenhaActivity::class.java))
                finish()
            }
            .show()
    }

    private fun mostrarSemConexao(tentarDeNovo: () -> Unit) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Sem conexão")
            .setMessage("Verifique sua internet e tente de novo.")
            .setCancelable(false)
            .setPositiveButton("Tentar de novo") { _, _ -> tentarDeNovo() }
            .setNegativeButton("Fechar") { _, _ -> finish() }
            .show()
    }

    companion object {
        // Valores de "mode" nos links do Firebase Auth
        private const val MODO_REDEFINIR_SENHA = "resetPassword"
        private const val MODO_CONFIRMAR_EMAIL = "verifyEmail"
        private const val MODO_TROCAR_EMAIL = "verifyAndChangeEmail"
        private const val MODO_DESFAZER_TROCA = "recoverEmail"
        private val MODOS_EMAIL = listOf(MODO_CONFIRMAR_EMAIL, MODO_TROCAR_EMAIL, MODO_DESFAZER_TROCA)
    }
}
