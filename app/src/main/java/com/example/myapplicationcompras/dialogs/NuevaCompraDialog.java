package com.example.myapplicationcompras.dialogs;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.widget.DatePicker;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import com.example.myapplicationcompras.R;
import com.example.myapplicationcompras.databinding.DialogNuevaCompraBinding;
import com.example.myapplicationcompras.model.Compra;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class NuevaCompraDialog extends Dialog {
    
    private final NuevaCompraListener listener;
    private DialogNuevaCompraBinding binding;
    private Calendar selectedDate;
    private final SimpleDateFormat dateFormat;

    public interface NuevaCompraListener {
        void onCompraNueva(Compra compra);
    }

    public NuevaCompraDialog(@NonNull Context context, NuevaCompraListener listener) {
        super(context);
        this.listener = listener;
        this.selectedDate = Calendar.getInstance();
        this.dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = DialogNuevaCompraBinding.inflate(LayoutInflater.from(getContext()));
        setContentView(binding.getRoot());

        setupListeners();
        actualizarFechaEnBoton();
    }

    private void setupListeners() {
        binding.btnFecha.setOnClickListener(v -> mostrarSelectorFecha());
        binding.btnCancelar.setOnClickListener(v -> dismiss());
        binding.btnGuardar.setOnClickListener(v -> guardarCompra());
    }

    private void mostrarSelectorFecha() {
        DatePicker datePicker = new DatePicker(getContext());
        datePicker.init(
            selectedDate.get(Calendar.YEAR),
            selectedDate.get(Calendar.MONTH),
            selectedDate.get(Calendar.DAY_OF_MONTH),
            (view, year, monthOfYear, dayOfMonth) -> {
                selectedDate.set(year, monthOfYear, dayOfMonth);
            }
        );

        new AlertDialog.Builder(getContext())
            .setTitle(R.string.fecha)
            .setView(datePicker)
            .setPositiveButton(R.string.aceptar, (dialog, which) -> actualizarFechaEnBoton())
            .setNegativeButton(R.string.cancelar, null)
            .show();
    }

    private void actualizarFechaEnBoton() {
        binding.btnFecha.setText(dateFormat.format(selectedDate.getTime()));
    }

    private void guardarCompra() {
        String nombre = binding.etNombre.getText().toString().trim();
        String descripcion = binding.etDescripcion.getText().toString().trim();
        String precioStr = binding.etPrecio.getText().toString().trim();

        if (TextUtils.isEmpty(nombre)) {
            binding.etNombre.setError(getContext().getString(R.string.campo_requerido));
            return;
        }

        if (TextUtils.isEmpty(precioStr)) {
            binding.etPrecio.setError(getContext().getString(R.string.campo_requerido));
            return;
        }

        double precio;
        try {
            precio = Double.parseDouble(precioStr);
        } catch (NumberFormatException e) {
            binding.etPrecio.setError(getContext().getString(R.string.precio_invalido));
            return;
        }

        Compra compra = new Compra(
            nombre,
            descripcion,
            precio,
            selectedDate.getTime(),
            binding.switchComprado.isChecked()
        );

        if (listener != null) {
            listener.onCompraNueva(compra);
        }
        dismiss();
    }
}
