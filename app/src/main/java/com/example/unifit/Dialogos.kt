package com.example.unifit

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.MaterialAutoCompleteTextView
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

// Abre um link no app certo (YouTube, Maps...) ou no navegador
fun abrirLink(activity: AppCompatActivity, link: String) {
    try {
        activity.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(link)))
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(activity, "Nenhum app encontrado para abrir o link", Toast.LENGTH_SHORT).show()
    }
}

// Formulário genérico de cadastro com 2 campos de texto e 1 lista suspensa
// (novo usuário, novo exercício e novo aparelho)
fun mostrarDialogoNovoItem(
    activity: AppCompatActivity,
    titulo: String,
    rotulo1: String,
    rotulo2: String,
    rotulo3: String,
    opcoes3: Array<String>,
    aoSalvar: (String, String, String) -> Unit
) {
    val view = activity.layoutInflater.inflate(R.layout.dialog_novo_item, null)
    val tilCampo1 = view.findViewById<TextInputLayout>(R.id.tilCampo1)
    val tilCampo2 = view.findViewById<TextInputLayout>(R.id.tilCampo2)
    val tilCampo3 = view.findViewById<TextInputLayout>(R.id.tilCampo3)
    val etCampo1 = view.findViewById<TextInputEditText>(R.id.etCampo1)
    val etCampo2 = view.findViewById<TextInputEditText>(R.id.etCampo2)
    val etCampo3 = view.findViewById<MaterialAutoCompleteTextView>(R.id.etCampo3)

    tilCampo1.hint = rotulo1
    tilCampo2.hint = rotulo2
    tilCampo3.hint = rotulo3
    etCampo3.setSimpleItems(opcoes3)
    etCampo3.setText(opcoes3[0], false)

    val dialogo = MaterialAlertDialogBuilder(activity)
        .setTitle(titulo)
        .setView(view)
        .setNegativeButton("Cancelar", null)
        .setPositiveButton("Salvar", null)
        .show()

    // Só fecha se os campos estiverem preenchidos
    dialogo.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
        val valor1 = etCampo1.text.toString().trim()
        val valor2 = etCampo2.text.toString().trim()
        tilCampo1.error = if (valor1.isEmpty()) "Campo obrigatório" else null
        tilCampo2.error = if (valor2.isEmpty()) "Campo obrigatório" else null
        if (tilCampo1.error != null || tilCampo2.error != null) return@setOnClickListener

        aoSalvar(valor1, valor2, etCampo3.text.toString())
        dialogo.dismiss()
    }
}
