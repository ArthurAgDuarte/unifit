package com.example.unifit

import com.example.unifit.ui.acessibilidade.AcessibilidadeActivity
import com.example.unifit.ui.notificacoes.NotificacoesActivity
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.unifit.data.FichaRepository
import com.example.unifit.data.ProgressoRepository
import com.example.unifit.util.Constantes
import com.example.unifit.util.PreferenciasLocais
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.materialswitch.MaterialSwitch

class PerfilActivity : TelaBase() {
    lateinit var txtIniciais: TextView
    lateinit var txtNomeUsuario: TextView
    lateinit var txtCurso: TextView
    lateinit var txtTotalTreinos: TextView
    lateinit var txtTotalMinutos: TextView
    lateinit var txtTotalFichas: TextView
    lateinit var opcaoEditarPerfil: LinearLayout
    lateinit var opcaoLembretes: LinearLayout
    lateinit var switchLembretes: MaterialSwitch
    lateinit var opcaoAcessibilidade: LinearLayout
    lateinit var opcaoAjuda: LinearLayout
    lateinit var cardNumeros: LinearLayout
    lateinit var opcaoSobre: LinearLayout
    lateinit var opcaoSair: LinearLayout
    lateinit var bottomNavigation: BottomNavigationView

    private val fichaRepository = FichaRepository()
    private val progressoRepository = ProgressoRepository()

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
        txtCurso = findViewById(R.id.txtCurso)
        txtTotalTreinos = findViewById(R.id.txtTotalTreinos)
        txtTotalMinutos = findViewById(R.id.txtTotalMinutos)
        txtTotalFichas = findViewById(R.id.txtTotalFichas)
        opcaoEditarPerfil = findViewById(R.id.opcaoEditarPerfil)
        opcaoLembretes = findViewById(R.id.opcaoLembretes)
        switchLembretes = findViewById(R.id.switchLembretes)
        opcaoAcessibilidade = findViewById(R.id.opcaoAcessibilidade)
        opcaoAjuda = findViewById(R.id.opcaoAjuda)
        cardNumeros = findViewById(R.id.cardNumeros)
        opcaoSobre = findViewById(R.id.opcaoSobre)
        opcaoSair = findViewById(R.id.opcaoSair)
        bottomNavigation = findViewById(R.id.bottomNavigation)

        configurarMenuInferior(this, bottomNavigation, R.id.nav_perfil)

        // Números do card: "—" até o Firestore responder (carregarNumeros, no onResume)
        txtTotalTreinos.text = "—"
        txtTotalMinutos.text = "—"
        txtTotalFichas.text = "—"

        // RF19.3: "Lembretes" é o lembrete de treino, salvo no aparelho como os outros switches
        switchLembretes.isChecked = lembreteDeTreinoAtivo()
        switchLembretes.setOnCheckedChangeListener { _, ligado ->
            if (ligado == lembreteDeTreinoAtivo()) return@setOnCheckedChangeListener // só sincronizou no onResume
            PreferenciasLocais.salvarNotificacao(this, PreferenciasLocais.NOTIF_LEMBRETE_TREINO, ligado)
            val mensagem = if (ligado) "Lembretes ativados" else "Lembretes desativados"
            Toast.makeText(this, mensagem, Toast.LENGTH_SHORT).show()
        }
        // Tocar na linha toda também liga/desliga
        opcaoLembretes.setOnClickListener { switchLembretes.toggle() }

