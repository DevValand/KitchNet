package com.example.kitchnet.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.kitchnet.R;
import com.example.kitchnet.models.Table;

import java.util.ArrayList;
import java.util.List;

public class TableAdapter extends RecyclerView.Adapter<TableAdapter.TableViewHolder> {

    private List<Table> tables = new ArrayList<>();
    private final OnTableInteractionListener listener;

    public interface OnTableInteractionListener {
        void onDeleteClick(Table table);
        void onEditClick(Table table);
    }

    public TableAdapter(OnTableInteractionListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public TableViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_tables, parent, false);
        return new TableViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TableViewHolder holder, int position) {
        Table table = tables.get(position);
        holder.bind(table);
    }

    @Override
    public int getItemCount() {
        return tables.size();
    }

    public void setTables(List<Table> tables) {
        this.tables = tables;
        notifyDataSetChanged();
    }

    class TableViewHolder extends RecyclerView.ViewHolder {
        TextView tvTableName, tvCategory, tvSeats, tvStatus;
        ImageButton btnEditTable, btnDeleteTable;

        TableViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTableName = itemView.findViewById(R.id.tvTableName);
//            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvSeats = itemView.findViewById(R.id.tvSeats);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            btnEditTable = itemView.findViewById(R.id.btnEditTable);
            btnDeleteTable = itemView.findViewById(R.id.btnDeleteTable);
        }

        void bind(final Table table) {
            tvTableName.setText(table.getTableName());
//            tvCategory.setText(table.getCategory());
            tvSeats.setText(table.getSeatingCapacity() + " seats");
            tvStatus.setText(table.getStatus());

            setStatusColor(table.getStatus());

            btnEditTable.setOnClickListener(v -> listener.onEditClick(table));
            btnDeleteTable.setOnClickListener(v -> listener.onDeleteClick(table));
        }

        private void setStatusColor(String status) {
            int color;
            switch (status) {
                case "Available":
                    color = android.R.color.holo_green_dark;
                    break;
                case "Occupied":
                    color = android.R.color.holo_red_dark;
                    break;
//                case "Reserved":
//                    color = android.R.color.holo_orange_dark;
//                    break;
                default:
                    color = android.R.color.black;
            }
            tvStatus.setTextColor(itemView.getContext().getColor(color));
        }
    }
}