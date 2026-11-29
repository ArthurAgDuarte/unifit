package com.example.unifit

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import com.example.unifit.ui.notificacoes.NotificacoesActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.example.unifit.data.SessaoRepository

// Painel Admin (Dashboard) do administrador / coordenador (RF21, pág. 41 do PDF)
class DashboardAdmActivity : TelaBase() {

    lateinit var tvGreeting: TextView
    lateinit var tvSubtitle: TextView
    lateinit var ivNotification: ImageView
    lateinit var tilEmail: TextInputLayout
    lateinit var etEmail: TextInputEditText
    lateinit var btnSearch: MaterialButton
    lateinit var cvQuick1: LinearLayout
    lateinit var cvQuick2: LinearLayout
    lateinit var cvQuick3: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_dashboard_adm)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        tvGreeting = findViewById(R.id.tvGreeting)
        tvSubtitle = findViewById(R.id.tvSubtitle)
        ivNotification = findViewById(R.id.ivNotification)
        tilEmail = findViewById(R.id.tilEmail)
        etEmail = findViewById(R.id.etEmail)
        btnSearch = findViewById(R.id.btnSearch)
        cvQuick1 = findViewById(R.id.cvQuick1)
        cvQuick2 = findViewById(R.id.cvQuick2)
        cvQuick3 = findViewById(R.id.cvQuick3)

        mostrarSaudacao()

        // Limpa erro do campo de busca ao digitar
        etEmail.doAfterTextChanged { tilEmail.error = null }

        ivNotification.setOnClickListener {
            abrirTela(this, NotificacoesActivity::class.java)
        }

        // Consultar Usuário por e-mail (RF21.4, RF22.5)
        btnSearch.setOnClickListener {
            val email = etEmail.text.toString().trim()
            if (email.isEmpty()) {
                tilEmail.error = "Digite o e-mail do usuário"
            } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                tilEmail.error = "E-mail inválido"
            } else {
                // Busca pelo e-mail cadastrado; o Detalhe carrega o usuário pela posição na lista
                val indice = listaUsuarios.indexOfFirst { it.email.equals(email, ignoreCase = true) }
                if (indice == -1) {
                    tilEmail.error = "Usuário não encontrado"
                } else {
                    tilEmail.error = null
                    val intent = Intent(this, DetalheUsuarioActivity::class.java).apply {
                        putExtra("indiceUsuario", indice)
                    }
                    startActivity(intent)
                }
            }
        }

        // Atalhos de acesso rápido (RF21.4)
        cvQuick1.setOnClickListener {
            startActivity(Intent(this, GerenciarUsuariosActivity::class.java))
        }

        cvQuick2.setOnClickListener {
            startActivity(Intent(this, GerenciarAulasActivity::class.java))
        }

        cvQuick3.setOnClickListener {
            startActivity(Intent(this, ExerciciosAparelhosActivity::class.java))
        }

        // Cliques informativos nos cards de estatística (RF21.1)
        findViewById<MaterialCardView>(R.id.cvStat1).setOnClickListener {
            startActivity(Intent(this, GerenciarUsuariosActivity::class.java))
        }

        findViewById<MaterialCardView>(R.id.cvStat2).setOnClickListener {
            startActivity(Intent(this, GerenciarAulasActivity::class.java))
        }

        findViewById<MaterialCardView>(R.id.cvStat3).setOnClickListener {
            startActivity(Intent(this, ExerciciosAparelhosActivity::class.java))
        }

        // Card de ocupação: detalhes de capacidade e pico (RF21.2, RF21.3), como no export "DashBoard ADM"
        findViewById<View>(R.id.cvOccupation).setOnClickListener {
            MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dialog_occupation_title)
                .setMessage(R.string.dialog_occupation_msg)
                .setPositiveButton(R.string.btn_close, null)
                .show()
        }

        // Toque no logo/título: opção de sair (o painel não tem tela de Perfil com "Sair")
        val logoClick = View.OnClickListener {
            MaterialAlertDialogBuilder(this)
                .setTitle("Sair do Painel Admin?")
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Sair") { _, _ ->
                    SessaoRepository().sair()
                    abrirTelaLimpandoHistorico(this, LoginActivity::class.java)
                }
                .show()
        }
        findViewById<View>(R.id.vHeaderLogoBg).setOnClickListener(logoClick)
        findViewById<TextView>(R.id.tvHeaderTitle).setOnClickListener(logoClick)
    }

    // Recalcula ao voltar das telas de gestão (usuário, aula ou aparelho novo muda os números)
    override fun onResume() {
        super.onResume()
        atualizarIndicadores()
    }

    // RF21.1 / RF21.4: indicadores e resumos calculados das listas do administrador.
    // A variação "+12% mês" e a ocupação continuam de exemplo (não há histórico nem sensor).
    private fun atualizarIndicadores() {
        val alunosAtivos = listaUsuarios.count { !it.professor && it.ativo }
        val aulasHoje = listaAulas.filter { it.diaOffset == 0 }
        val lotadasHoje = aulasHoje.count { it.lotada() }
        val aparelhosOk = listaAparelhos.count { it.disponivel }
        val emManutencao = listaAparelhos.size - aparelhosOk

        findViewById<TextView>(R.id.tvStat1Value).text = alunosAtivos.toString()
        findViewById<TextView>(R.id.tvStat2Value).text = aulasHoje.size.toString()
        findViewById<TextView>(R.id.tvStat2Badge).text = plural(lotadasHoje, "lotada", "lotadas")
        findViewById<TextView>(R.id.tvStat3Value).text = "$aparelhosOk/${listaAparelhos.size}"
        findViewById<TextView>(R.id.tvStat3Badge).text = "$emManutencao em manutenção"

        findViewById<TextView>(R.id.tvQuick1Resumo).text = plural(listaUsuarios.size, "cadastrado", "cadastrados")
        findViewById<TextView>(R.id.tvQuick2Resumo).text = plural(aulasHoje.size, "aula hoje", "aulas hoje")
        findViewById<TextView>(R.id.tvQuick3Resumo).text =
            "${plural(listaExerciciosCatalogo.size, "exercício", "exercícios")} • " +
                plural(listaAparelhos.size, "aparelho", "aparelhos")
    }

    private fun plural(n: Int, singular: String, pluralTexto: String) = "$n ${if (n == 1) singular else pluralTexto}"

    // RF21: saúda o administrador pelo nome de quem entrou e mostra a data de hoje
    private fun mostrarSaudacao() {
        val primeiroNome = nomeUsuario.trim().substringBefore(' ')
            .takeIf { it.isNotBlank() && nomeUsuario != "Aluno UniFit" } ?: "Coordenador"
        tvGreeting.text = "Olá, $primeiroNome"
        tvSubtitle.text = "Resumo de hoje • ${dataPorExtenso(java.time.LocalDate.now())}"
    }
}
