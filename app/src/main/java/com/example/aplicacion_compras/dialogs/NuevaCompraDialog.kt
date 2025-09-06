package com.example.aplicacion_compras.dialogs

import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.widget.AutoCompleteTextView
import android.widget.DatePicker
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import com.example.aplicacion_compras.R
import com.example.aplicacion_compras.model.Compra
import com.google.android.material.button.MaterialButton
import com.google.android.material.switchmaterial.SwitchMaterial
import com.google.android.material.textfield.TextInputEditText
import java.util.*

class NuevaCompraDialog(
    context: Context,
    private val onCompraCreada: (Compra) -> Unit
) : Dialog(context) {

    private lateinit var etNombre: TextInputEditText
    private lateinit var etDescripcion: TextInputEditText
    private lateinit var etPrecio: TextInputEditText
    private lateinit var btnFecha: MaterialButton
    private lateinit var switchComprado: SwitchMaterial
    private var selectedDate: Calendar = Calendar.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.dialog_nueva_compra)

        initializeViews()
        setupListeners()
    }

    private fun initializeViews() {
        etNombre = findViewById(R.id.etNombre)
        etDescripcion = findViewById(R.id.etDescripcion)
        etPrecio = findViewById(R.id.etPrecio)
        btnFecha = findViewById(R.id.btnFecha)
        switchComprado = findViewById(R.id.switchComprado)

        findViewById<MaterialButton>(R.id.btnCancelar).setOnClickListener {
            dismiss()
        }

        findViewById<MaterialButton>(R.id.btnGuardar).setOnClickListener {
            guardarCompra()
        }

        // Establecer la fecha actual en el botón
        actualizarFechaEnBoton()
    }

    private fun setupListeners() {
        btnFecha.setOnClickListener {
            mostrarSelectorFecha()
        }
    }

    private fun mostrarSelectorFecha() {
        val datePicker = DatePicker(context)
        datePicker.init(
            selectedDate.get(Calendar.YEAR),
            selectedDate.get(Calendar.MONTH),
            selectedDate.get(Calendar.DAY_OF_MONTH)
        ) { _, year, month, day ->
            selectedDate.set(year, month, day)
        }

        AlertDialog.Builder(context)
            .setTitle("Seleccionar fecha")
            .setView(datePicker)
            .setPositiveButton("Aceptar") { _, _ ->
                actualizarFechaEnBoton()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun actualizarFechaEnBoton() {
        val dia = selectedDate.get(Calendar.DAY_OF_MONTH)
        val mes = selectedDate.get(Calendar.MONTH) + 1
        val año = selectedDate.get(Calendar.YEAR)
        btnFecha.text = String.format("%02d/%02d/%d", dia, mes, año)
    }

    private fun guardarCompra() {
        val nombre = etNombre.text?.toString()
        val descripcion = etDescripcion.text?.toString()
        val precioStr = etPrecio.text?.toString()

        if (nombre.isNullOrEmpty() || precioStr.isNullOrEmpty()) {
            Toast.makeText(context, "Por favor, completa los campos requeridos", Toast.LENGTH_SHORT).show()
            return
        }

        val precio = precioStr.toDoubleOrNull()
        if (precio == null) {
            Toast.makeText(context, "Por favor, ingresa un precio válido", Toast.LENGTH_SHORT).show()
            return
        }

        val compra = Compra(
            nombre = nombre,
            descripcion = descripcion ?: "",
            precio = precio,
            fecha = selectedDate.time,
            comprado = switchComprado.isChecked
        )

        onCompraCreada(compra)
        dismiss()
    }
}
