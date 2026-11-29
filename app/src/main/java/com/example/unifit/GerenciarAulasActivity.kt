package com.example.unifit

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.MaterialAutoCompleteTextView
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import java.time.LocalDate
import java.time.temporal.ChronoUnit

// Tela "Gerenciar Aulas" do administrador (RF23, pág. 44)
class GerenciarAulasActivity : TelaBase() {
    lateinit var btnVoltar: View
    lateinit var layoutPeriodos: LinearLayout
    lateinit var layoutAulasAdmin: LinearLayout
    lateinit var txtSemAulas: TextView
    lateinit var fabNovaAula: View

    val periodos = listOf("Hoje", "Amanhã", "Esta semana")
    var periodoSelecionado = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_gerenciar_aulas)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        btnVoltar = findViewById(R.id.btnVoltar)
        layoutPeriodos = findViewById(R.id.layoutPeriodos)
        layoutAulasAdmin = findViewById(R.id.layoutAulasAdmin)
        txtSemAulas = findViewById(R.id.txtSemAulas)
        fabNovaAula = findViewById(R.id.fabNovaAula)

        btnVoltar.setOnClickListener { finish() }
        fabNovaAula.setOnClickListener { mostrarFormularioNovaAula() }
    }

    override fun onResume() {
        super.onResume()
        mostrarPeriodos()
        mostrarAulas()
    }

    fun mostrarPeriodos() {
        montarChips(this, layoutPeriodos, periodos, periodoSelecionado) { escolhido ->
            periodoSelecionado = escolhido
            mostrarPeriodos()
            mostrarAulas()
        }
    }

    fun mostrarAulas() {
        layoutAulasAdmin.removeAllViews()
        val indices = listaAulas.indices.filter {
            when (periodoSelecionado) {
                0 -> listaAulas[it].diaOffset == 0
                1 -> listaAulas[it].diaOffset == 1
                else -> listaAulas[it].diaOffset in 0..6
            }
        }.sortedWith(compareBy({ listaAulas[it].diaOffset }, { listaAulas[it].horario }))
        txtSemAulas.visibility = if (indices.isEmpty()) View.VISIBLE else View.GONE

        for (i in indices) {
            val item = layoutInflater.inflate(R.layout.item_card_lista, layoutAulasAdmin, false)
            preencherCardAula(this, item, listaAulas[i], true) // RF23.1: vagas ocupadas/total
            if (periodoSelecionado == 2) {
                // Na semana, mostra também o dia
                val txtTitulo = item.findViewById<TextView>(R.id.txtTituloItem)
                txtTitulo.text = "${txtTitulo.text} • ${nomeDoDia(listaAulas[i].diaOffset)}"
            }
            item.setOnClickListener {
                val intent = Intent(this, DetalheAulaActivity::class.java)
                intent.putExtra("indiceAula", i)
                startActivity(intent)
            }
            layoutAulasAdmin.addView(item)
        }
    }

    // Formulário "Nova aula" em Bottom Sheet (RF23.2 a RF23.6)
    fun mostrarFormularioNovaAula() {
        val view = layoutInflater.inflate(R.layout.sheet_nova_aula, null)
        val tilNomeAula = view.findViewById<TextInputLayout>(R.id.tilNomeAula)
        val tilCategoria = view.findViewById<TextInputLayout>(R.id.tilCategoria)
        val tilLocal = view.findViewById<TextInputLayout>(R.id.tilLocal)
        val tilProfessor = view.findViewById<TextInputLayout>(R.id.tilProfessor)
        val tilData = view.findViewById<TextInputLayout>(R.id.tilData)
        val tilHorario = view.findViewById<TextInputLayout>(R.id.tilHorario)
        val tilDuracao = view.findViewById<TextInputLayout>(R.id.tilDuracao)
        val tilVagas = view.findViewById<TextInputLayout>(R.id.tilVagas)

        val etNomeAula = view.findViewById<TextInputEditText>(R.id.etNomeAula)
        val edtCategoria = view.findViewById<MaterialAutoCompleteTextView>(R.id.edtCategoria)
        val edtLocal = view.findViewById<MaterialAutoCompleteTextView>(R.id.edtLocal)
        val etProfessor = view.findViewById<MaterialAutoCompleteTextView>(R.id.etProfessor)
        val etData = view.findViewById<TextInputEditText>(R.id.etData)
        val etHorario = view.findViewById<TextInputEditText>(R.id.etHorario)
        val etDuracao = view.findViewById<TextInputEditText>(R.id.etDuracao)
        val etVagas = view.findViewById<TextInputEditText>(R.id.etVagas)

        // Opções de categorias e salas
        val categoriasValidas = listOf("Spinning", "Yoga", "Funcional", "Pilates", "Zumba")
        val salasValidas = listOf("Sala de Ciclismo", "Sala 1", "Sala 2", "Área Funcional")
        edtCategoria.setSimpleItems(categoriasValidas.toTypedArray())
        edtLocal.setSimpleItems(salasValidas.toTypedArray())

        // Professores ativos
        val professores = listaUsuarios.filter { it.professor && it.ativo }
        etProfessor.setSimpleItems(professores.map { it.nome }.toTypedArray())

        // Seleção de Data pelo calendário; é ela que define o dia da aula
        val hoje = LocalDate.now()
        var dataEscolhida = hoje
        etData.setText("%02d/%02d/%d".format(hoje.dayOfMonth, hoje.monthValue, hoje.year))
        etData.setOnClickListener {
            DatePickerDialog(this, { _, ano, mes, dia ->
                dataEscolhida = LocalDate.of(ano, mes + 1, dia)
                etData.setText("%02d/%02d/%d".format(dia, mes + 1, ano))
                tilData.error = null
            }, dataEscolhida.year, dataEscolhida.monthValue - 1, dataEscolhida.dayOfMonth).show()
        }

        // Seleção de Horário pelo relógio
        etHorario.setText("18:30")
        etHorario.setOnClickListener {
            TimePickerDialog(this, { _, hora, minuto ->
                etHorario.setText("%02d:%02d".format(hora, minuto))
                tilHorario.error = null
            }, 18, 30, true).show()
        }

        // Valores padrão pré-preenchidos como no protótipo
        etDuracao.setText("45")
        etVagas.setText("20")

        val painel = BottomSheetDialog(this)
        painel.setContentView(view)

        // Botão X: fecha o formulário sem salvar (RF23.6)
        view.findViewById<View>(R.id.btnFecharSheet).setOnClickListener { painel.dismiss() }

        view.findViewById<MaterialButton>(R.id.btnSalvarAula).setOnClickListener {
            val nome = etNomeAula.text.toString().trim()
            val categoriaSel = edtCategoria.text.toString().trim()
            val localSel = edtLocal.text.toString().trim()
            val nomeProfessor = etProfessor.text.toString().trim()
            val horario = etHorario.text.toString().trim()
            val duracao = etDuracao.text.toString().toIntOrNull()
            val vagas = etVagas.text.toString().toIntOrNull()
            // Dias entre hoje e a data escolhida (0 = hoje). A tela de Aulas mostra até 6 dias à frente
            val diaOffset = ChronoUnit.DAYS.between(hoje, dataEscolhida).toInt()

            // Validações obrigatórias (RF23.4)
            tilNomeAula.error = if (nome.isEmpty()) "Informe o nome da aula" else null
            tilCategoria.error = if (categoriaSel.isEmpty()) "Selecione a categoria" else null
            tilLocal.error = if (localSel.isEmpty()) "Selecione a sala" else null
            tilProfessor.error = if (nomeProfessor.isEmpty()) "Selecione o professor" else null
            tilData.error = when {
                diaOffset < 0 -> "A data não pode ser no passado"
                diaOffset > 6 -> "Escolha uma data nos próximos 6 dias"
                else -> null
            }
            tilHorario.error = if (horario.isEmpty()) "Escolha o horário" else null
            tilDuracao.error = if (duracao == null || duracao <= 0) "Inválido" else null
            tilVagas.error = if (vagas == null || vagas <= 0) "Inválido" else null

            if (tilNomeAula.error != null || tilCategoria.error != null ||
                tilLocal.error != null || tilProfessor.error != null ||
                tilData.error != null || tilHorario.error != null || tilDuracao.error != null ||
                tilVagas.error != null
            ) return@setOnClickListener

            val profObj = professores.firstOrNull { it.nome == nomeProfessor }
            val tituloProf = if (profObj?.detalhe?.startsWith("Professora") == true) "Prof.ª" else "Prof."
            val professorFormatado = if (profObj != null) "$tituloProf ${nomeProfessor.split(" ").first()}" else "Prof. $nomeProfessor"

            // Registra a nova aula e atualiza a listagem (RF23.5)
            listaAulas.add(0, Aula(nome, categoriaSel, professorFormatado, diaOffset, horario,
                localSel, vagas!!, 0, false, iconeDaCategoria(categoriaSel), duracao!!))

            Toast.makeText(this, "Aula cadastrada com sucesso!", Toast.LENGTH_SHORT).show()
            painel.dismiss()
            mostrarAulas()
        }
        painel.show()
    }
}