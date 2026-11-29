package com.example.unifit

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

// Tela "Nova Senha" (RF05.3 do PDF)
class NovaSenhaActivity : TelaBase() {

    lateinit var btnVoltar: View
    lateinit var tilNovaSenha: TextInputLayout
    lateinit var etNovaSenha: TextInputEditText
    lateinit var tilConfirmarSenha: TextInputLayout
    lateinit var etConfirmarSenha: TextInputEditText
    lateinit var imgCheckMinLength: ImageView
    lateinit var txtCheckMinLength: TextView
    lateinit var imgCheckMatch: ImageView
    lateinit var txtCheckMatch: TextView
    lateinit var btnSalvarNovaSenha: MaterialButton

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

        Toast.makeText(this, "Senha redefinida com sucesso!", Toast.LENGTH_SHORT).show()

        // RF05.3: Redireciona para a tela de confirmação "Senha alterada!"
        abrirTelaLimpandoHistorico(this, SenhaAlteradaActivity::class.java)
    }
}