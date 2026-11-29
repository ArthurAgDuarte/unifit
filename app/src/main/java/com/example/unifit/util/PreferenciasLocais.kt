package com.example.unifit.util

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import com.example.unifit.model.Preferencias

// Cópia local (SharedPreferences) do que precisa ser lido rápido ao abrir o app:
// a flag do onboarding e as opções de acessibilidade.
// Usa o mesmo arquivo e as mesmas chaves da TelaBase, para as telas antigas enxergarem os valores.
object PreferenciasLocais {

    private const val ARQUIVO = "unifit"
    private const val CHAVE_ONBOARDING_VISTO = "onboarding_visto"
    private const val CHAVE_VLIBRAS = "vlibras"
    private const val CHAVE_FONTE_MAIOR = "fonte_maior"
    private const val CHAVE_ALTO_CONTRASTE = "alto_contraste"

    private fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(ARQUIVO, Context.MODE_PRIVATE)

    fun onboardingVisto(context: Context): Boolean =
        prefs(context).getBoolean(CHAVE_ONBOARDING_VISTO, false)

    fun marcarOnboardingVisto(context: Context) {
        prefs(context).edit { putBoolean(CHAVE_ONBOARDING_VISTO, true) }
    }

    fun lerAcessibilidade(context: Context): Preferencias {
        val p = prefs(context)
        return Preferencias(
            fonteMaior = p.getBoolean(CHAVE_FONTE_MAIOR, false),
            altoContraste = p.getBoolean(CHAVE_ALTO_CONTRASTE, false),
            vlibras = p.getBoolean(CHAVE_VLIBRAS, false)
        )
    }

    // Tipos de notificação da tela Configurar Notificações (RF19.3); todos ligados por padrão
    const val NOTIF_LEMBRETE_AULA = "notif_lembrete_aula"
    const val NOTIF_HIDRATACAO = "notif_hidratacao"
    const val NOTIF_CONQUISTAS = "notif_conquistas"
    const val NOTIF_FICHA_ATUALIZADA = "notif_ficha_atualizada"

    fun notificacaoAtiva(context: Context, chave: String): Boolean =
        prefs(context).getBoolean(chave, true)

    fun salvarNotificacao(context: Context, chave: String, ativa: Boolean) {
        prefs(context).edit { putBoolean(chave, ativa) }
    }

    // Horário do lembrete de treino do dia (padrão 07:00): par (hora, minuto)
    private const val CHAVE_HORA_TREINO = "notif_hora_treino"
    private const val CHAVE_MINUTO_TREINO = "notif_minuto_treino"

    fun horarioLembreteTreino(context: Context): Pair<Int, Int> {
        val p = prefs(context)
        return p.getInt(CHAVE_HORA_TREINO, 7) to p.getInt(CHAVE_MINUTO_TREINO, 0)
    }

    fun salvarHorarioLembreteTreino(context: Context, hora: Int, minuto: Int) {
        prefs(context).edit {
            putInt(CHAVE_HORA_TREINO, hora)
            putInt(CHAVE_MINUTO_TREINO, minuto)
        }
    }

    fun salvarAcessibilidade(context: Context, preferencias: Preferencias) {
        prefs(context).edit {
            putBoolean(CHAVE_FONTE_MAIOR, preferencias.fonteMaior)
            putBoolean(CHAVE_ALTO_CONTRASTE, preferencias.altoContraste)
            putBoolean(CHAVE_VLIBRAS, preferencias.vlibras)
        }
    }
}
