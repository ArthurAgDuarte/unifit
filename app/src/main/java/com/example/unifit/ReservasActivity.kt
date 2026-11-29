package com.example.unifit
import com.example.unifit.ui.notificacoes.NotificacoesActivity

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.dialog.MaterialAlertDialogBuilder

// Tela "Minhas Reservas" (RF14): Próximas vêm das aulas reservadas (listaAulas) e o
// Histórico de historicoReservas, com filtro por status (RF14.3)
class ReservasActivity : TelaBase() {

    private lateinit var layoutProximas: LinearLayout
    private lateinit var layoutHistorico: LinearLayout
    private lateinit var btnVerTodas: TextView
    private lateinit var btnFiltrar: TextView

    private var mostrarTodasProximas = false
    private val filtros = arrayOf("Todas", "Confirmadas", "Canceladas")
    private var filtroHistorico = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_reservas)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        layoutProximas = findViewById(R.id.layoutProximas)
        layoutHistorico = findViewById(R.id.layoutHistorico)
        btnVerTodas = findViewById(R.id.btnVerTodasProximas)
        btnFiltrar = findViewById(R.id.btnFiltrarHistorico)

        // Navegação: sino -> Notificações (RF06.4) e menu inferior (RF06)
        findViewById<View>(R.id.btnNotificacoes).setOnClickListener {
            abrirTela(this, NotificacoesActivity::class.java)
        }
        // "Ver todas" em Próximas (RF14.2): mostra todas as reservas; com até 2, abre Aulas para reservar mais
        btnVerTodas.setOnClickListener {
            if (aulasReservadas().size > LIMITE_PROXIMAS) {
                mostrarTodasProximas = !mostrarTodasProximas
                mostrarProximas()
            } else {
                abrirAba(this, R.id.nav_aulas)
            }
        }
        // "Filtrar" no Histórico (RF14.2, RF14.3): por status
        btnFiltrar.setOnClickListener { escolherFiltro() }

        configurarMenuDesenhado(this, R.id.nav_aulas)
    }

    // Recarrega ao voltar do Detalhe da Aula (reserva cancelada vai para o Histórico)
    override fun onResume() {
        super.onResume()
        mostrarProximas()
        mostrarHistorico()
    }

    // Índices das aulas reservadas, da mais próxima para a mais distante
    private fun aulasReservadas(): List<Int> =
        listaAulas.indices.filter { listaAulas[it].reservada }
            .sortedWith(compareBy({ listaAulas[it].diaOffset }, { listaAulas[it].horario }))

    private fun mostrarProximas() {
        val reservadas = aulasReservadas()
        val visiveis = if (mostrarTodasProximas) reservadas else reservadas.take(LIMITE_PROXIMAS)
        btnVerTodas.text = if (mostrarTodasProximas && reservadas.size > LIMITE_PROXIMAS) "Ver menos" else "Ver todas"

        layoutProximas.removeAllViews()
        findViewById<View>(R.id.txtSemProximas).visibility = if (reservadas.isEmpty()) View.VISIBLE else View.GONE
        for ((posicao, indice) in visiveis.withIndex()) {
            val aula = listaAulas[indice]
            val card = criarCard(
                posicao,
                aula.nome,
                aula.icone,
                "${nomeDoDia(aula.diaOffset)} • ${aula.horario}", // "Hoje • 18:30", "Sex, 18/09 • 19:00"
                cancelada = false,
                passada = false
            )
            // RF14.1: abre o Detalhe da Aula (onde também dá para cancelar)
            card.setOnClickListener {
                startActivity(Intent(this, DetalheAulaActivity::class.java).putExtra("indiceAula", indice))
            }
            layoutProximas.addView(card)
        }
    }

    private fun mostrarHistorico() {
        val filtradas = historicoReservas
            .filter {
                when (filtroHistorico) {
                    1 -> !it.cancelada
                    2 -> it.cancelada
                    else -> true
                }
            }
            .sortedByDescending { it.data }
        btnFiltrar.text = if (filtroHistorico == 0) "Filtrar" else "Filtrar: ${filtros[filtroHistorico]}"

        layoutHistorico.removeAllViews()
        findViewById<View>(R.id.txtSemHistorico).visibility = if (filtradas.isEmpty()) View.VISIBLE else View.GONE
        for ((posicao, reserva) in filtradas.withIndex()) {
            val data = reserva.data
            val quando = "${diasDaSemana[data.dayOfWeek.value - 1]}, %02d/%02d • ${reserva.horario}"
                .format(data.dayOfMonth, data.monthValue)
            layoutHistorico.addView(
                criarCard(posicao, reserva.nome, reserva.icone, quando, reserva.cancelada, passada = true)
            )
        }
    }

    private fun escolherFiltro() {
        MaterialAlertDialogBuilder(this)
            .setTitle("Filtrar histórico")
            .setSingleChoiceItems(filtros, filtroHistorico) { dialogo, escolhido ->
                filtroHistorico = escolhido
                mostrarHistorico()
                dialogo.dismiss()
            }
            .setNegativeButton("Fechar", null)
            .show()
    }

    // Card igual aos do protótipo: ícone azul nas próximas e cinza no histórico
    private fun criarCard(
        posicao: Int,
        nome: String,
        icone: Int,
        quando: String,
        cancelada: Boolean,
        passada: Boolean
    ): View {
        val card = layoutInflater.inflate(R.layout.item_reserva, layoutProximas, false)
        if (posicao > 0) {
            (card.layoutParams as LinearLayout.LayoutParams).topMargin =
                (14 * resources.displayMetrics.density).toInt()
        }
        card.findViewById<ImageView>(R.id.imgReserva).apply {
            setImageResource(icone)
            if (passada) {
                setBackgroundResource(R.drawable.bg_icon_gray)
                imageTintList = ColorStateList.valueOf(Color.parseColor("#777D89"))
            }
        }
        card.findViewById<TextView>(R.id.txtReservaNome).text = nome
        card.findViewById<TextView>(R.id.txtReservaInfo).text = quando
        card.findViewById<TextView>(R.id.txtReservaStatus).apply {
            text = if (cancelada) "Cancelada" else "Confirmada"
            setBackgroundResource(if (cancelada) R.drawable.bg_cancelled else R.drawable.bg_confirmed)
        }
        if (!passada) card.isClickable = true else card.foreground = null
        return card
    }

    companion object {
        private const val LIMITE_PROXIMAS = 2
    }
}
