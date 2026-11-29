package com.example.unifit
import com.example.unifit.ui.notificacoes.NotificacoesActivity
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.unifit.data.FichaRepository
import com.example.unifit.data.ProgressoRepository
import com.example.unifit.model.Progresso
import com.example.unifit.ui.detalhetreino.DetalheTreinoActivity
import com.example.unifit.util.Constantes
import java.time.LocalDate
import java.time.format.TextStyle
import com.example.unifit.model.Ficha as FichaDoDia

class HomeActivity : TelaBase() {

    private val fichaRepository = FichaRepository()
    private val progressoRepository = ProgressoRepository()

    // Ficha que o card "Treino do Dia" está mostrando (null = nenhuma ficha hoje)
    private var fichaDoDia: FichaDoDia? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_home)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.home_root)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )
            insets
        }

        // Navegação (RF06, RF07)
        findViewById<View>(R.id.btnNotificacoes).setOnClickListener {
            abrirTela(this, NotificacoesActivity::class.java)
        }
        // RF07.3: abre o Detalhe do Treino da ficha de hoje; sem ficha hoje, vai para Meus Treinos
        findViewById<View>(R.id.btnContinuarTreino).setOnClickListener {
            val ficha = fichaDoDia
            if (ficha != null) {
                startActivity(Intent(this, DetalheTreinoActivity::class.java)
                    .putExtra(Constantes.EXTRA_FICHA_ID, ficha.id))
            } else {
                abrirAba(this, R.id.nav_treinos)
            }
        }
        findViewById<View>(R.id.atalhoMapa).setOnClickListener { abrirAba(this, R.id.nav_mapa) }
        findViewById<View>(R.id.atalhoAulas).setOnClickListener { abrirAba(this, R.id.nav_aulas) }
        findViewById<View>(R.id.btnVerTodasReservas).setOnClickListener {
            abrirTela(this, ReservasActivity::class.java)
        }
        // Próxima aula reservada -> Detalhe da Aula (RF07.5); sem reserva, abre Aulas
        findViewById<View>(R.id.cardProximaAula).setOnClickListener {
            val indice = indiceProximaAula()
            if (indice >= 0) {
                val intent = Intent(this, DetalheAulaActivity::class.java)
                intent.putExtra("indiceAula", indice)
                startActivity(intent)
            } else {
                abrirAba(this, R.id.nav_aulas)
            }
        }
        // Gym Bot (RF07.7)
        findViewById<View>(R.id.fabGymBot).setOnClickListener {
            abrirTela(this, GymBotActivity::class.java)
        }
        configurarMenuDesenhado(this, R.id.nav_inicio)
    }

    // RF07: saúda pelo primeiro nome e mostra a data de hoje ("Quarta-feira, 16 de setembro")
    private fun mostrarSaudacao() {
        val primeiroNome = nomeUsuario.trim().substringBefore(' ').ifBlank { "Aluno" }
        findViewById<TextView>(R.id.txtSaudacao).text = "Olá, $primeiroNome 👋"

        val hoje = LocalDate.now()
        val diaDaSemana = hoje.dayOfWeek.getDisplayName(TextStyle.FULL, localeBrasil)
            .replaceFirstChar { it.uppercase(localeBrasil) }
        findViewById<TextView>(R.id.txtDataHome).text =
            "$diaDaSemana, ${dataPorExtenso(hoje)} • Bora treinar?"
    }

    override fun onResume() {
        super.onResume()
        mostrarSaudacao() // também atualiza depois do Editar dados
        carregarTreinoDoDia() // também atualiza depois de concluir exercícios (RF10.3)
        mostrarProximaAula() // também atualiza depois de reservar/cancelar (RF13.2)
    }

    // RF07.1 / RF07.2: a ficha de hoje (a mesma de Meus Treinos) e o progresso salvo no Firestore
    private fun carregarTreinoDoDia() {
        val hoje = LocalDate.now()
        findViewById<TextView>(R.id.txtDiaTreino).text = diasDaSemana[hoje.dayOfWeek.value - 1]

        fichaRepository.buscarFichasDoDia(
            hoje.dayOfWeek.value, // 1 = segunda ... 7 = domingo
            onSuccess = { fichas ->
                if (isFinishing || isDestroyed) return@buscarFichasDoDia
                progressoRepository.buscarProgressoDeHoje(
                    onSuccess = { progresso ->
                        if (isFinishing || isDestroyed) return@buscarProgressoDeHoje
                        // Se um treino já foi iniciado hoje, mostra essa ficha; senão, a primeira do dia
                        val ficha = fichas.firstOrNull { it.id == progresso?.fichaId } ?: fichas.firstOrNull()
                        mostrarTreinoDoDia(ficha, progresso)
                    },
                    onError = { erro ->
                        Log.e(Constantes.TAG_FIREBASE, "Erro ao ler o progresso de hoje", erro)
                        if (isFinishing || isDestroyed) return@buscarProgressoDeHoje
                        mostrarTreinoDoDia(fichas.firstOrNull(), null)
                    }
                )
            },
            onError = { erro ->
                Log.e(Constantes.TAG_FIREBASE, "Erro ao ler a ficha de hoje", erro)
                if (isFinishing || isDestroyed) return@buscarFichasDoDia
                mostrarTreinoDoDia(null, null)
            }
        )
    }

    private fun mostrarTreinoDoDia(ficha: FichaDoDia?, progresso: Progresso?) {
        fichaDoDia = ficha
        val txtNome = findViewById<TextView>(R.id.txtNomeTreino)
        val txtDetalhes = findViewById<TextView>(R.id.txtDetalhesTreino)
        val txtProgresso = findViewById<TextView>(R.id.txtProgressoTreino)
        val txtPercentual = findViewById<TextView>(R.id.txtPercentualTreino)
        val barra = findViewById<ProgressBar>(R.id.progressoTreinoDia)
        val botao = findViewById<TextView>(R.id.btnContinuarTreino)

        if (ficha == null) {
            txtNome.text = "Dia de descanso"
            txtDetalhes.text = "Nenhuma ficha de treino para hoje"
            txtProgresso.text = "Sem treino hoje"
            txtPercentual.text = ""
            barra.progress = 0
            botao.text = "Ver meus treinos   ›"
            return
        }

        val total = ficha.exercicios.size
        // Só conta os concluídos desta ficha (o progresso de hoje guarda os ids dos exercícios)
        val idsConcluidos = if (progresso?.fichaId == ficha.id) progresso?.exerciciosConcluidos.orEmpty().toSet() else emptySet()
        val feitos = ficha.exercicios.count { it.exercicioId in idsConcluidos }
        val percentual = if (total > 0) feitos * 100 / total else 0

        txtNome.text = ficha.nome
        txtDetalhes.text = "$total exercícios • ~${ficha.duracaoMin} min • ${ficha.dificuldade}"
        txtProgresso.text = "$feitos de $total concluídos"
        txtPercentual.text = "$percentual%"
        barra.progress = percentual
        botao.text = when {
            total > 0 && feitos == total -> "Treino concluído   ›"
            feitos > 0 || progresso?.fichaId == ficha.id -> "Continuar treino   ›"
            else -> "Iniciar treino   ›"
        }
    }

    // RF07.5: a reserva mais próxima (dia e horário) entre as aulas reservadas
    private fun indiceProximaAula(): Int {
        val reservadas = listaAulas.withIndex().filter { it.value.reservada }
        return reservadas.minWithOrNull(compareBy({ it.value.diaOffset }, { it.value.horario }))?.index ?: -1
    }

    private fun mostrarProximaAula() {
        val txtNome = findViewById<TextView>(R.id.txtProximaAulaNome)
        val txtInfo = findViewById<TextView>(R.id.txtProximaAulaInfo)
        val txtStatus = findViewById<TextView>(R.id.txtProximaAulaStatus)
        val icone = findViewById<ImageView>(R.id.imgProximaAula)

        val indice = indiceProximaAula()
        if (indice < 0) {
            txtNome.text = "Nenhuma aula reservada"
            txtInfo.text = "Toque para ver as aulas coletivas"
            txtStatus.visibility = View.GONE
            icone.setImageResource(R.drawable.ic_atividade)
            icone.contentDescription = null
            return
        }
        val aula = listaAulas[indice]
        txtNome.text = aula.nome
        txtInfo.text = "${nomeDoDia(aula.diaOffset)}, ${aula.horario} • ${aula.professor}"
        txtStatus.text = "Confirmada"
        txtStatus.visibility = View.VISIBLE
        icone.setImageResource(aula.icone)
        icone.contentDescription = aula.nome
    }
}
