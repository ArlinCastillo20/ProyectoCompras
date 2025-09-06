package com.example.aplicacion_compras.dialogs

import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.widget.DatePicker
import androidx.appcompat.app.AlertDialog
import com.example.aplicacion_compras.R
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import java.util.*

class FiltroFechaDialog(
    context: Context,
    private val onFiltroAplicado: (Date?, Date?) -> Unit
) : Dialog(context) {

    private lateinit var btnFechaInicio: MaterialButton
    private lateinit var btnFechaFin: MaterialButton
    private lateinit var chipGroup: ChipGroup
    private lateinit var btnLimpiar: MaterialButton
    private lateinit var btnAplicar: MaterialButton

    private var fechaInicio: Calendar? = null
    private var fechaFin: Calendar? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.dialog_filtro_fecha)

        initializeViews()
        setupListeners()
    }

    private fun initializeViews() {
        btnFechaInicio = findViewById(R.id.btnFechaInicio)
        btnFechaFin = findViewById(R.id.btnFechaFin)
        chipGroup = findViewById(R.id.chipGroupFiltros)
        btnLimpiar = findViewById(R.id.btnLimpiarFiltros)
        btnAplicar = findViewById(R.id.btnAplicarFiltros)

        actualizarBotonesFecha()
    }

    private fun setupListeners() {
        btnFechaInicio.setOnClickListener { mostrarSelectorFecha(true) }
        btnFechaFin.setOnClickListener { mostrarSelectorFecha(false) }

        chipGroup.setOnCheckedChangeListener { group, checkedId ->
            when (checkedId) {
                R.id.chipHoy -> aplicarFiltroHoy()
                R.id.chipSemana -> aplicarFiltroSemana()
                R.id.chipMes -> aplicarFiltroMes()
            }
        }

        btnLimpiar.setOnClickListener {
            limpiarFiltros()
        }

        btnAplicar.setOnClickListener {
            aplicarFiltros()
        }
    }

    private fun mostrarSelectorFecha(esInicio: Boolean) {
        val calendario = if (esInicio) fechaInicio ?: Calendar.getInstance() 
                        else fechaFin ?: Calendar.getInstance()

        val datePicker = DatePicker(context)
        datePicker.init(
            calendario.get(Calendar.YEAR),
            calendario.get(Calendar.MONTH),
            calendario.get(Calendar.DAY_OF_MONTH)
        ) { _, year, month, day ->
            val nuevaFecha = Calendar.getInstance()
            nuevaFecha.set(year, month, day)
            if (esInicio) {
                fechaInicio = nuevaFecha
            } else {
                fechaFin = nuevaFecha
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
        btnFechaInicio.text = if (fechaInicio != null) {
            formatearFecha(fechaInicio!!)
        } else {
            "Fecha inicial"
        }

        btnFechaFin.text = if (fechaFin != null) {
            formatearFecha(fechaFin!!)
        } else {
            "Fecha final"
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
        chipGroup.clearCheck()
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