        opcaoEditarPerfil.setOnClickListener { abrirTela(this, EditarDadosActivity::class.java) } // RF19.1
        opcaoAcessibilidade.setOnClickListener {
            startActivity(Intent(this, AcessibilidadeActivity::class.java))
        }
        // Notificações (item da versão da Celina) -> Configurar Notificações (RF19.3)
        findViewById<LinearLayout>(R.id.opcaoNotificacoes).setOnClickListener {
            abrirTela(this, ConfigurarNotificacoesActivity::class.java)
        }
        // RF19.6: Meu Progresso e Histórico Fitness também como itens da lista
        findViewById<LinearLayout>(R.id.opcaoProgresso).setOnClickListener {
            abrirTela(this, ProgressoActivity::class.java)
        }
        findViewById<LinearLayout>(R.id.opcaoHistorico).setOnClickListener {
            abrirTela(this, HistoricoActivity::class.java)
        }
        // Sino no cabeçalho (RF06.2)
        findViewById<android.view.View>(R.id.btnNotificacoes).setOnClickListener {
            abrirTela(this, NotificacoesActivity::class.java)
        }
        findViewById<LinearLayout>(R.id.opcaoIndicadores).setOnClickListener {
            abrirTela(this, IndicadoresSaudeActivity::class.java) // RF17
        }
        opcaoAjuda.setOnClickListener { abrirTela(this, AjudaActivity::class.java) } // RF19.4 (a Ajuda tem o botão do Gym Bot)
        cardNumeros.setOnClickListener { abrirTela(this, ProgressoActivity::class.java) }
        opcaoSobre.setOnClickListener { mostrarSobre() }
        opcaoSair.setOnClickListener { confirmarSair() }

    }

    override fun onResume() {
        super.onResume()
        // Atualiza ao voltar do Editar dados ou de um treino concluído
        mostrarPerfil()
        carregarNumeros()
        // O "Lembrete de treino" também pode ter mudado em Configurar Notificações
        switchLembretes.isChecked = lembreteDeTreinoAtivo()
    }

    private fun lembreteDeTreinoAtivo() =
        PreferenciasLocais.notificacaoAtiva(this, PreferenciasLocais.NOTIF_LEMBRETE_TREINO)

    fun mostrarPerfil() {
        txtNomeUsuario.text = nomeUsuario
        // RF19: "Matrícula X • Curso" (curso só se existir em users/{uid}).
        // Aluno de fora da Unifor pode não ter matrícula: aí a linha some
        if (matriculaUsuario.isBlank()) {
            txtCurso.visibility = View.GONE
        } else {
            txtCurso.visibility = View.VISIBLE
            txtCurso.text = if (cursoUsuario.isBlank()) {
                "Matrícula $matriculaUsuario"
            } else {
                "Matrícula $matriculaUsuario • $cursoUsuario"
            }
        }

        txtIniciais.text = iniciaisDe(nomeUsuario)
    }

    // RF19: números do card com os dados do Firestore. Fichas = fichas do aluno; treino = um dia de
    // users/ana/progresso com ficha e pelo menos um exercício concluído; minutos = duração da ficha
    private fun carregarNumeros() {
        fichaRepository.buscarFichasDoAluno(
            onSuccess = { fichas ->
                if (isFinishing || isDestroyed) return@buscarFichasDoAluno
                txtTotalFichas.text = fichas.size.toString()
                progressoRepository.buscarTodosOsDias(
                    onSuccess = { dias ->
                        if (isFinishing || isDestroyed) return@buscarTodosOsDias
                        val treinos = dias.filter { it.fichaId.isNotEmpty() && it.exerciciosConcluidos.isNotEmpty() }
                        val minutos = treinos.sumOf { dia -> fichas.firstOrNull { it.id == dia.fichaId }?.duracaoMin ?: 0 }
                        txtTotalTreinos.text = treinos.size.toString()
                        txtTotalMinutos.text = minutos.toString()
                    },
                    onError = { erro -> Log.e(Constantes.TAG_FIREBASE, "Erro ao ler o progresso para o Perfil", erro) }
                )
            },
            onError = { erro -> Log.e(Constantes.TAG_FIREBASE, "Erro ao ler as fichas para o Perfil", erro) }
        )
    }

    fun mostrarSobre() {
        MaterialAlertDialogBuilder(this)
            .setTitle("UniFit")
            .setMessage("Seu treino, sua universidade.\n\nVersão 1.0")
            .setPositiveButton("Fechar", null)
            .show()
    }

    fun confirmarSair() {
        MaterialAlertDialogBuilder(this)
            .setTitle("Sair do UniFit?")
            .setMessage("Você precisará entrar novamente para acessar o UniFit.")
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Sair") { _, _ -> sairDaConta(this) } // RF19.5
            .show()
    }
}
