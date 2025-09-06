package com.example.myapplicationcompras.dialogs

import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.widget.DatePicker
import androidx.appcompat.app.AlertDialog
import com.example.myapplicationcompras.databinding.DialogFiltroFechaBinding
import java.util.*

class FiltroFechaDialog(
    context: Context,
    private val onFiltroAplicado: (Date?, Date?) -> Unit
) : Dialog(context) {

    private lateinit var binding: DialogFiltroFechaBinding
    private var fechaInicio: Calendar? = null
    private var fechaFin: Calendar? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DialogFiltroFechaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupListeners()
        actualizarBotonesFecha()
    }

    private fun setupListeners() {
        with(binding) {
            btnFechaInicio.setOnClickListener { mostrarSelectorFecha(true) }
            btnFechaFin.setOnClickListener { mostrarSelectorFecha(false) }

            chipGroupFiltros.setOnCheckedChangeListener { _, checkedId ->
                when (checkedId) {
                    chipHoy.id -> aplicarFiltroHoy()
                    chipSemana.id -> aplicarFiltroSemana()
                    chipMes.id -> aplicarFiltroMes()
                }
            }

            btnLimpiarFiltros.setOnClickListener {
                limpiarFiltros()
            }

            btnAplicarFiltros.setOnClickListener {
                aplicarFiltros()
            }
        }
    }

    private fun mostrarSelectorFecha(esInicio: Boolean) {
        val calendario = if (esInicio) fechaInicio ?: Calendar.getInstance() 
                        else fechaFin ?: Calendar.getInstance()

        val datePicker = DatePicker(context).apply {
            init(
                calendario.get(Calendar.YEAR),
                calendario.get(Calendar.MONTH),
                calendario.get(Calendar.DAY_OF_MONTH)
            ) { _, year, month, day ->
                val nuevaFecha = Calendar.getInstance().apply {
                    set(year, month, day)
                }
                if (esInicio) {
                    fechaInicio = nuevaFecha
                } else {
                    fechaFin = nuevaFecha
                }
            }
        }

        AlertDialog.Builder(context)
            .setTitle(if (esInicio) "Fecha inicial" else "Fecha final")
            .setView(datePicker)
            .setPositiveButton("Aceptar") { _, _ ->
                actualizarBotonesFecha()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun aplicarFiltroHoy() {
        val hoy = Calendar.getInstance()
        fechaInicio = hoy.clone() as Calendar
        fechaFin = hoy.clone() as Calendar
        actualizarBotonesFecha()
    }

    private fun aplicarFiltroSemana() {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_WEEK, cal.firstDayOfWeek)
        fechaInicio = cal.clone() as Calendar

        cal.add(Calendar.DAY_OF_WEEK, 6)
        fechaFin = cal.clone() as Calendar
        actualizarBotonesFecha()
    }

    private fun aplicarFiltroMes() {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, 1)
        fechaInicio = cal.clone() as Calendar

        cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH))
        fechaFin = cal.clone() as Calendar
        actualizarBotonesFecha()
    }

    private fun actualizarBotonesFecha() {
        with(binding) {
            btnFechaInicio.text = fechaInicio?.let { formatearFecha(it) } ?: "Fecha inicial"
            btnFechaFin.text = fechaFin?.let { formatearFecha(it) } ?: "Fecha final"
        }
    }

    private fun formatearFecha(calendario: Calendar): String {
        return String.format(
            "%02d/%02d/%d",
            calendario.get(Calendar.DAY_OF_MONTH),
            calendario.get(Calendar.MONTH) + 1,
            calendario.get(Calendar.YEAR)
        )
    }

    private fun limpiarFiltros() {
        fechaInicio = null
        fechaFin = null
        binding.chipGroupFiltros.clearCheck()
        actualizarBotonesFecha()
    }

    private fun aplicarFiltros() {
        onFiltroAplicado(
            fechaInicio?.time,
            fechaFin?.time
        )
        dismiss()
    }
}
