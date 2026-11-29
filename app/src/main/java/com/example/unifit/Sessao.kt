package com.example.unifit

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import com.example.unifit.data.SessaoRepository

// Depois do login (ou na Splash, com sessão ativa): guarda o perfil nas variáveis usadas
// pelas telas antigas (Perfil, Editar dados) e abre a tela inicial do papel (RNF17)
fun abrirTelaInicial(activity: AppCompatActivity, perfil: SessaoRepository.Perfil) {
    if (perfil.nome.isNotBlank()) nomeUsuario = perfil.nome
    if (perfil.email.isNotBlank()) emailUsuario = perfil.email
    if (perfil.matricula.isNotBlank()) matriculaUsuario = perfil.matricula

    val intent = if (perfil.admin) {
        Intent(activity, DashboardAdmActivity::class.java).putExtra("USER_NAME", perfil.nome)
    } else {
        Intent(activity, HomeActivity::class.java)
    }
    // Mesmo padrão de abrirTelaLimpandoHistorico: voltar não retorna ao login
    activity.startActivity(intent)
    activity.finishAffinity()
}
