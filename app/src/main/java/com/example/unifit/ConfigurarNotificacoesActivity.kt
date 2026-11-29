package com.example.unifit

import android.app.TimePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.materialswitch.MaterialSwitch

// Tela "Configurar Notificações" (RF19.3 do PDF)
class ConfigurarNotificacoesActivity : TelaBase() {

    lateinit var btnVoltar: View
    lateinit var btnHorarioTreino: LinearLayout
    lateinit var txtHorarioTreino: TextView
    lateinit var switchLembreteTreino: MaterialSwitch
    lateinit var switchLembreteAula: MaterialSwitch
    lateinit var switchLembreteHidratacao: MaterialSwitch
    lateinit var switchAvisoConquistas: MaterialSwitch
    lateinit var switchAvisoFicha: MaterialSwitch
    lateinit var btnSalvarNotificacoes: MaterialButton

    var horaTreino = 7
    var minutoTreino = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_configurar_notificacoes)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        btnVoltar = findViewById(R.id.btnVoltar)
        btnHorarioTreino = findViewById(R.id.btnHorarioTreino)
        txtHorarioTreino = findViewById(R.id.txtHorarioTreino)
        switchLembreteTreino = findViewById(R.id.switchLembreteTreino)
        switchLembreteAula = findViewById(R.id.switchLembreteAula)
        switchLembreteHidratacao = findViewById(R.id.switchLembreteHidratacao)
        switchAvisoConquistas = findViewById(R.id.switchAvisoConquistas)
        switchAvisoFicha = findViewById(R.id.switchAvisoFicha)
        btnSalvarNotificacoes = findViewById(R.id.btnSalvarNotificacoes)

        btnVoltar.setOnClickListener { finish() }

        btnHorarioTreino.setOnClickListener {
            TimePickerDialog(this, { _, hora, minuto ->
                horaTreino = hora
                minutoTreino = minuto
                txtHorarioTreino.text = "%02d:%02d".format(hora, minuto)
            }, horaTreino, minutoTreino, true).show()
        }

        btnSalvarNotificacoes.setOnClickListener { salvarConfiguracoes() }
    }

    fun salvarConfiguracoes() {
        Toast.makeText(this, "Configurações de notificações salvas!", Toast.LENGTH_SHORT).show()
        finish()
    }
}