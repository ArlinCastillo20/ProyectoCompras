package com.example.myapplicationcompras.dialogs;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.widget.DatePicker;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import com.example.myapplicationcompras.R;
import com.example.myapplicationcompras.databinding.DialogFiltroFechaBinding;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class FiltroFechaDialog extends Dialog {
    
    private final FiltroFechaListener listener;
    private DialogFiltroFechaBinding binding;
    private Calendar fechaInicio;
    private Calendar fechaFin;
    private final SimpleDateFormat dateFormat;

    public interface FiltroFechaListener {
        void onFiltroAplicado(Date fechaInicio, Date fechaFin);
    }

    public FiltroFechaDialog(@NonNull Context context, FiltroFechaListener listener) {
        super(context);
        this.listener = listener;
        this.dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = DialogFiltroFechaBinding.inflate(LayoutInflater.from(getContext()));
        setContentView(binding.getRoot());

        setupListeners();
        actualizarBotonesFecha();
    }

    private void setupListeners() {
        binding.btnFechaInicio.setOnClickListener(v -> mostrarSelectorFecha(true));
        binding.btnFechaFin.setOnClickListener(v -> mostrarSelectorFecha(false));

        binding.chipGroupFiltros.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == binding.chipHoy.getId()) {
                aplicarFiltroHoy();
            } else if (checkedId == binding.chipSemana.getId()) {
                aplicarFiltroSemana();
            } else if (checkedId == binding.chipMes.getId()) {
                aplicarFiltroMes();
            }
        });

        binding.btnLimpiarFiltros.setOnClickListener(v -> limpiarFiltros());
        binding.btnAplicarFiltros.setOnClickListener(v -> aplicarFiltros());
    }

    private void mostrarSelectorFecha(final boolean esInicio) {
        Calendar calendario = esInicio ? 
                (fechaInicio != null ? fechaInicio : Calendar.getInstance()) :
                (fechaFin != null ? fechaFin : Calendar.getInstance());

        DatePicker datePicker = new DatePicker(getContext());
        datePicker.init(
            calendario.get(Calendar.YEAR),
            calendario.get(Calendar.MONTH),
            calendario.get(Calendar.DAY_OF_MONTH),
            (view, year, monthOfYear, dayOfMonth) -> {
                Calendar nuevaFecha = Calendar.getInstance();
                nuevaFecha.set(year, monthOfYear, dayOfMonth);
                if (esInicio) {
                    fechaInicio = nuevaFecha;
                } else {
                    fechaFin = nuevaFecha;
                }
            }
        );

        new AlertDialog.Builder(getContext())
            .setTitle(esInicio ? R.string.fecha_inicial : R.string.fecha_final)
            .setView(datePicker)
            .setPositiveButton(R.string.aceptar, (dialog, which) -> actualizarBotonesFecha())
            .setNegativeButton(R.string.cancelar, null)
            .show();
    }

    private void aplicarFiltroHoy() {
        Calendar hoy = Calendar.getInstance();
        fechaInicio = (Calendar) hoy.clone();
        fechaFin = (Calendar) hoy.clone();
        actualizarBotonesFecha();
    }

    private void aplicarFiltroSemana() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.DAY_OF_WEEK, cal.getFirstDayOfWeek());
        fechaInicio = (Calendar) cal.clone();

        cal.add(Calendar.DAY_OF_WEEK, 6);
        fechaFin = (Calendar) cal.clone();
        actualizarBotonesFecha();
    }

    private void aplicarFiltroMes() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.DAY_OF_MONTH, 1);
        fechaInicio = (Calendar) cal.clone();

        cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH));
        fechaFin = (Calendar) cal.clone();
        actualizarBotonesFecha();
    }

    private void actualizarBotonesFecha() {
        binding.btnFechaInicio.setText(fechaInicio != null ? 
            formatearFecha(fechaInicio) : getContext().getString(R.string.fecha_inicial));
        binding.btnFechaFin.setText(fechaFin != null ? 
            formatearFecha(fechaFin) : getContext().getString(R.string.fecha_final));
    }

    private String formatearFecha(Calendar calendario) {
        return dateFormat.format(calendario.getTime());
    }

    private void limpiarFiltros() {
        fechaInicio = null;
        fechaFin = null;
        binding.chipGroupFiltros.clearCheck();
        actualizarBotonesFecha();
    }

    private void aplicarFiltros() {
        if (listener != null) {
            listener.onFiltroAplicado(
                fechaInicio != null ? fechaInicio.getTime() : null,
                fechaFin != null ? fechaFin.getTime() : null
            );
        }
        dismiss();
    }
}
