package com.example.myapplication

import android.os.Bundle
import android.text.InputType
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class Indicadores_SaudeActivity : AppCompatActivity() {
    private var weight = 64.2f
    private var calories = 1840f
    private var water = 1.6f

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_indicadores_saude)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        findViewById<TextView>(R.id.tvHealthDate).text =
            SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())

        render()

        findViewById<android.view.View>(R.id.btn_add_weight).setOnClickListener {
            addValue("Peso (kg)", weight) { weight = it }
        }
        findViewById<android.view.View>(R.id.btn_add_calories).setOnClickListener {
            addValue("Calorias (kcal)", calories) { calories = it }
        }
        findViewById<android.view.View>(R.id.btn_add_water).setOnClickListener {
            addValue("Hidratação (L)", water) { water = it }
        }
    }

    private fun addValue(title: String, currentValue: Float, onSave: (Float) -> Unit) {
        val input = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
            hint = "Novo valor"
            setText(currentValue.toString())
        }

        AlertDialog.Builder(this)
            .setTitle(title)
            .setView(input)
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Salvar") { _, _ ->
                val value = input.text.toString().trim().replace(',', '.').toFloatOrNull()
                if (value == null || value <= 0f) {
                    Toast.makeText(this, "Informe um valor maior que zero.", Toast.LENGTH_SHORT).show()
                } else {
                    onSave(value)
                    render()
                    Toast.makeText(this, "Valor atualizado apenas temporariamente.", Toast.LENGTH_SHORT).show()
                }
            }
            .show()
    }

    private fun render() {
        findViewById<TextView>(R.id.tv_weight_value).text = String.format(Locale.getDefault(), "%.1f kg", weight)
        findViewById<TextView>(R.id.tv_calories_value).text = "${calories.toInt()} kcal"
        findViewById<TextView>(R.id.tv_water_value).text = String.format(Locale.getDefault(), "%.1f L", water)

        val weightPercent = ((weight / 62f) * 72f).toInt().coerceIn(0, 100)
        val caloriesPercent = ((calories / 2200f) * 100).toInt().coerceIn(0, 100)
        val waterPercent = ((water / 2.5f) * 100).toInt().coerceIn(0, 100)

        findViewById<ProgressBar>(R.id.progress_weight).progress = weightPercent
        findViewById<TextView>(R.id.tv_weight_percent).text = "$weightPercent%"
        findViewById<ProgressBar>(R.id.progress_calories).progress = caloriesPercent
        findViewById<TextView>(R.id.tv_calories_percent).text = "$caloriesPercent%"
        findViewById<ProgressBar>(R.id.progress_water).progress = waterPercent
        findViewById<TextView>(R.id.tv_water_percent).text = "$waterPercent%"
    }
}
