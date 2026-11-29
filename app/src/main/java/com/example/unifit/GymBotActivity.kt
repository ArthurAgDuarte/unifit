package com.example.unifit
import com.example.unifit.ui.notificacoes.NotificacoesActivity

import android.os.Bundle
import android.util.Log
import android.text.Editable
import android.text.TextWatcher
import android.util.Patterns
import android.view.Gravity
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class GymBotActivity : TelaBase() {

    private lateinit var inputLayoutMsg: TextInputLayout
    private lateinit var edtMsg: TextInputEditText
    private lateinit var btnSend: MaterialButton
    private lateinit var btnReserveClass: MaterialButton
    private lateinit var scrollViewChat: ScrollView
    private lateinit var dynamicMessagesContainer: LinearLayout

    private lateinit var suggestionButtons: List<MaterialButton>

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
    }

    private fun initViews() {
        inputLayoutMsg = findViewById(R.id.inputLayoutMsg)
        edtMsg = findViewById(R.id.edtMsg)
        btnSend = findViewById(R.id.btnSend)
        btnReserveClass = findViewById(R.id.btnReserveClass)
        scrollViewChat = findViewById(R.id.scrollViewChat)
        dynamicMessagesContainer = findViewById(R.id.dynamicMessagesContainer)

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

        // Card da aula de Spinning -> Aulas (RF18.3)
        findViewById<android.view.View>(R.id.cardClassItem).setOnClickListener { abrirAulaDeSpinning() }

        btnReserveClass.setOnClickListener { abrirAulaDeSpinning() } // RF18.3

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

    // Abre o Detalhe da Aula de Spinning de hoje (onde a reserva é confirmada)
    private fun abrirAulaDeSpinning() {
        val indice = listaAulas.indexOfFirst { it.categoria == "Spinning" && it.diaOffset == 0 }.coerceAtLeast(0)
        val intent = android.content.Intent(this, DetalheAulaActivity::class.java)
        intent.putExtra("indiceAula", indice)
        startActivity(intent)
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
            scrollToBottom()
            return
        }

        // RF18.4: pergunta à IA (Gemini) numa thread; o balão mostra "Pensando..." enquanto isso
        val botTextView = addBotBubble("Pensando... 🤖")
        scrollToBottom()
        Thread {
            val resposta = perguntarAoGemini(apiKey, userMessageText)
            runOnUiThread {
                if (isFinishing || isDestroyed) return@runOnUiThread
                // Sem internet ou erro da API: cai na resposta pronta
                botTextView.text = resposta ?: getBotResponse(userMessageText)
                scrollToBottom()
            }
        }.start()
    }

    // Chamada à API do Gemini (do export "GymBot IA"); devolve null se não houver resposta
    private fun perguntarAoGemini(apiKey: String, pergunta: String): String? {
        val instrucoes = "Você é o GymBot, assistente virtual do app UniFit, a academia da universidade. " +
            "Responda em português do Brasil, de forma curta e amigável, exclusivamente sobre treinos, " +
            "exercícios físicos, musculação, postura, hábitos de academia, aulas coletivas e uso do app. " +
            "Se perguntarem sobre outro tema, recuse educadamente informando que o foco é academia e fitness."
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
            lowerMsg.contains("treino") -> getString(R.string.response_treino)
            lowerMsg.contains("reservar") || lowerMsg.contains("aula") -> getString(R.string.response_reservar)
            lowerMsg.contains("spinning") || lowerMsg.contains("horário") || lowerMsg.contains("horario") -> getString(R.string.response_spinning)
            lowerMsg.contains("plano") -> getString(R.string.response_plano)
            lowerMsg.contains("personal") -> getString(R.string.response_personal)
            else -> getString(R.string.response_default)
        }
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