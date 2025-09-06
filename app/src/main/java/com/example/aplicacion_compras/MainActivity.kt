package com.example.aplicacion_compras

import android.os.Bundle
import android.widget.AutoCompleteTextView
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.aplicacion_compras.adapters.ComprasAdapter
import com.example.aplicacion_compras.dialogs.FiltroFechaDialog
import com.example.aplicacion_compras.dialogs.NuevaCompraDialog
import com.example.aplicacion_compras.model.Compra
import com.google.android.material.button.MaterialButton
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import java.util.*

class MainActivity : AppCompatActivity() {
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: ComprasAdapter
    private lateinit var spinnerStatus: AutoCompleteTextView
    private lateinit var btnDateFilter: MaterialButton
    private lateinit var fabAdd: ExtendedFloatingActionButton

    private val compras = mutableListOf<Compra>()
    private var filtroEstado: String? = null
    private var filtroFechaInicio: Date? = null
    private var filtroFechaFin: Date? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initializeViews()
        setupRecyclerView()
        setupSpinner()
        setupListeners()
    }

    private fun initializeViews() {
        recyclerView = findViewById(R.id.recyclerView)
        spinnerStatus = findViewById(R.id.spinnerStatus)
        btnDateFilter = findViewById(R.id.btnDateFilter)
        fabAdd = findViewById(R.id.fabAdd)
    }

    private fun setupRecyclerView() {
        adapter = ComprasAdapter()
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
    }

    private fun setupSpinner() {
        val estados = arrayOf("Todos", "Comprado", "Pendiente")
        val spinnerAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, estados)
        spinnerStatus.setAdapter(spinnerAdapter)

        spinnerStatus.setOnItemClickListener { _, _, position, _ ->
            filtroEstado = when (position) {
                0 -> null
                1 -> "comprado"
                2 -> "pendiente"
                else -> null
            }
            aplicarFiltros()
        }
    }

    private fun setupListeners() {
        fabAdd.setOnClickListener {
            mostrarDialogoNuevaCompra()
        }

        btnDateFilter.setOnClickListener {
            mostrarDialogoFiltroFecha()
        }
    }

    private fun mostrarDialogoNuevaCompra() {
        NuevaCompraDialog(this) { nuevaCompra ->
            compras.add(nuevaCompra)
            aplicarFiltros()
        }.show()
    }

    private fun mostrarDialogoFiltroFecha() {
        FiltroFechaDialog(this) { inicio, fin ->
            filtroFechaInicio = inicio
            filtroFechaFin = fin
            aplicarFiltros()
        }.show()
    }

    private fun aplicarFiltros() {
        var comprasFiltradas = compras.toList()

        // Aplicar filtro de estado
        filtroEstado?.let { estado ->
            comprasFiltradas = comprasFiltradas.filter { compra ->
                when (estado) {
                    "comprado" -> compra.comprado
                    "pendiente" -> !compra.comprado
                    else -> true
                }
            }
        }

        // Aplicar filtro de fechas
        if (filtroFechaInicio != null && filtroFechaFin != null) {
            comprasFiltradas = comprasFiltradas.filter { compra ->
                compra.fecha.after(filtroFechaInicio) && 
                compra.fecha.before(filtroFechaFin) ||
                compra.fecha == filtroFechaInicio ||
                compra.fecha == filtroFechaFin
            }
        }

        // Actualizar la lista
        adapter.actualizarCompras(comprasFiltradas)
    }
}
