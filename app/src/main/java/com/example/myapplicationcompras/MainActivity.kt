package com.example.myapplicationcompras

import android.os.Bundle
import android.widget.AutoCompleteTextView
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplicationcompras.adapters.ComprasAdapter
import com.example.myapplicationcompras.databinding.ActivityMainBinding
import com.example.myapplicationcompras.dialogs.FiltroFechaDialog
import com.example.myapplicationcompras.dialogs.NuevaCompraDialog
import com.example.myapplicationcompras.model.Compra
import java.util.*

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: ComprasAdapter
    private val compras = mutableListOf<Compra>()
    private var filtroEstado: String? = null
    private var filtroFechaInicio: Date? = null
    private var filtroFechaFin: Date? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupSpinner()
        setupListeners()
    }

    private fun setupRecyclerView() {
        adapter = ComprasAdapter()
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter
    }

    private fun setupSpinner() {
        val estados = arrayOf("Todos", "Comprado", "Pendiente")
        val spinnerAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, estados)
        binding.spinnerStatus.setAdapter(spinnerAdapter)

        binding.spinnerStatus.setOnItemClickListener { _, _, position, _ ->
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
        binding.fabAdd.setOnClickListener {
            mostrarDialogoNuevaCompra()
        }

        binding.btnDateFilter.setOnClickListener {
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
                (compra.fecha.after(filtroFechaInicio) && 
                compra.fecha.before(filtroFechaFin)) ||
                compra.fecha == filtroFechaInicio ||
                compra.fecha == filtroFechaFin
            }
        }

        // Actualizar la lista
        adapter.actualizarCompras(comprasFiltradas)
    }
}
