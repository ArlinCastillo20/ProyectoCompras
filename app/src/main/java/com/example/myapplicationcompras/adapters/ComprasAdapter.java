package com.example.myapplicationcompras.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.myapplicationcompras.R;
import com.example.myapplicationcompras.databinding.ItemCompraBinding;
import com.example.myapplicationcompras.model.Compra;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ComprasAdapter extends RecyclerView.Adapter<ComprasAdapter.CompraViewHolder> {
    private List<Compra> compras;
    private final SimpleDateFormat dateFormat;

    public ComprasAdapter() {
        this.compras = new ArrayList<>();
        this.dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
    }

    public void actualizarCompras(List<Compra> nuevasCompras) {
        this.compras = nuevasCompras;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CompraViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCompraBinding binding = ItemCompraBinding.inflate(
            LayoutInflater.from(parent.getContext()),
            parent,
            false
        );
        return new CompraViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull CompraViewHolder holder, int position) {
        holder.bind(compras.get(position));
    }

    @Override
    public int getItemCount() {
        return compras.size();
    }

    class CompraViewHolder extends RecyclerView.ViewHolder {
        private final ItemCompraBinding binding;

        CompraViewHolder(ItemCompraBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Compra compra) {
            binding.tvNombre.setText(compra.getNombre());
            binding.tvDescripcion.setText(compra.getDescripcion().isEmpty() ?
                itemView.getContext().getString(R.string.sin_descripcion) :
                compra.getDescripcion());
            binding.tvFecha.setText(dateFormat.format(compra.getFecha()));
            binding.tvPrecio.setText(String.format(Locale.getDefault(), "$%.2f", compra.getPrecio()));

            // Configurar el chip de estado
            binding.chipEstado.setText(compra.isComprado() ?
                R.string.comprado : R.string.pendiente);
            binding.chipEstado.setChipBackgroundColorResource(
                compra.isComprado() ? R.color.estado_comprado : R.color.estado_pendiente
            );
        }
    }
}
