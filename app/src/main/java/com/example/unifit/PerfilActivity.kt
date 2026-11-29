package com.example.unifit

import android.content.Intent
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.unifit.ui.acessibilidade.AcessibilidadeActivity
import com.example.unifit.ui.notificacoes.NotificacoesActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.dialog.MaterialAlertDialogBuilder

// Tela "Perfil" (RF19 do PDF)
class PerfilActivity : TelaBase() {

    lateinit var txtIniciais: TextView
    lateinit var txtNomeUsuario: TextView
    lateinit var txtMatriculaECurso: TextView
    lateinit var opcaoMeuProgresso: LinearLayout
    lateinit var opcaoHistorico: LinearLayout
    lateinit var opcaoIndicadores: LinearLayout
    lateinit var opcaoEditarPerfil: LinearLayout
    lateinit var opcaoAcessibilidade: LinearLayout
    lateinit var opcaoNotificacoes: LinearLayout
    lateinit var opcaoAjuda: LinearLayout
    lateinit var opcaoSair: LinearLayout
    lateinit var bottomNavigation: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_perfil)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            WindowInsetsCompat.CONSUMED
        }

        txtIniciais = findViewById(R.id.txtIniciais)
        txtNomeUsuario = findViewById(R.id.txtNomeUsuario)
        txtMatriculaECurso = findViewById(R.id.txtMatriculaECurso)

        opcaoMeuProgresso = findViewById(R.id.opcaoMeuProgresso)
        opcaoHistorico = findViewById(R.id.opcaoHistorico)
        opcaoIndicadores = findViewById(R.id.opcaoIndicadores)

        opcaoEditarPerfil = findViewById(R.id.opcaoEditarPerfil)
        opcaoAcessibilidade = findViewById(R.id.opcaoAcessibilidade)
        opcaoNotificacoes = findViewById(R.id.opcaoNotificacoes)
        opcaoAjuda = findViewById(R.id.opcaoAjuda)
        opcaoSair = findViewById(R.id.opcaoSair)
        bottomNavigation = findViewById(R.id.bottomNavigation)

        configurarMenuInferior(this, bottomNavigation, R.id.nav_perfil)

        // Seção Minha evolução (RF19.6)
        opcaoMeuProgresso.setOnClickListener { abrirTela(this, ProgressoActivity::class.java) }
        opcaoHistorico.setOnClickListener { abrirTela(this, HistoricoActivity::class.java) }
        opcaoIndicadores.setOnClickListener { abrirTela(this, IndicadoresSaudeActivity::class.java) }

        // Seção Conta (RF19.1 - RF19.5)
        opcaoEditarPerfil.setOnClickListener { abrirTela(this, EditarDadosActivity::class.java) } // RF19.1
        opcaoAcessibilidade.setOnClickListener { startActivity(Intent(this, AcessibilidadeActivity::class.java)) } // RF19.2
        opcaoNotificacoes.setOnClickListener { abrirTela(this, ConfigurarNotificacoesActivity::class.java) } // RF19.3
        opcaoAjuda.setOnClickListener { abrirTela(this, AjudaActivity::class.java) } // RF19.4
        opcaoSair.setOnClickListener { confirmarSair() } // RF19.5
    }

    override fun onResume() {
        super.onResume()
        mostrarPerfil()
    }

    fun mostrarPerfil() {
        txtNomeUsuario.text = nomeUsuario
        txtMatriculaECurso.text = "Matrícula $matriculaUsuario • $cursoUsuario"
        txtIniciais.text = iniciaisDe(nomeUsuario)
    }

    fun confirmarSair() {
        MaterialAlertDialogBuilder(this)
            .setTitle("Sair do UniFit?")
            .setMessage("Deseja realmente encerrar a sessão neste aparelho?")
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Sair") { _, _ ->
                // Encerra a sessão e volta para o Login (RF19.5)
                abrirTelaLimpandoHistorico(this, LoginActivity::class.java)
            }
            .show()
    }
}