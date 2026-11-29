package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class HomeActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_home)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.home_root)) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        val greetingId = resources.getIdentifier("tvHomeGreeting", "id", packageName)
        if (greetingId != 0) {
            findViewById<android.widget.TextView>(greetingId).text = "Olá, Aluno 👋"
        }

        findViewById<View>(R.id.continuarTreino).setOnClickListener {
            showPendingScreen("Detalhe do Treino")
        }
        findViewById<View>(R.id.verTodasReservas).setOnClickListener {
            open(ReservasActivity::class.java)
        }

        findViewById<View>(R.id.navInicio).setOnClickListener { /* Já está na página inicial. */ }
        findViewById<View>(R.id.navTreinos).setOnClickListener {
            showPendingScreen("Meus Treinos")
        }
        findViewById<View>(R.id.navAulas).setOnClickListener {
            open(GerenciarAulasActivity::class.java)
        }
        findViewById<View>(R.id.navMapa).setOnClickListener {
            showPendingScreen("Mapa da Academia")
        }
        findViewById<View>(R.id.navPerfil).setOnClickListener {
            open(PerfilActivity::class.java)
        }
    }

    private fun open(activity: Class<*>) {
        startActivity(Intent(this, activity))
    }

    private fun showPendingScreen(screenName: String) {
        Toast.makeText(
            this,
            "$screenName ainda precisa ser integrado ao projeto pela equipe.",
            Toast.LENGTH_LONG
        ).show()
    }
}
