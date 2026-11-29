package com.example.unifit

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton

// Tela "Senha Alterada!" (RF05.3 do PDF)
class SenhaAlteradaActivity : TelaBase() {

    lateinit var btnIrParaLogin: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_senha_alterada)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        btnIrParaLogin = findViewById(R.id.btnIrParaLogin)

        btnIrParaLogin.setOnClickListener {
            // RF05.3: Direciona o usuário para a tela de Login
            abrirTelaLimpandoHistorico(this, LoginActivity::class.java)
        }
    }
}