package com.example.unifit
import com.example.unifit.ui.notificacoes.NotificacoesActivity

import android.os.Bundle
import android.util.Log
import android.text.Editable
import android.text.TextWatcher
import android.util.Patterns
import android.view.Gravity
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.unifit.data.FichaRepository
import com.example.unifit.model.Ficha
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.time.LocalDate
import java.time.LocalTime

// Gym Bot (RF18): respostas do Gemini (com GEMINI_API_KEY) ou prontas, por palavra-chave.
// Perguntas sobre aulas ou reservas ganham um card da próxima aula com vagas (RF18.3).
class GymBotActivity : TelaBase() {

    private lateinit var inputLayoutMsg: TextInputLayout
    private lateinit var edtMsg: TextInputEditText
    private lateinit var btnSend: MaterialButton
    private lateinit var scrollViewChat: ScrollView
    private lateinit var dynamicMessagesContainer: LinearLayout

    private lateinit var suggestionButtons: List<MaterialButton>

    // Ficha de hoje (a mesma de Meus Treinos), usada na resposta sobre o treino
    private val fichaRepository = FichaRepository()
    private var fichaDeHoje: Ficha? = null
    private var fichaCarregada = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_gym_bot)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        initViews()
        handleIntentExtra()
        setupListeners()
        carregarFichaDeHoje()
    }

    private fun carregarFichaDeHoje() {
        fichaRepository.buscarFichasDoDia(
            LocalDate.now().dayOfWeek.value, // 1 = segunda ... 7 = domingo
            onSuccess = { fichas ->
                fichaDeHoje = fichas.firstOrNull()
                fichaCarregada = true
            },
            onError = { erro -> Log.e(TAG_GYMBOT, "Erro ao ler a ficha de hoje", erro) }
        )
    }

    private fun initViews() {
        inputLayoutMsg = findViewById(R.id.inputLayoutMsg)
        edtMsg = findViewById(R.id.edtMsg)
        btnSend = findViewById(R.id.btnSend)
        scrollViewChat = findViewById(R.id.scrollViewChat)
        dynamicMessagesContainer = findViewById(R.id.dynamicMessagesContainer)

        // Saudação com o primeiro nome de quem está logado (o nome fica só na tela, não vai para o Gemini)
        val primeiroNome = nomeUsuario.trim().substringBefore(' ')
        findViewById<TextView>(R.id.txtBotMsg1).text =
            if (primeiroNome.isBlank()) getString(R.string.bot_msg_1_sem_nome)
            else getString(R.string.bot_msg_1, primeiroNome)

        suggestionButtons = listOf(
            findViewById(R.id.btnSuggestion1),
            findViewById(R.id.btnSuggestion2),
            findViewById(R.id.btnSuggestion3),
            findViewById(R.id.btnSuggestion4),
            findViewById(R.id.btnSuggestion5)
        )
    }

    private fun handleIntentExtra() {
        val extraText = intent.getStringExtra("USER_EMAIL")
            ?: intent.getStringExtra("EXTRA_EMAIL")
            ?: intent.getStringExtra("EXTRA_MESSAGE")
            ?: intent.getStringExtra("EXTRA_QUERY")

        if (!extraText.isNullOrEmpty()) {
            edtMsg.setText(extraText)
        }
    }

    private fun setupListeners() {
        findViewById<android.view.View>(R.id.btnVoltar).setOnClickListener { finish() }

        btnSend.setOnClickListener {
            val text = edtMsg.text?.toString()?.trim().orEmpty()
            if (validateInput(text)) {
                sendUserMessage(text)
                edtMsg.text?.clear()
            }
        }

        findViewById<android.view.View>(R.id.btnNotification).setOnClickListener {
            abrirTela(this, NotificacoesActivity::class.java) // RF06.4
        }

        suggestionButtons.forEach { button ->
            button.setOnClickListener {
                val questionText = button.text.toString()
                sendUserMessage(questionText)
            }
        }

        edtMsg.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                inputLayoutMsg.error = null
                inputLayoutMsg.isErrorEnabled = false
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    // Abre o Detalhe da Aula, onde a reserva é confirmada (RF18.3)
    private fun abrirAula(indice: Int) {
        val intent = android.content.Intent(this, DetalheAulaActivity::class.java)
        intent.putExtra("indiceAula", indice)
        startActivity(intent)
    }

    // A aula ainda vai acontecer: dias seguintes ou hoje a partir de agora ("HH:mm" compara como texto)
    private fun aindaVaiAcontecer(aula: Aula): Boolean {
        val agora = LocalTime.now()
        return aula.diaOffset > 0 || aula.horario >= "%02d:%02d".format(agora.hour, agora.minute)
    }

    // Pergunta sobre aulas ou reservas: cita "aula", "reserva" ou o nome de uma modalidade
    private fun falaDeAulas(mensagem: String): Boolean {
        val texto = semAcento(mensagem)
        return texto.contains("aula") || texto.contains("reserv") ||
            categoriasAulas.drop(1).any { texto.contains(semAcento(it)) }
    }

    // Posição em listaAulas da próxima aula com vagas (e ainda não reservada);
    // se a pergunta cita uma modalidade, só dela. -1 = nenhuma
    private fun proximaAulaComVagas(mensagem: String): Int {
        val texto = semAcento(mensagem)
        val categoria = categoriasAulas.drop(1).firstOrNull { texto.contains(semAcento(it)) }
        return listaAulas.withIndex()
            .filter { (_, aula) ->
                !aula.lotada() && !aula.reservada && aindaVaiAcontecer(aula) &&
                    (categoria == null || aula.categoria == categoria)
            }
            .minWithOrNull(compareBy({ it.value.diaOffset }, { it.value.horario }))
            ?.index ?: -1
    }

    // RF18.3: card da aula com o botão "Reservar aula", logo abaixo da resposta do bot
    private fun adicionarCardDeAula(mensagem: String) {
        if (!falaDeAulas(mensagem)) return
        val indice = proximaAulaComVagas(mensagem)
        if (indice < 0) return
        val aula = listaAulas[indice]

        val card = layoutInflater.inflate(R.layout.item_aula_gymbot, dynamicMessagesContainer, false)
        card.findViewById<ImageView>(R.id.imgAulaBot).setImageResource(aula.icone)
        card.findViewById<TextView>(R.id.txtAulaBotNome).text = aula.nome
        val vagas = if (aula.vagasRestantes() == 1) "1 vaga" else "${aula.vagasRestantes()} vagas"
        card.findViewById<TextView>(R.id.txtAulaBotInfo).text =
            "${nomeDoDia(aula.diaOffset)}, ${aula.horario} • ${aula.local} • $vagas"
        card.findViewById<android.view.View>(R.id.cardAulaBot).setOnClickListener { abrirAula(indice) }
        card.findViewById<android.view.View>(R.id.btnReservarAulaBot).setOnClickListener { abrirAula(indice) }
        dynamicMessagesContainer.addView(card)
    }

    private fun validateInput(input: String): Boolean {
        if (input.isEmpty()) {
            inputLayoutMsg.isErrorEnabled = true
            inputLayoutMsg.error = getString(R.string.error_empty_input)
            return false
        }

        if (input.contains("@") && !Patterns.EMAIL_ADDRESS.matcher(input).matches()) {
            inputLayoutMsg.isErrorEnabled = true
            inputLayoutMsg.error = getString(R.string.error_invalid_email_gymbot)
            return false
        }

        inputLayoutMsg.error = null
        inputLayoutMsg.isErrorEnabled = false
        return true
    }

    private fun sendUserMessage(userMessageText: String) {
        addUserBubble(userMessageText)

        val apiKey = BuildConfig.GEMINI_API_KEY.trim()
        if (apiKey.isEmpty()) {
            // Sem chave do Gemini: respostas prontas por palavra-chave
            addBotBubble(getBotResponse(userMessageText))
            adicionarCardDeAula(userMessageText)
            scrollToBottom()
            return
        }

        // RF18.4: pergunta à IA (Gemini) numa thread; o balão mostra "Pensando..." enquanto isso.
        // Os dados do app são montados aqui (thread principal) e vão junto com a pergunta.
        val botTextView = addBotBubble("Pensando... 🤖")
        scrollToBottom()
        val contexto = dadosDoApp()
        Thread {
            val resposta = perguntarAoGemini(apiKey, userMessageText, contexto)
            runOnUiThread {
                if (isFinishing || isDestroyed) return@runOnUiThread
                // Sem internet ou erro da API: cai na resposta pronta
                botTextView.text = resposta ?: getBotResponse(userMessageText)
                adicionarCardDeAula(userMessageText)
                scrollToBottom()
            }
        }.start()
    }

    // Dados reais do app para a IA não inventar treino, sala ou horário.
    // Só a ficha do dia e a grade de aulas: nada de nome, e-mail, peso ou indicadores de saúde do aluno
    private fun dadosDoApp(): String {
        val ficha = fichaDeHoje
        val treino = when {
            ficha != null -> "${ficha.nome} (${ficha.exercicios.size} exercícios, cerca de ${ficha.duracaoMin} min)"
            fichaCarregada -> "nenhuma ficha hoje (dia de descanso)"
            else -> "não carregado (diga para ver na aba Treinos)"
        }
        val aulas = listaAulas.filter { aindaVaiAcontecer(it) }.joinToString("; ") { aula ->
            val vagas = if (aula.lotada()) "lotada" else "${aula.vagasRestantes()} vagas"
            "${aula.nome}: ${nomeDoDia(aula.diaOffset)} às ${aula.horario}, ${aula.local}, ${aula.professor}, $vagas"
        }
        return "Dados do app (use só estes, não invente horários nem salas): treino de hoje do aluno: $treino. " +
            "Próximas aulas coletivas: $aulas. As reservas são feitas na aba Aulas. " +
            "Planos e pagamentos só na recepção da academia. O app não tem chat com professores: " +
            "para falar com um personal, o aluno deve procurar um instrutor na academia."
    }

    // Chamada à API do Gemini (do export "GymBot IA"); devolve null se não houver resposta
    private fun perguntarAoGemini(apiKey: String, pergunta: String, dadosDoApp: String): String? {
        val instrucoes = "Você é o GymBot, assistente virtual do app UniFit, a academia da universidade. " +
            "Responda em português do Brasil, de forma curta e amigável, exclusivamente sobre treinos, " +
            "exercícios físicos, musculação, postura, hábitos de academia, aulas coletivas e uso do app. " +
            "Se perguntarem sobre outro tema, recuse educadamente informando que o foco é academia e fitness. " +
            dadosDoApp
        val corpo = JSONObject().apply {
            put("systemInstruction", JSONObject().put("parts", JSONArray().put(JSONObject().put("text", instrucoes))))
            put("contents", JSONArray().put(JSONObject().put("parts", JSONArray().put(JSONObject().put("text", pergunta)))))
        }.toString()

        for ((indice, modelo) in MODELOS_GEMINI.withIndex()) {
            var conexao: HttpURLConnection? = null
            try {
                val url = URL("https://generativelanguage.googleapis.com/v1beta/models/$modelo:generateContent")
                conexao = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                    setRequestProperty("x-goog-api-key", apiKey) // no cabeçalho, não na URL
                    doOutput = true
                    connectTimeout = 15000
                    readTimeout = 20000
                }
                conexao.outputStream.use { it.write(corpo.toByteArray(Charsets.UTF_8)) }

                val codigo = conexao.responseCode
                val stream = if (codigo in 200..299) conexao.inputStream else conexao.errorStream
                val texto = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
                if (codigo in 200..299) {
                    val resposta = JSONObject(texto).optJSONArray("candidates")
                        ?.optJSONObject(0)?.optJSONObject("content")
                        ?.optJSONArray("parts")?.optJSONObject(0)?.optString("text")
                    if (!resposta.isNullOrBlank()) return resposta.trim()
                    Log.w(TAG_GYMBOT, "[$modelo] HTTP $codigo sem texto na resposta")
                } else {
                    Log.w(TAG_GYMBOT, "[$modelo] HTTP $codigo: ${texto.take(180)}")
                    // Servidor ocupado: espera um pouco antes de tentar o próximo modelo
                    if (codigo == 503 && indice < MODELOS_GEMINI.lastIndex) Thread.sleep(1200)
                }
            } catch (e: Exception) {
                Log.w(TAG_GYMBOT, "[$modelo] falha na chamada", e)
            } finally {
                conexao?.disconnect()
            }
        }
        return null
    }

    private fun getBotResponse(message: String): String {
        val lowerMsg = message.lowercase()
        return when {
            lowerMsg.contains("treino") -> respostaTreino()
            lowerMsg.contains("reservar") || lowerMsg.contains("aula") -> getString(R.string.response_reservar)
            lowerMsg.contains("spinning") || lowerMsg.contains("horário") || lowerMsg.contains("horario") -> respostaSpinning()
            lowerMsg.contains("plano") -> getString(R.string.response_plano)
            lowerMsg.contains("personal") -> getString(R.string.response_personal)
            else -> getString(R.string.response_default)
        }
    }

    // O treino de hoje é a ficha do dia (FichaRepository), não um texto fixo
    private fun respostaTreino(): String {
        if (!fichaCarregada) return getString(R.string.response_treino_indisponivel)
        val ficha = fichaDeHoje ?: return getString(R.string.response_treino_descanso)
        return getString(R.string.response_treino, ficha.nome, ficha.exercicios.size, ficha.duracaoMin)
    }

    // Dias, horários e sala do Spinning vêm da grade de aulas (listaAulas)
    private fun respostaSpinning(): String {
        val aulas = listaAulas
            .filter { it.categoria == "Spinning" && aindaVaiAcontecer(it) }
            .sortedWith(compareBy({ it.diaOffset }, { it.horario }))
        if (aulas.isEmpty()) return getString(R.string.response_spinning_vazio)
        val linhas = aulas.joinToString("\n") { "• ${nomeDoDia(it.diaOffset)}, ${it.horario} • ${it.local}" }
        return getString(R.string.response_spinning, linhas)
    }

    private fun addUserBubble(message: String) {
        val userTextView = TextView(this).apply {
            text = message
            setTextColor(ContextCompat.getColor(context, R.color.white))
            textSize = 15f
            setBackgroundResource(R.drawable.bg_user_bubble)
            setPadding(dpToPx(14), dpToPx(14), dpToPx(14), dpToPx(14))
        }

        // RF18: balão com a largura do texto, usuário à direita
        val params = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            topMargin = dpToPx(12)
            gravity = Gravity.END
        }

        dynamicMessagesContainer.addView(userTextView, params)
    }

    private fun addBotBubble(message: String): TextView {
        val botTextView = TextView(this).apply {
            text = message
            setTextColor(ContextCompat.getColor(context, R.color.text_primary_gymbot))
            textSize = 15f
            setLineSpacing(dpToPx(3).toFloat(), 1.0f)
            setBackgroundResource(R.drawable.bg_bot_bubble)
            setPadding(dpToPx(16), dpToPx(16), dpToPx(16), dpToPx(16))
        }

        // RF18: balão com a largura do texto, bot à esquerda
        val params = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            topMargin = dpToPx(12)
            gravity = Gravity.START
        }

        dynamicMessagesContainer.addView(botTextView, params)
        return botTextView
    }

    private fun scrollToBottom() {
        scrollViewChat.post {
            scrollViewChat.fullScroll(ScrollView.FOCUS_DOWN)
        }
    }

    private fun dpToPx(dp: Int): Int {
        return (dp * resources.displayMetrics.density).toInt()
    }

    companion object {
        private const val TAG_GYMBOT = "GymBot"
        // Modelos do export "GymBot IA", em ordem de tentativa
        private val MODELOS_GEMINI = listOf("gemini-3.8-flash", "gemini-3.5-flash-lite")
    }
}