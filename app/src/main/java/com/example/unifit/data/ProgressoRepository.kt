package com.example.unifit.data

import com.example.unifit.model.Progresso
import com.example.unifit.util.Constantes
import com.example.unifit.util.Datas
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.SetOptions

// Progresso do treino do dia (users/ana/progresso/{yyyy-MM-dd})
class ProgressoRepository {

    private fun documentoDeHoje(): DocumentReference =
        FirebaseHelper.usuarioDemo
            .collection(Constantes.COLECAO_PROGRESSO)
            .document(Datas.idDeHoje())

    // Devolve null se ainda não houve treino hoje
    fun buscarProgressoDeHoje(
        onSuccess: (Progresso?) -> Unit,
        onError: (Exception) -> Unit
    ) {
        documentoDeHoje()
            .get()
            .addOnSuccessListener { documento -> onSuccess(documento.toObject(Progresso::class.java)) }
            .addOnFailureListener { erro -> onError(erro) }
    }

    // Todos os dias com progresso (users/ana/progresso), para os números do Perfil (RF19)
    fun buscarTodosOsDias(
        onSuccess: (List<Progresso>) -> Unit,
        onError: (Exception) -> Unit
    ) {
        FirebaseHelper.usuarioDemo
            .collection(Constantes.COLECAO_PROGRESSO)
            .get()
            .addOnSuccessListener { resultado -> onSuccess(resultado.toObjects(Progresso::class.java)) }
            .addOnFailureListener { erro -> onError(erro) }
    }

    // Cria ou atualiza o progresso de hoje com a ficha e o horário de início.
    // O merge mantém a lista exerciciosConcluidos que já existir.
    fun iniciarTreino(
        fichaId: String,
        onSuccess: () -> Unit,
        onError: (Exception) -> Unit
    ) {
        val dados = mapOf(
            Constantes.CAMPO_FICHA_ID to fichaId,
            Constantes.CAMPO_INICIADO_EM to FieldValue.serverTimestamp()
        )
        documentoDeHoje()
            .set(dados, SetOptions.merge())
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { erro -> onError(erro) }
    }

    // RF10.3: adiciona o exercício à lista exerciciosConcluidos do progresso de hoje e grava a ficha.
    // Sem o fichaId, concluir pela lista (sem "Iniciar treino") não contava no card da Home.
    // O merge cria o documento do dia se ainda não existir.
    fun concluirExercicio(
        fichaId: String,
        exercicioId: String,
        onSuccess: () -> Unit,
        onError: (Exception) -> Unit
    ) {
        val dados = mapOf(
            Constantes.CAMPO_FICHA_ID to fichaId,
            Constantes.CAMPO_EXERCICIOS_CONCLUIDOS to FieldValue.arrayUnion(exercicioId)
        )
        documentoDeHoje()
            .set(dados, SetOptions.merge())
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { erro -> onError(erro) }
    }
}
