package com.example.unifit
import com.example.unifit.ui.notificacoes.NotificacoesActivity

import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.ScrollView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

// Tela "Mapa da Academia" (RF11), com o layout do export "Mapa acad att": planta com os locais
// numerados e a legenda logo abaixo. Busca pelo teclado ou pelo ícone de filtro (RF11.3);
// tocar num local da legenda abre o Detalhe do Espaço (RF11.4).
class MapaAcademiaActivity : TelaBase() {

    private lateinit var scrollContent: ScrollView
    private lateinit var tilSearch: TextInputLayout
    private lateinit var etSearch: TextInputEditText

    // id do item da legenda e textos usados na busca (nome e subtítulo)
    private val locais by lazy {
        listOf(
            R.id.itemMusculacao to listOf(R.string.mapa_loc_musculacao_title, R.string.mapa_loc_musculacao_sub),
            R.id.itemCardio to listOf(R.string.mapa_loc_cardio_title, R.string.mapa_loc_cardio_sub),
            R.id.itemSpinning to listOf(R.string.mapa_loc_spinning_title, R.string.mapa_loc_spinning_sub),
            R.id.itemFuncional to listOf(R.string.mapa_loc_funcional_title, R.string.mapa_loc_funcional_sub),
            R.id.itemAlongamento to listOf(R.string.mapa_loc_alongamento_title, R.string.mapa_loc_alongamento_sub)
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_mapa_academia)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        scrollContent = findViewById(R.id.scrollContent)
        tilSearch = findViewById(R.id.tilSearch)
        etSearch = findViewById(R.id.etSearch)

        setupListeners()
        handleIntentData()
        configurarMenuDesenhado(this, R.id.nav_mapa)
    }

    private fun handleIntentData() {
        val extraData = intent.getStringExtra("SEARCH_QUERY") ?: intent.getStringExtra("query")
        if (!extraData.isNullOrBlank()) {
            etSearch.setText(extraData)
            buscar()
        }
    }

    private fun setupListeners() {
        findViewById<View>(R.id.btnNotification).setOnClickListener {
            abrirTela(this, NotificacoesActivity::class.java) // RF06.4
        }

        // RF11.3: busca pelo botão "buscar" do teclado ou pelo ícone de filtro do campo
        etSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH || actionId == EditorInfo.IME_ACTION_DONE) {
                buscar()
                true
            } else false
        }
        tilSearch.setEndIconOnClickListener { buscar() }
        etSearch.doAfterTextChanged { tilSearch.error = null }

        // RF11.4: cada local da legenda abre o Detalhe do Espaço
        for ((idItem, _) in locais) {
            findViewById<View>(idItem).setOnClickListener {
                abrirTela(this, DetalheEspacoActivity::class.java)
            }
        }
    }

    // Procura pelo número do local, por parte do nome/subtítulo ou pelo nome de um aparelho
    // (sem diferenciar acentos)
    private fun buscar() {
        val termo = semAcento(etSearch.text?.toString()?.trim().orEmpty())
        if (termo.isEmpty()) {
            tilSearch.error = getString(R.string.error_empty_search)
            return
        }

        var indice = termo.toIntOrNull()?.let { it - 1 }?.takeIf { it in locais.indices }
            ?: locais.indexOfFirst { (_, textos) ->
                textos.any { semAcento(getString(it)).contains(termo) }
            }

        // RF11.3: "leg press", "supino"... acham o aparelho (listaAparelhos) e levam à área dele
        val aparelho = if (indice == -1) listaAparelhos.firstOrNull { semAcento(it.nome).contains(termo) } else null
        if (aparelho != null) indice = localDaArea(aparelho.area)

        // Área digitada pelo admin que não é um dos locais do mapa
        if (aparelho != null && indice == -1) {
            tilSearch.error = "${aparelho.nome} fica em: ${aparelho.area}"
            return
        }
        if (indice == -1) {
            tilSearch.error = "Nenhum local ou aparelho encontrado"
            return
        }
        tilSearch.error = null

        val (idItem, textos) = locais[indice]
        val item = findViewById<View>(idItem)
        val local = getString(textos[0])
        val nome = if (aparelho != null) "${aparelho.nome} ($local)" else local
        // Rola até o local na legenda e destaca o item por um instante
        scrollContent.post {
            scrollContent.smoothScrollTo(0, findViewById<View>(R.id.cardLegendaList).top + item.top)
            item.isPressed = true
            item.postDelayed({ item.isPressed = false }, 600)
        }
        Toast.makeText(this, getString(R.string.toast_location_selected, nome), Toast.LENGTH_SHORT).show()
    }

    // Local da legenda de uma área de aparelho: "Área de Musculação" contém o nome "Musculação";
    // "Sala de Ciclismo" aparece no subtítulo do Spinning. -1 = nenhum
    private fun localDaArea(area: String): Int {
        val areaSemAcento = semAcento(area)
        return locais.indexOfFirst { (_, textos) ->
            areaSemAcento.contains(semAcento(getString(textos[0]))) ||
                semAcento(getString(textos[1])).contains(areaSemAcento)
        }
    }
}
