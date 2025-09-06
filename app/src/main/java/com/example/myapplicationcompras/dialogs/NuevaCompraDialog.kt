package com.example.myapplicationcompras.dialogs

import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.widget.DatePicker
import androidx.appcompat.app.AlertDialog
import com.example.myapplicationcompras.R
import com.example.myapplicationcompras.databinding.DialogNuevaCompraBinding
import com.example.myapplicationcompras.model.Compra
import java.util.*

class NuevaCompraDialog(
    context: Context,
    private val onCompraCreada: (Compra) -> Unit
) : Dialog(context) {

    private lateinit var binding: DialogNuevaCompraBinding
    private var selectedDate: Calendar = Calendar.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DialogNuevaCompraBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupListeners()
        actualizarFechaEnBoton()
    }

    private fun setupListeners() {
        with(binding) {
            btnFecha.setOnClickListener {
                mostrarSelectorFecha()
            }

            btnCancelar.setOnClickListener {
                dismiss()
            }

            btnGuardar.setOnClickListener {
                guardarCompra()
            }
        }
    }

    private fun mostrarSelectorFecha() {
        val datePicker = DatePicker(context).apply {
            init(
                selectedDate.get(Calendar.YEAR),
                selectedDate.get(Calendar.MONTH),
                selectedDate.get(Calendar.DAY_OF_MONTH)
            ) { _, year, month, day ->
                selectedDate.set(year, month, day)
            }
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
        binding.btnFecha.text = String.format(
            "%02d/%02d/%d",
            selectedDate.get(Calendar.DAY_OF_MONTH),
            selectedDate.get(Calendar.MONTH) + 1,
            selectedDate.get(Calendar.YEAR)
        )
    }

    private fun guardarCompra() {
        with(binding) {
            val nombre = etNombre.text?.toString()
            val descripcion = etDescripcion.text?.toString()
            val precioStr = etPrecio.text?.toString()

            if (nombre.isNullOrEmpty() || precioStr.isNullOrEmpty()) {
                etNombre.error = if (nombre.isNullOrEmpty()) "Campo requerido" else null
                etPrecio.error = if (precioStr.isNullOrEmpty()) "Campo requerido" else null
                return
            }

            val precio = precioStr.toDoubleOrNull()
            if (precio == null) {
                etPrecio.error = "Precio inválido"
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
}
