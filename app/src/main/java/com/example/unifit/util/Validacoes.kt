package com.example.unifit.util

// Regras de validação usadas em mais de uma tela
object Validacoes {

    // E-mail institucional (RF04.1, RNF08): domínio .edu.br ou da Unifor (unifor.br, edu.unifor.br...)
    fun emailInstitucional(email: String): Boolean {
        val dominio = email.substringAfterLast('@', "").lowercase()
        return dominio.endsWith(".edu.br") || dominio == "unifor.br" || dominio.endsWith(".unifor.br")
    }
}
