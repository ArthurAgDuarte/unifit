package com.example.unifit

import android.os.Bundle
import android.os.CountDownTimer
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.unifit.data.SessaoRepository
import com.example.unifit.util.Tema
import com.google.android.material.button.MaterialButton

// Tela "Link enviado" (RF05.2): aberta pelo Recuperar Senha depois que o Firebase envia o
// link de redefinição. O link abre o próprio app na Nova Senha (RF05.3).
// Recebe o e-mail em RecuperarSenhaActivity.EXTRA_EMAIL.
class LinkEnviadoActivity : TelaBase() {

    lateinit var btnVoltar: View
    lateinit var txtDescricaoEmail: TextView
    lateinit var txtTimerReenviar: TextView
    lateinit var btnVoltarLogin: MaterialButton

    private val sessao = SessaoRepository()
    private var timerReenviar: CountDownTimer? = null
    private var email = ""

    // O XML só usa cores do tema (?attr/...): com alto contraste ligado, a tela usa o tema
    // escuro completo, e a BaseActivity acerta os ícones da barra de status para o fundo preto
    override val usaTemaDeAltoContraste: Boolean
        get() = true

    override val configuraBarrasDoSistema: Boolean
        get() = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_link_enviado)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        btnVoltar = findViewById(R.id.btnVoltar)
        txtDescricaoEmail = findViewById(R.id.txtDescricaoEmail)
        // Leitor de tela anuncia como título (o atributo do XML só vale a partir da API 28)
        ViewCompat.setAccessibilityHeading(findViewById(R.id.txtTituloVerifique), true)
        txtTimerReenviar = findViewById(R.id.txtTimerReenviar)
        btnVoltarLogin = findViewById(R.id.btnVoltarLogin)

        email = intent.getStringExtra(RecuperarSenhaActivity.EXTRA_EMAIL).orEmpty()

        // RF05.1: mesma mensagem exista a conta ou não
        txtDescricaoEmail.text =
            "Se houver uma conta com $email, enviamos um link para você criar uma nova senha."

        // Seta: volta ao Recuperar Senha (para corrigir o e-mail, por exemplo)
        btnVoltar.setOnClickListener { finish() }
        btnVoltarLogin.setOnClickListener {
            abrirTelaLimpandoHistorico(this, LoginActivity::class.java)
        }
        txtTimerReenviar.setOnClickListener { reenviarLink() }

        // O e-mail acabou de ser enviado: espera antes de liberar o reenvio
        iniciarTimerReenvio()
    }

    private fun iniciarTimerReenvio() {
        timerReenviar?.cancel()
        txtTimerReenviar.isEnabled = false
        txtTimerReenviar.setTextColor(Tema.cor(this, R.attr.corTextoSecundario))

        timerReenviar = object : CountDownTimer(45000, 1000) {
            override fun onTick(millisLeft: Long) {
                val segundos = (millisLeft / 1000).toInt()
                txtTimerReenviar.text = "Reenviar e-mail em 0:%02d".format(segundos)
            }

            override fun onFinish() {
                txtTimerReenviar.text = "Reenviar e-mail"
                txtTimerReenviar.isEnabled = true
                txtTimerReenviar.setTextColor(Tema.cor(this@LinkEnviadoActivity, R.attr.corDestaque))
            }
        }.start()
    }

    // RF05.2: "Reenviar e-mail" pede um novo link ao Firebase
    private fun reenviarLink() {
        txtTimerReenviar.isEnabled = false
        sessao.enviarLinkRedefinicao(
            email,
            onEnviado = {
                if (isFinishing || isDestroyed) return@enviarLinkRedefinicao
                Toast.makeText(this, "Enviamos um novo link para $email", Toast.LENGTH_SHORT).show()
                iniciarTimerReenvio()
            },
            onSemConexao = {
                if (isFinishing || isDestroyed) return@enviarLinkRedefinicao
                txtTimerReenviar.isEnabled = true
                Toast.makeText(this, "Sem conexão com a internet. Tente de novo.", Toast.LENGTH_LONG).show()
            }
        )
    }

    override fun onDestroy() {
        super.onDestroy()
        timerReenviar?.cancel()
    }
}
