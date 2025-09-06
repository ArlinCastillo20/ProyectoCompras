package com.example.myapplicationcompras.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplicationcompras.databinding.ItemCompraBinding
import com.example.myapplicationcompras.model.Compra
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
        val binding = ItemCompraBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return CompraViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CompraViewHolder, position: Int) {
        holder.bind(compras[position])
    }

    override fun getItemCount() = compras.size

    inner class CompraViewHolder(
        private val binding: ItemCompraBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(compra: Compra) {
            with(binding) {
                tvNombre.text = compra.nombre
                tvDescripcion.text = compra.descripcion.takeIf { it.isNotEmpty() } ?: "Sin descripción"
                tvFecha.text = dateFormat.format(compra.fecha)
                tvPrecio.text = String.format("$%.2f", compra.precio)

                chipEstado.text = if (compra.comprado) "Comprado" else "Pendiente"
                chipEstado.setChipBackgroundColorResource(
                    if (compra.comprado) com.example.myapplicationcompras.R.color.estado_comprado
                    else com.example.myapplicationcompras.R.color.estado_pendiente
                )
            }
        }
    }
}
