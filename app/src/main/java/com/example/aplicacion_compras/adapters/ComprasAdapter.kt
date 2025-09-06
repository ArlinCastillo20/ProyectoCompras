package com.example.aplicacion_compras.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.aplicacion_compras.R
import com.example.aplicacion_compras.model.Compra
import com.google.android.material.chip.Chip
import java.text.SimpleDateFormat
import java.util.*

class ComprasAdapter : RecyclerView.Adapter<ComprasAdapter.CompraViewHolder>() {
    private var compras: List<Compra> = emptyList()
    private val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

    fun actualizarCompras(nuevasCompras: List<Compra>) {
        compras = nuevasCompras
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CompraViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_compra, parent, false)
        return CompraViewHolder(view)
    }

    override fun onBindViewHolder(holder: CompraViewHolder, position: Int) {
        val compra = compras[position]
        holder.bind(compra)
    }

    override fun getItemCount() = compras.size

    inner class CompraViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvNombre: TextView = itemView.findViewById(R.id.tvNombre)
        private val tvDescripcion: TextView = itemView.findViewById(R.id.tvDescripcion)
        private val tvFecha: TextView = itemView.findViewById(R.id.tvFecha)
        private val tvPrecio: TextView = itemView.findViewById(R.id.tvPrecio)
        private val chipEstado: Chip = itemView.findViewById(R.id.chipEstado)

        fun bind(compra: Compra) {
            tvNombre.text = compra.nombre
            tvDescripcion.text = compra.descripcion.takeIf { it.isNotEmpty() } ?: "Sin descripción"
            tvFecha.text = dateFormat.format(compra.fecha)
            tvPrecio.text = String.format("$%.2f", compra.precio)

            // Configurar el chip de estado
            chipEstado.text = if (compra.comprado) "Comprado" else "Pendiente"
            val colorRes = if (compra.comprado) R.color.estado_comprado else R.color.estado_pendiente
            val color = ContextCompat.getColor(itemView.context, colorRes)
            chipEstado.setChipBackgroundColorResource(colorRes)
            chipEstado.setTextColor(ContextCompat.getColor(itemView.context, android.R.color.white))
        }
    }
}
