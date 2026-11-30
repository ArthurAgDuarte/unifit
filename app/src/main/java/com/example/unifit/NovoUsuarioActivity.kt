package com.example.unifit

import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import com.example.unifit.util.Validacoes
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

// Tela "Novo Usuário" (RF22.4, RF22.6). Com o extra "indiceUsuario" vira "Editar usuário" (RF22.5).
// Os dados ficam só na memória (listaUsuarios), como as outras telas do administrador.
class NovoUsuarioActivity : TelaBase() {

    lateinit var btnVoltar: View
    lateinit var txtTituloTela: TextView
    lateinit var tilNome: TextInputLayout
    lateinit var etNome: TextInputEditText
    lateinit var tilEmail: TextInputLayout
    lateinit var etEmail: TextInputEditText
    lateinit var txtLabelMatricula: TextView
    lateinit var tilMatricula: TextInputLayout
    lateinit var etMatricula: TextInputEditText
    lateinit var btnPapelAluno: TextView
    lateinit var btnPapelProfessor: TextView
    lateinit var layoutSecaoModalidades: LinearLayout
    lateinit var chipsModalidades: List<Chip>
    lateinit var btnCadastrar: MaterialButton

    var eProfessor = true // Padrão selecionado como no protótipo

    // -1 = cadastro novo; senão, posição do usuário em listaUsuarios
    var indiceEdicao = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_novo_usuario)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        btnVoltar = findViewById(R.id.btnVoltar)
        txtTituloTela = findViewById(R.id.txtTituloTela)
        tilNome = findViewById(R.id.tilNome)
        etNome = findViewById(R.id.etNome)
        tilEmail = findViewById(R.id.tilEmail)
        etEmail = findViewById(R.id.etEmail)
        txtLabelMatricula = findViewById(R.id.txtLabelMatricula)
        tilMatricula = findViewById(R.id.tilMatricula)
        etMatricula = findViewById(R.id.etMatricula)
        btnPapelAluno = findViewById(R.id.btnPapelAluno)
        btnPapelProfessor = findViewById(R.id.btnPapelProfessor)
        layoutSecaoModalidades = findViewById(R.id.layoutSecaoModalidades)
        chipsModalidades = listOf<Chip>(
            findViewById(R.id.chipSpinning),
            findViewById(R.id.chipYoga),
            findViewById(R.id.chipFuncional),
            findViewById(R.id.chipPilates),
            findViewById(R.id.chipZumba)
        )
        btnCadastrar = findViewById(R.id.btnCadastrar)

        // Limpeza de erros ao digitar
        etNome.doAfterTextChanged { tilNome.error = null }
        etEmail.doAfterTextChanged { tilEmail.error = null }
        etMatricula.doAfterTextChanged { tilMatricula.error = null }

        btnVoltar.setOnClickListener { finish() }

        // Seleção de Papel (Aluno x Professor)
        btnPapelAluno.setOnClickListener { selecionarPapel(isProfessor = false) }
        btnPapelProfessor.setOnClickListener { selecionarPapel(isProfessor = true) }

        btnCadastrar.setOnClickListener { salvarUsuario() }

        val indiceRecebido = intent.getIntExtra("indiceUsuario", -1)
        val usuarioEditado = listaUsuarios.getOrNull(indiceRecebido)
        if (usuarioEditado != null) {
            indiceEdicao = indiceRecebido
            preencherParaEdicao(usuarioEditado)
        } else {
            // Inicia com Professor selecionado como na imagem
            selecionarPapel(isProfessor = true)
        }
    }

    // Modo edição: mesmo formulário, já preenchido
    fun preencherParaEdicao(usuario: Usuario) {
        txtTituloTela.text = "Editar usuário"
        btnCadastrar.text = "Salvar alterações"

        etNome.setText(usuario.nome)
        etEmail.setText(usuario.email)
        etMatricula.setText(usuario.matricula)
        selecionarPapel(usuario.professor)

        // "Professor • Spinning, Yoga" -> marca os chips Spinning e Yoga
        if (usuario.professor) {
            val modalidades = usuario.detalhe.substringAfter("•", "").split(",").map { it.trim() }
            chipsModalidades.forEach { it.isChecked = it.text.toString() in modalidades }
        }
    }

    fun selecionarPapel(isProfessor: Boolean) {
        eProfessor = isProfessor
        // O exemplo do campo segue a regra do papel (RNF08)
        etEmail.hint = if (isProfessor) "nome@unifor.br" else "nome@exemplo.com"
        tilEmail.error = null
        // Professor: função obrigatória. Aluno: matrícula opcional (quem não é da Unifor não tem)
        txtLabelMatricula.text = if (isProfessor) "Função" else "Matrícula (opcional)"
        etMatricula.hint = if (isProfessor) "Ex.: Instrutor" else "Ex.: 2023104587"
        tilMatricula.error = null
        if (isProfessor) {
            btnPapelProfessor.setBackgroundResource(R.drawable.bg_papel_selecionado)
            btnPapelProfessor.setTextColor(getColor(R.color.white))
            btnPapelAluno.setBackgroundResource(R.drawable.bg_papel_deselecionado)
            btnPapelAluno.setTextColor(getColor(R.color.texto_principal))
            layoutSecaoModalidades.visibility = View.VISIBLE
        } else {
            btnPapelAluno.setBackgroundResource(R.drawable.bg_papel_selecionado)
            btnPapelAluno.setTextColor(getColor(R.color.white))
            btnPapelProfessor.setBackgroundResource(R.drawable.bg_papel_deselecionado)
            btnPapelProfessor.setTextColor(getColor(R.color.texto_principal))
            layoutSecaoModalidades.visibility = View.GONE
        }
    }

    fun salvarUsuario() {
        val nome = etNome.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val matricula = etMatricula.text.toString().trim()

        tilNome.error = if (nome.isEmpty()) "Informe o nome completo" else null
        // RNF08: professor precisa de e-mail da Unifor; aluno pode usar qualquer e-mail válido
        tilEmail.error = when {
            email.isEmpty() -> "Informe o e-mail"
            !Validacoes.emailValido(email) -> "E-mail inválido"
            eProfessor && !Validacoes.emailUnifor(email) -> "Professores precisam de e-mail da Unifor (unifor.br)"
            else -> null
        }
        tilMatricula.error = if (eProfessor && matricula.isEmpty()) "Informe a função" else null

        if (tilNome.error != null || tilEmail.error != null || tilMatricula.error != null) {
            return
        }

        val modalidadesSelecionadas = if (eProfessor) {
            chipsModalidades.filter { it.isChecked }.map { it.text.toString() }
        } else emptyList()

        val detalhe = if (eProfessor) {
            if (modalidadesSelecionadas.isNotEmpty()) {
                "Professor • ${modalidadesSelecionadas.joinToString(", ")}"
            } else {
                "Professor • $matricula"
            }
        } else if (matricula.isNotEmpty()) {
            "Mat. $matricula • Aluno"
        } else {
            "Aluno" // aluno sem matrícula: a lista mostra só o papel
        }

        val anterior = listaUsuarios.getOrNull(indiceEdicao)
        if (anterior != null) {
            // Mantém o status e o telefone, que não estão neste formulário
            listaUsuarios[indiceEdicao] = anterior.copy(
                nome = nome,
                detalhe = detalhe,
                professor = eProfessor,
                matricula = matricula,
                email = email
            )
            Toast.makeText(this, "Dados do usuário atualizados!", Toast.LENGTH_SHORT).show()
        } else {
            listaUsuarios.add(0, Usuario(nome, detalhe, eProfessor, true, matricula, email))
            Toast.makeText(this, "Usuário cadastrado com sucesso!", Toast.LENGTH_SHORT).show()
        }
        finish()
    }
}
