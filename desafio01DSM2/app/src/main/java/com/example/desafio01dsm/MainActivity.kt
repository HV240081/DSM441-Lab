package com.example.desafio01dsm

import android.os.Bundle
import android.text.TextUtils
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    //Declarando las variables a usar
    private lateinit var editTextMonto: EditText
    private lateinit var editTextPersonas: EditText
    private lateinit var editTextOtro: EditText
    private lateinit var rb10: RadioButton
    private lateinit var rb15: RadioButton
    private lateinit var rb20: RadioButton
    private lateinit var rbOtro: RadioButton
    private lateinit var radioGroup: RadioGroup
    private lateinit var switchIva: Switch
    private lateinit var btnCalcular: Button
    private lateinit var btnLimpiar: Button
    private lateinit var resultado: TextView

    private val IVA = 0.16

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Inicializar vistas
        editTextMonto = findViewById(R.id.editTextMonto)
        editTextPersonas = findViewById(R.id.editTextPersonas)
        editTextOtro = findViewById(R.id.editTextOtro)
        radioGroup = findViewById(R.id.radioGroup)
        rb10 = findViewById(R.id.rb10)
        rb15 = findViewById(R.id.rb15)
        rb20 = findViewById(R.id.rb20)
        rbOtro = findViewById(R.id.rbOtro)
        switchIva = findViewById(R.id.switchIva)
        btnCalcular = findViewById(R.id.btnCalcular)
        btnLimpiar = findViewById(R.id.btnLimpiar)
        resultado = findViewById(R.id.textResultado)

        // Mostrar campo "Otro" solo si es seleccionado
        radioGroup.setOnCheckedChangeListener { _, checkedId ->
            if (checkedId == R.id.rbOtro) {
                editTextOtro.visibility = EditText.VISIBLE
            } else {
                editTextOtro.visibility = EditText.GONE
                editTextOtro.setText("")
            }
        }

        // Funciones para los botones
        btnCalcular.setOnClickListener { calcularTotal() }
        btnLimpiar.setOnClickListener { limpiarCampos() }
    }

    private fun calcularTotal() {
        val montoStr = editTextMonto.text.toString()
        val personasStr = editTextPersonas.text.toString()

        if (TextUtils.isEmpty(montoStr) || TextUtils.isEmpty(personasStr)) {
            Toast.makeText(this, "Debes llenar todos los campos", Toast.LENGTH_SHORT).show()
            return
        }

        val monto: Double
        val personas: Int

        try {
            monto = montoStr.toDouble()
            personas = personasStr.toInt()

            if (monto <= 0 || personas <= 0) {
                Toast.makeText(this, "Los valores deben ser mayores a cero", Toast.LENGTH_SHORT).show()
                return
            }
        } catch (e: Exception) {
            Toast.makeText(this, "Error en los valores ingresados", Toast.LENGTH_SHORT).show()
            return
        }

        var porcentaje = 0.0
        when (radioGroup.checkedRadioButtonId) {
            R.id.rb10 -> porcentaje = 10.0
            R.id.rb15 -> porcentaje = 15.0
            R.id.rb20 -> porcentaje = 20.0
            R.id.rbOtro -> {
                val otroStr = editTextOtro.text.toString()
                if (TextUtils.isEmpty(otroStr)) {
                    Toast.makeText(this, "Ingresa un porcentaje válido", Toast.LENGTH_SHORT).show()
                    return
                }

                try {
                    porcentaje = otroStr.toDouble()
                    if (porcentaje <= 0) {
                        Toast.makeText(this, "El porcentaje debe ser mayor a cero", Toast.LENGTH_SHORT).show()
                        return
                    }
                } catch (e: Exception) {
                    Toast.makeText(this, "Porcentaje inválido", Toast.LENGTH_SHORT).show()
                    return
                }
            }
            else -> {
                Toast.makeText(this, "Selecciona un porcentaje", Toast.LENGTH_SHORT).show()
                return
            }
        }

        val propina = monto * (porcentaje / 100)
        val iva = if (switchIva.isChecked) monto * IVA else 0.0
        val total = monto + propina + iva
        val porPersona = total / personas

        val resultadoTexto = """
            Propina: $${"%.2f".format(propina)}
            IVA: $${"%.2f".format(iva)}
            Total a pagar: $${"%.2f".format(total)}
            Por persona: $${"%.2f".format(porPersona)}
        """.trimIndent()

        resultado.text = resultadoTexto
    }

    private fun limpiarCampos() {
        editTextMonto.setText("")
        editTextPersonas.setText("")
        editTextOtro.setText("")
        editTextOtro.visibility = EditText.GONE
        radioGroup.clearCheck()
        switchIva.isChecked = false
        resultado.text = ""
    }
}
