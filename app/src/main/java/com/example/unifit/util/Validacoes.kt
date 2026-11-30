package com.example.unifit.util

import android.util.Patterns

// Regras de validação usadas em mais de uma tela
object Validacoes {

    // RNF08: alunos podem usar qualquer e-mail válido (a academia atende gente de fora da Unifor)
    fun emailValido(email: String): Boolean = Patterns.EMAIL_ADDRESS.matcher(email).matches()

    // RNF08: administradores e professores precisam de e-mail da Unifor
    // (domínio unifor.br ou um subdomínio, como edu.unifor.br)
    fun emailUnifor(email: String): Boolean {
        val dominio = email.substringAfterLast('@', "").lowercase()
        return emailValido(email) && (dominio == "unifor.br" || dominio.endsWith(".unifor.br"))
    }
}
