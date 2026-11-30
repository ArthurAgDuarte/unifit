package com.example.unifit

import android.content.Intent
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.unifit.data.SessaoRepository

// Depois do login (ou na Splash, com sessão ativa): guarda o perfil nas variáveis usadas
// pelas telas antigas (Perfil, Editar dados) e abre a tela inicial do papel (RNF17)
fun abrirTelaInicial(activity: AppCompatActivity, perfil: SessaoRepository.Perfil) {
    nomeUsuario = perfil.nome
    emailUsuario = perfil.email
    matriculaUsuario = perfil.matricula
    telefoneUsuario = perfil.telefone
    cursoUsuario = perfil.curso
    papelAdminUsuario = perfil.papelAdmin

    // RNF08: papel admin com e-mail de fora da Unifor entra como aluno
    if (perfil.adminSemEmailUnifor) {
        Toast.makeText(
            activity.applicationContext, // a tela atual fecha logo em seguida
            "O Painel Admin exige e-mail da Unifor (unifor.br). Você entrou como aluno.",
            Toast.LENGTH_LONG
        ).show()
    }

    val intent = if (perfil.admin) {
        Intent(activity, DashboardAdmActivity::class.java).putExtra("USER_NAME", perfil.nome)
    } else {
        Intent(activity, HomeActivity::class.java)
    }
    // Mesmo padrão de abrirTelaLimpandoHistorico: voltar não retorna ao login
    activity.startActivity(intent)
    activity.finishAffinity()
}

// Sair da conta (Perfil e Painel Admin, RF19.5): encerra a sessão, limpa os dados e volta ao Login
fun sairDaConta(activity: AppCompatActivity) {
    SessaoRepository().sair()
    limparDadosDoUsuario()
    abrirTelaLimpandoHistorico(activity, LoginActivity::class.java)
}
