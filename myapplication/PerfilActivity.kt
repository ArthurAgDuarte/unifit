package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class PerfilActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_perfil)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        findViewById<View>(R.id.cardEditar).setOnClickListener {
            startActivity(Intent(this, EditarDadosActivity::class.java))
        }
        findViewById<View>(R.id.cardAcessibilidade).setOnClickListener {
            showPendingScreen("Acessibilidade")
        }
        findViewById<View>(R.id.cardNotificacoes).setOnClickListener {
            showPendingScreen("Notificações")
        }
        findViewById<View>(R.id.cardAjuda).setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Ajuda")
                .setMessage("Entre em contato com a equipe UniFit para obter suporte.")
                .setPositiveButton("OK", null)
                .show()
        }
        findViewById<View>(R.id.cardSair).setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Sair da conta?")
                .setMessage("Você precisará entrar novamente para acessar o UniFit.")
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Sair") { _, _ ->
                    val intent = Intent(this, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    }
                    startActivity(intent)
                }
                .show()
        }
    }

    private fun showPendingScreen(screenName: String) {
        Toast.makeText(
            this,
            "A tela $screenName será conectada quando a equipe integrar essa Activity.",
            Toast.LENGTH_LONG
        ).show()
    }
}
