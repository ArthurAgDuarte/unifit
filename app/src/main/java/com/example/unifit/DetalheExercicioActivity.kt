package com.example.unifit

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.unifit.data.ProgressoRepository
import com.example.unifit.util.Constantes
import com.google.android.material.button.MaterialButton

// Tela "Exercício" (RF10). Abre de dois jeitos:
// - pela ficha (Detalhe do Treino): extras "exercicioId", "nomeExercicio", "series", "repeticoes", "carga"
//   e "jaConcluido"
// - pelo catálogo do admin (Exercícios e Aparelhos): extras "nomeExercicio", "musculos", "passos"
//   e "apenasVisualizacao" (sem séries/carga e sem o botão de concluir)
class DetalheExercicioActivity : TelaBase() {
    lateinit var btnVoltar: View
    lateinit var frameVideo: FrameLayout
    lateinit var txtDuracaoVideo: TextView
    lateinit var txtNomeExercicio: TextView
    lateinit var txtMusculos: TextView
    lateinit var txtSeries: TextView
    lateinit var txtRepeticoes: TextView
    lateinit var txtCarga: TextView
    lateinit var layoutPassos: LinearLayout
    lateinit var btnVerEmLibras: MaterialButton
    lateinit var btnConcluirExercicio: MaterialButton
    lateinit var divisorRodape: View

    var exercicioId: String? = null
    var nomeExercicio = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_detalhe_exercicio)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        btnVoltar = findViewById(R.id.btnVoltar)
        frameVideo = findViewById(R.id.frameVideo)
        txtDuracaoVideo = findViewById(R.id.txtDuracaoVideo)
        txtNomeExercicio = findViewById(R.id.txtNomeExercicio)
        txtMusculos = findViewById(R.id.txtMusculos)
        txtSeries = findViewById(R.id.txtSeries)
        txtRepeticoes = findViewById(R.id.txtRepeticoes)
        txtCarga = findViewById(R.id.txtCarga)
        layoutPassos = findViewById(R.id.layoutPassos)
        btnVerEmLibras = findViewById(R.id.btnVerEmLibras)
        btnConcluirExercicio = findViewById(R.id.btnConcluirExercicio)
        divisorRodape = findViewById(R.id.divisorRodape)
        // Cantos arredondados do vídeo: android:clipToOutline no XML só vale a partir da API 31
        frameVideo.clipToOutline = true

        exercicioId = intent.getStringExtra("exercicioId")
        nomeExercicio = intent.getStringExtra("nomeExercicio") ?: "Exercício"

        // Séries, repetições e carga só existem quando vem de uma ficha
        val series = intent.getIntExtra("series", -1)
        val repeticoes = intent.getIntExtra("repeticoes", -1)
        txtSeries.text = if (series > 0) series.toString() else "—"
        txtRepeticoes.text = if (repeticoes > 0) repeticoes.toString() else "—"
        txtCarga.text = intent.getStringExtra("carga") ?: "—"

        // Só dá para concluir um exercício de uma ficha (RF10.3); o catálogo do admin é só consulta
        val podeConcluir = !exercicioId.isNullOrEmpty() &&
            !intent.getBooleanExtra("apenasVisualizacao", false)
        if (!podeConcluir) {
            btnConcluirExercicio.visibility = View.GONE
            divisorRodape.visibility = View.GONE
        } else if (intent.getBooleanExtra("jaConcluido", false)) {
            // Já concluído hoje: dá para rever o exercício, mas não concluir de novo
            btnConcluirExercicio.text = "Exercício concluído ✓"
            btnConcluirExercicio.isEnabled = false
        }

        mostrarInformacoes()

        btnVoltar.setOnClickListener { finish() }
        frameVideo.setOnClickListener { abrirVideo() }
        btnVerEmLibras.setOnClickListener {
            // RF10.4: a integração com o VLibras ainda não foi feita
            Toast.makeText(this, "Tradução em Libras (VLibras): em breve", Toast.LENGTH_SHORT).show()
        }
        btnConcluirExercicio.setOnClickListener { concluirExercicio() }
    }

    fun mostrarInformacoes() {
        val info = infoDe(nomeExercicio)
        // Passos cadastrados no catálogo têm prioridade sobre os passos padrão
        val passos = intent.getStringArrayListExtra("passos")?.takeIf { it.isNotEmpty() } ?: info.passos

        txtNomeExercicio.text = nomeExercicio
        txtMusculos.text = intent.getStringExtra("musculos") ?: info.musculos
        txtDuracaoVideo.text = info.duracaoVideo

        layoutPassos.removeAllViews()
        for (i in passos.indices) {
            val itemPasso = layoutInflater.inflate(R.layout.item_passo, layoutPassos, false)
            itemPasso.findViewById<TextView>(R.id.txtNumeroPasso).text = (i + 1).toString()
            itemPasso.findViewById<TextView>(R.id.txtPasso).text = passos[i]
            layoutPassos.addView(itemPasso)
        }
    }

    fun abrirVideo() {
        val busca = Uri.encode("como fazer $nomeExercicio")
        abrirLink(this, "https://www.youtube.com/results?search_query=$busca")
    }

    // Marca como concluído no progresso de hoje (RF10.3) e avisa o Detalhe do Treino,
    // que atualiza a lista e o botão "Continuar treino" sem precisar ler de novo
    fun concluirExercicio() {
        val id = exercicioId ?: return

        ProgressoRepository().concluirExercicio(
            id,
            onSuccess = {},
            onError = { erro -> Log.e(Constantes.TAG_FIREBASE, "Erro ao concluir o exercício $id", erro) }
        )

        setResult(RESULT_OK, Intent().putExtra("exercicioConcluidoId", id))
        Toast.makeText(this, "Exercício concluído com sucesso!", Toast.LENGTH_SHORT).show()
        finish()
    }
}
