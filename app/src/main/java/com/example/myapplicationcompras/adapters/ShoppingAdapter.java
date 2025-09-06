package com.example.myapplicationcompras.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplicationcompras.R;
import com.example.myapplicationcompras.models.ShoppingItem;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ShoppingAdapter extends RecyclerView.Adapter<ShoppingAdapter.ViewHolder> {
    private List<ShoppingItem> items;
    private OnItemStatusChangeListener listener;

    public interface OnItemStatusChangeListener {
        void onStatusChanged(ShoppingItem item, boolean isChecked);
    }

    public ShoppingAdapter(List<ShoppingItem> items, OnItemStatusChangeListener listener) {
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_shopping, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ShoppingItem item = items.get(position);
        holder.bind(item);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public void updateItems(List<ShoppingItem> newItems) {
        this.items = newItems;
        notifyDataSetChanged();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private TextView tvProductName;
        private TextView tvDate;
        private CheckBox checkboxStatus;
        private SimpleDateFormat dateFormat;

        ViewHolder(View itemView) {
            super(itemView);
            tvProductName = itemView.findViewById(R.id.tvProductName);
            tvDate = itemView.findViewById(R.id.tvDate);
            checkboxStatus = itemView.findViewById(R.id.checkboxStatus);
            dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        }

        void bind(final ShoppingItem item) {
            tvProductName.setText(item.getProductName());
            tvDate.setText(dateFormat.format(new Date(item.getDate())));
            checkboxStatus.setChecked(item.getStatus().equals("PURCHASED"));

            checkboxStatus.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (listener != null) {
                    listener.onStatusChanged(item, isChecked);
                }
            });
        }
    }
}
