package com.example.unifit.data

import android.util.Log
import com.example.unifit.util.Constantes
import com.example.unifit.util.Validacoes
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.firestore.SetOptions

// Login de verdade (Firebase Auth com e-mail e senha) e o perfil guardado em users/{uid}.
// Fichas, progresso, notificações e preferências continuam no usuário de demonstração "ana".
class SessaoRepository {

    // Dados de quem entrou. papelAdmin vem do campo papel = "admin", que só é definido
    // pelo console do Firebase (as regras não deixam o próprio usuário se dar esse papel)
    data class Perfil(
        val nome: String,
        val email: String,
        val matricula: String,
        val telefone: String = "",
        val curso: String = "", // vazio = sem curso cadastrado (ex.: aluno de fora da Unifor)
        val papelAdmin: Boolean = false
    ) {
        // RNF08: o Painel Admin exige e-mail da Unifor; com outro e-mail a conta entra como aluno
        val admin: Boolean
            get() = papelAdmin && Validacoes.emailUnifor(email)

        val adminSemEmailUnifor: Boolean
            get() = papelAdmin && !admin
    }

    // Sessão de verdade = usuário com e-mail. A sessão anônima da Splash não conta (RNF15)
    fun temSessaoAtiva(): Boolean = FirebaseHelper.auth.currentUser?.isAnonymous == false

    fun entrar(
        email: String,
        senha: String,
        onSuccess: (Perfil) -> Unit,
        onError: (Exception) -> Unit
    ) {
        FirebaseHelper.auth.signInWithEmailAndPassword(email, senha)
            .addOnSuccessListener { carregarPerfil(onSuccess) }
            .addOnFailureListener { erro -> onError(erro) }
    }

    // Lê users/{uid}. Se a leitura falhar, entra mesmo assim com os dados da conta
    // (nome e e-mail do Auth), para o login não depender do Firestore
    fun carregarPerfil(onSuccess: (Perfil) -> Unit) {
        val usuario = FirebaseHelper.auth.currentUser ?: return
        // Admin cadastrado de fábrica (Constantes.EMAILS_ADMIN) não precisa do campo papel
        val adminDeFabrica = usuario.email.orEmpty().lowercase() in Constantes.EMAILS_ADMIN
        val perfilDaConta = Perfil(
            nome = usuario.displayName.orEmpty(),
            email = usuario.email.orEmpty(),
            matricula = "",
            papelAdmin = adminDeFabrica
        )

        FirebaseHelper.db.collection(Constantes.COLECAO_USERS)
            .document(usuario.uid)
            .get()
            .addOnSuccessListener { documento ->
                // E-mail trocado pelo link de confirmação (RF19.1): atualiza a cópia do documento
                val emailDoDocumento = documento.getString("email")
                if (documento.exists() && perfilDaConta.email.isNotEmpty() &&
                    !perfilDaConta.email.equals(emailDoDocumento, ignoreCase = true)
                ) {
                    documento.reference.update("email", perfilDaConta.email)
                }
                onSuccess(
                    Perfil(
                        nome = documento.getString("nome") ?: perfilDaConta.nome,
                        // Vale o e-mail da conta (Auth): o do documento pode ser editado pelo próprio usuário
                        email = perfilDaConta.email.ifEmpty { emailDoDocumento.orEmpty() },
                        matricula = documento.getString("matricula").orEmpty(),
                        telefone = documento.getString("telefone").orEmpty(),
                        curso = documento.getString("curso").orEmpty(),
                        papelAdmin = adminDeFabrica ||
                            documento.getString(Constantes.CAMPO_PAPEL) == Constantes.PAPEL_ADMIN
                    )
                )
            }
            .addOnFailureListener { erro ->
                Log.e(Constantes.TAG_FIREBASE, "Erro ao ler o perfil ${usuario.uid}", erro)
                onSuccess(perfilDaConta)
            }
    }

    // RF05.1: o resultado é o mesmo exista a conta ou não (só falta de internet vira erro),
    // para não revelar quais e-mails têm conta
    fun enviarLinkRedefinicao(
        email: String,
        onEnviado: () -> Unit,
        onSemConexao: () -> Unit
    ) {
        FirebaseHelper.auth.sendPasswordResetEmail(email)
            .addOnSuccessListener { onEnviado() }
            .addOnFailureListener { erro ->
                if (erro is FirebaseNetworkException) {
                    onSemConexao()
                } else {
                    Log.w(Constantes.TAG_FIREBASE, "Redefinição de senha não enviada", erro)
                    onEnviado()
                }
            }
    }

    // RF19.1: nome e telefone em users/{uid}. O merge mantém o "papel" (as regras não deixam mudá-lo)
    fun salvarDadosPessoais(
        nome: String,
        telefone: String,
        onSuccess: () -> Unit,
        onError: (Exception) -> Unit
    ) {
        val usuario = FirebaseHelper.auth.currentUser
        if (usuario == null) {
            onError(IllegalStateException("Nenhuma sessão ativa"))
            return
        }
        FirebaseHelper.db.collection(Constantes.COLECAO_USERS)
            .document(usuario.uid)
            .set(mapOf("nome" to nome, "telefone" to telefone), SetOptions.merge())
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { erro -> onError(erro) }
    }

    // RF19.1: o Firebase manda um link de confirmação para o e-mail novo. O e-mail da conta só muda
    // quando o usuário toca no link (NovaSenhaActivity, mode=verifyAndChangeEmail)
    fun trocarEmail(
        novoEmail: String,
        onSuccess: () -> Unit,
        onError: (Exception) -> Unit
    ) {
        val usuario = FirebaseHelper.auth.currentUser
        if (usuario == null) {
            onError(IllegalStateException("Nenhuma sessão ativa"))
            return
        }
        usuario.verifyBeforeUpdateEmail(novoEmail)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { erro -> onError(erro) }
    }

    // RF05.3: confere o código do link de redefinição (oobCode) e devolve o e-mail da conta
    fun verificarCodigoRedefinicao(
        codigo: String,
        onSuccess: (String) -> Unit,
        onError: (Exception) -> Unit
    ) {
        FirebaseHelper.auth.verifyPasswordResetCode(codigo)
            .addOnSuccessListener { email -> onSuccess(email) }
            .addOnFailureListener { erro -> onError(erro) }
    }

    // RF05.3: grava a nova senha usando o código do link
    fun redefinirSenha(
        codigo: String,
        novaSenha: String,
        onSuccess: () -> Unit,
        onError: (Exception) -> Unit
    ) {
        FirebaseHelper.auth.confirmPasswordReset(codigo, novaSenha)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { erro -> onError(erro) }
    }

    // Outros links de e-mail do Firebase (confirmar e-mail, confirmar ou desfazer a troca de e-mail)
    fun aplicarCodigoDoLink(
        codigo: String,
        onSuccess: () -> Unit,
        onError: (Exception) -> Unit
    ) {
        FirebaseHelper.auth.applyActionCode(codigo)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { erro -> onError(erro) }
    }

    fun sair() {
        FirebaseHelper.auth.signOut()
    }
}
