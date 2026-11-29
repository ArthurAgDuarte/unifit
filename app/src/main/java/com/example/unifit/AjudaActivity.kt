package com.example.unifit

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

// Tela "Ajuda e Suporte" (RF19.4 do PDF)
class AjudaActivity : TelaBase() {

    lateinit var btnVoltar: View
    lateinit var etBusca: TextInputEditText

    lateinit var layoutFaq1: LinearLayout
    lateinit var txtPergunta1: TextView
    lateinit var imgArrow1: ImageView
    lateinit var txtResposta1: TextView

    lateinit var layoutFaq2: LinearLayout
    lateinit var txtPergunta2: TextView
    lateinit var imgArrow2: ImageView
    lateinit var txtResposta2: TextView

    lateinit var layoutFaq3: LinearLayout
    lateinit var txtPergunta3: TextView
    lateinit var imgArrow3: ImageView
    lateinit var txtResposta3: TextView

    lateinit var layoutFaq4: LinearLayout
    lateinit var txtPergunta4: TextView
    lateinit var imgArrow4: ImageView
    lateinit var txtResposta4: TextView

    lateinit var btnFalarGymBot: MaterialButton
    lateinit var btnContatoAcademia: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_ajuda)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        btnVoltar = findViewById(R.id.btnVoltar)
        etBusca = findViewById(R.id.etBusca)

        layoutFaq1 = findViewById(R.id.layoutFaq1)
        txtPergunta1 = findViewById(R.id.txtPergunta1)
        imgArrow1 = findViewById(R.id.imgArrow1)
        txtResposta1 = findViewById(R.id.txtResposta1)

        layoutFaq2 = findViewById(R.id.layoutFaq2)
        txtPergunta2 = findViewById(R.id.txtPergunta2)
        imgArrow2 = findViewById(R.id.imgArrow2)
        txtResposta2 = findViewById(R.id.txtResposta2)

        layoutFaq3 = findViewById(R.id.layoutFaq3)
        txtPergunta3 = findViewById(R.id.txtPergunta3)
        imgArrow3 = findViewById(R.id.imgArrow3)
        txtResposta3 = findViewById(R.id.txtResposta3)

        layoutFaq4 = findViewById(R.id.layoutFaq4)
        txtPergunta4 = findViewById(R.id.txtPergunta4)
        imgArrow4 = findViewById(R.id.imgArrow4)
        txtResposta4 = findViewById(R.id.txtResposta4)

        btnFalarGymBot = findViewById(R.id.btnFalarGymBot)
        btnContatoAcademia = findViewById(R.id.btnContatoAcademia)

        btnVoltar.setOnClickListener { finish() }

        // Accordion de perguntas frequentes
        layoutFaq1.setOnClickListener { toggleFaq(txtPergunta1, imgArrow1, txtResposta1) }
        layoutFaq2.setOnClickListener { toggleFaq(txtPergunta2, imgArrow2, txtResposta2) }
        layoutFaq3.setOnClickListener { toggleFaq(txtPergunta3, imgArrow3, txtResposta3) }
        layoutFaq4.setOnClickListener { toggleFaq(txtPergunta4, imgArrow4, txtResposta4) }

        // Busca em tempo real por dúvidas
        etBusca.doAfterTextChanged { texto ->
            filtrarDuvidas(texto.toString().trim())
        }

        // Falar com o Gym Bot (RF18, RF19.4)
        btnFalarGymBot.setOnClickListener {
            abrirTela(this, GymBotActivity::class.java)
        }

        // Contato da academia
        btnContatoAcademia.setOnClickListener {
            try {
                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:08534773000"))
                startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(this, "Recepção UniFit: (85) 3477-3000", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun toggleFaq(txtPergunta: TextView, imgArrow: ImageView, txtResposta: TextView) {
        val estaVisivel = txtResposta.visibility == View.VISIBLE
        if (estaVisivel) {
            txtResposta.visibility = View.GONE
            txtPergunta.setTextColor(getColor(R.color.texto_principal))
            imgArrow.setImageResource(R.drawable.ic_chevron_down)
        } else {
            txtResposta.visibility = View.VISIBLE
            txtPergunta.setTextColor(getColor(R.color.azul_unifit))
            imgArrow.setImageResource(R.drawable.ic_chevron_up)
        }
    }

    private fun filtrarDuvidas(busca: String) {
        val faqs = listOf(
            Triple(layoutFaq1, txtPergunta1, txtResposta1),
            Triple(layoutFaq2, txtPergunta2, txtResposta2),
            Triple(layoutFaq3, txtPergunta3, txtResposta3),
            Triple(layoutFaq4, txtPergunta4, txtResposta4)
        )

        for ((layout, pergunta, resposta) in faqs) {
            val textoCompleto = "${pergunta.text} ${resposta.text}"
            val combina = busca.isEmpty() || textoCompleto.contains(busca, ignoreCase = true)
            layout.visibility = if (combina) View.VISIBLE else View.GONE
        }
    }
}