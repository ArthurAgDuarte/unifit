package com.example.unifit

import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.unifit.util.PreferenciasLocais
import com.google.android.material.materialswitch.MaterialSwitch

// Tela "Configurar Notificações" (RF19.3), aberta pelo item "Notificações" do Perfil.
// Cada switch liga/desliga um tipo de notificação; as escolhas ficam salvas no aparelho.
// O "Lembrete de treino" é o mesmo switch "Lembretes de treino" do Perfil (lembretesAtivos).
class ConfigurarNotificacoesActivity : TelaBase() {

    // id da linha, id do switch e chave salva em PreferenciasLocais
    private val opcoes = listOf(
        Triple(R.id.opcaoLembreteAula, R.id.switchLembreteAula, PreferenciasLocais.NOTIF_LEMBRETE_AULA),
        Triple(R.id.opcaoLembreteHidratacao, R.id.switchLembreteHidratacao, PreferenciasLocais.NOTIF_HIDRATACAO),
        Triple(R.id.opcaoConquistas, R.id.switchConquistas, PreferenciasLocais.NOTIF_CONQUISTAS),
        Triple(R.id.opcaoFichaAtualizada, R.id.switchFichaAtualizada, PreferenciasLocais.NOTIF_FICHA_ATUALIZADA)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_configurar_notificacoes)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        findViewById<View>(R.id.btnVoltar).setOnClickListener { finish() }

        // Lembrete de treino: compartilhado com o switch do Perfil
        val switchTreino = findViewById<MaterialSwitch>(R.id.switchLembreteTreino)
        switchTreino.isChecked = lembretesAtivos
        switchTreino.setOnCheckedChangeListener { _, ligado -> lembretesAtivos = ligado }
        findViewById<View>(R.id.opcaoLembreteTreino).setOnClickListener { switchTreino.toggle() }

        for ((idLinha, idSwitch, chave) in opcoes) {
            val switch = findViewById<MaterialSwitch>(idSwitch)
            switch.isChecked = PreferenciasLocais.notificacaoAtiva(this, chave)
            switch.setOnCheckedChangeListener { _, ligado ->
                PreferenciasLocais.salvarNotificacao(this, chave, ligado)
            }
            // Tocar na linha toda também liga/desliga
            findViewById<View>(idLinha).setOnClickListener { switch.toggle() }
        }
    }
}
