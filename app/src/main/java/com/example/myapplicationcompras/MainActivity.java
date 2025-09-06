package com.example.myapplicationcompras;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.myapplicationcompras.adapters.ComprasAdapter;
import com.example.myapplicationcompras.databinding.ActivityMainBinding;
import com.example.myapplicationcompras.dialogs.FiltroFechaDialog;
import com.example.myapplicationcompras.dialogs.NuevaCompraDialog;
import com.example.myapplicationcompras.model.Compra;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;
    private ComprasAdapter adapter;
    private final List<Compra> compras = new ArrayList<>();
    private String filtroEstado;
    private Date filtroFechaInicio;
    private Date filtroFechaFin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setupRecyclerView();
        setupSpinner();
        setupListeners();
    }

    private void setupRecyclerView() {
        adapter = new ComprasAdapter();
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerView.setAdapter(adapter);
    }

    private void setupSpinner() {
        String[] estados = new String[]{
            getString(R.string.todos),
            getString(R.string.comprado),
            getString(R.string.pendiente)
        };

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
            this,
            android.R.layout.simple_dropdown_item_1line,
            estados
        );
        binding.spinnerStatus.setAdapter(spinnerAdapter);

        binding.spinnerStatus.setOnItemClickListener((parent, view, position, id) -> {
            switch (position) {
                case 0:
                    filtroEstado = null;
                    break;
                case 1:
                    filtroEstado = "comprado";
                    break;
                case 2:
                    filtroEstado = "pendiente";
                    break;
            }
            aplicarFiltros();
        });
    }

    private void setupListeners() {
        binding.fabAdd.setOnClickListener(v -> mostrarDialogoNuevaCompra());
        binding.btnDateFilter.setOnClickListener(v -> mostrarDialogoFiltroFecha());
    }

    private void mostrarDialogoNuevaCompra() {
        NuevaCompraDialog dialog = new NuevaCompraDialog(this, compra -> {
            compras.add(compra);
            aplicarFiltros();
        });
        dialog.show();
    }

    private void mostrarDialogoFiltroFecha() {
        FiltroFechaDialog dialog = new FiltroFechaDialog(this, (inicio, fin) -> {
            filtroFechaInicio = inicio;
            filtroFechaFin = fin;
            aplicarFiltros();
        });
        dialog.show();
    }

    private void aplicarFiltros() {
        List<Compra> comprasFiltradas = new ArrayList<>(compras);

        // Aplicar filtro de estado
        if (filtroEstado != null) {
            comprasFiltradas = comprasFiltradas.stream()
                .filter(compra -> filtroEstado.equals("comprado") == compra.isComprado())
                .collect(Collectors.toList());
        }

        // Aplicar filtro de fechas
        if (filtroFechaInicio != null && filtroFechaFin != null) {
            comprasFiltradas = comprasFiltradas.stream()
                .filter(compra -> {
                    Date fecha = compra.getFecha();
                    return (fecha.after(filtroFechaInicio) && fecha.before(filtroFechaFin)) ||
                           fecha.equals(filtroFechaInicio) ||
                           fecha.equals(filtroFechaFin);
                })
                .collect(Collectors.toList());
        }

        // Actualizar la lista
        adapter.actualizarCompras(comprasFiltradas);
    }
}
