package com.example.myapplication

import android.os.Bundle
import android.view.View
import android.widget.RadioGroup
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class GerenciarAulasActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_gerenciar_aulas)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        findViewById<View>(R.id.btnVoltar).setOnClickListener { finish() }

        findViewById<RadioGroup>(R.id.grupoPeriodo).setOnCheckedChangeListener { _, checkedId ->
            val period = when (checkedId) {
                R.id.filtroHoje -> "Hoje"
                R.id.filtroAmanha -> "Amanhã"
                R.id.filtroSemana -> "Esta semana"
                else -> return@setOnCheckedChangeListener
            }
            Toast.makeText(this, "Filtro selecionado: $period", Toast.LENGTH_SHORT).show()
        }

        findViewById<View>(R.id.cardSpinning).setOnClickListener { confirmReservation("Spinning") }
        findViewById<View>(R.id.cardYoga).setOnClickListener { confirmReservation("Yoga") }
        findViewById<View>(R.id.cardFuncional).setOnClickListener { confirmReservation("Funcional") }
    }

    private fun confirmReservation(className: String) {
        AlertDialog.Builder(this)
            .setTitle("Reservar $className?")
            .setMessage("Deseja solicitar uma vaga nesta aula?")
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Reservar") { _, _ ->
                Toast.makeText(
                    this,
                    "Solicitação de $className não será armazenada nesta versão.",
                    Toast.LENGTH_LONG
                ).show()
            }
            .show()
    }
}
