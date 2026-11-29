package com.example.unifit

import android.os.Bundle
import android.os.CountDownTimer
import android.view.KeyEvent
import android.view.View
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import com.google.android.material.button.MaterialButton

// Tela "Verificar código" (RF05.2, RF05.3 do PDF)
class VerificarCodigoActivity : TelaBase() {

    lateinit var btnVoltar: View
    lateinit var txtDescricaoEmail: TextView
    lateinit var etCode1: EditText
    lateinit var etCode2: EditText
    lateinit var etCode3: EditText
    lateinit var etCode4: EditText
    lateinit var etCode5: EditText
    lateinit var etCode6: EditText
    lateinit var txtTimerReenviar: TextView
    lateinit var btnVerificar: MaterialButton

    private var timerReenviar: CountDownTimer? = null
    private var emailEnviado = "ana.souza@universidade.edu.br"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_verificar_codigo)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        btnVoltar = findViewById(R.id.btnVoltar)
        txtDescricaoEmail = findViewById(R.id.txtDescricaoEmail)
        etCode1 = findViewById(R.id.etCode1)
        etCode2 = findViewById(R.id.etCode2)
        etCode3 = findViewById(R.id.etCode3)
        etCode4 = findViewById(R.id.etCode4)
        etCode5 = findViewById(R.id.etCode5)
        etCode6 = findViewById(R.id.etCode6)
        txtTimerReenviar = findViewById(R.id.txtTimerReenviar)
        btnVerificar = findViewById(R.id.btnVerificar)

        intent.getStringExtra("extra_email")?.let { email ->
            if (email.isNotBlank()) emailEnviado = email
        }

        txtDescricaoEmail.text = "Enviamos um código de 6 dígitos para\n$emailEnviado"

        btnVoltar.setOnClickListener { finish() }
        btnVerificar.setOnClickListener { verificarCodigo() }

        configurarCaixasCodigo()
        iniciarTimerDescanso()
    }

    private fun configurarCaixasCodigo() {
        val boxes = listOf(etCode1, etCode2, etCode3, etCode4, etCode5, etCode6)

        // Mock pré-preenchido como no protótipo (4, 8, 2...) para agilidade visual
        etCode1.setText("4")
        etCode2.setText("8")
        etCode3.setText("2")
        etCode4.requestFocus()

        for (i in boxes.indices) {
            val atual = boxes[i]
            val proximo = if (i < boxes.size - 1) boxes[i + 1] else null
            val anterior = if (i > 0) boxes[i - 1] else null

            atual.setOnFocusChangeListener { _, temFoco ->
                atual.setBackgroundResource(
                    if (temFoco) R.drawable.bg_box_codigo_focado else R.drawable.bg_box_codigo_normal
                )
            }

            atual.doAfterTextChanged { s ->
                if (!s.isNullOrEmpty() && proximo != null) {
                    proximo.requestFocus()
                }
            }

            atual.setOnKeyListener { _, keyCode, event ->
                if (keyCode == KeyEvent.KEYCODE_DEL && event.action == KeyEvent.ACTION_DOWN) {
                    if (atual.text.isNullOrEmpty() && anterior != null) {
                        anterior.requestFocus()
                        anterior.setText("")
                        return@setOnKeyListener true
                    }
                }
                false
            }
        }
    }

    private fun iniciarTimerDescanso() {
        timerReenviar?.cancel()
        txtTimerReenviar.isEnabled = false

        timerReenviar = object : CountDownTimer(45000, 1000) {
            override fun onTick(millisLeft: Long) {
                val segundos = (millisLeft / 1000).toInt()
                txtTimerReenviar.text = "Reenviar código em 0:%02d".format(segundos)
            }

            override fun onFinish() {
                txtTimerReenviar.text = "Reenviar código"
                txtTimerReenviar.isEnabled = true
                txtTimerReenviar.setOnClickListener {
                    Toast.makeText(
                        this@VerificarCodigoActivity,
                        "Novo código de 6 dígitos enviado para $emailEnviado!",
                        Toast.LENGTH_SHORT
                    ).show()
                    iniciarTimerDescanso()
                }
            }
        }.start()
    }

    private fun verificarCodigo() {
        val codigo = "${etCode1.text}${etCode2.text}${etCode3.text}${etCode4.text}${etCode5.text}${etCode6.text}".trim()

        if (codigo.length < 6) {
            Toast.makeText(this, "Informe o código de 6 dígitos enviado por e-mail", Toast.LENGTH_SHORT).show()
            return
        }

        Toast.makeText(this, "Código verificado com sucesso!", Toast.LENGTH_SHORT).show()

        // RF05.3: Ao verificar o código, abre a tela de definir Nova Senha
        val intent = android.content.Intent(this, NovaSenhaActivity::class.java)
        startActivity(intent)
        finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        timerReenviar?.cancel()
    }
}