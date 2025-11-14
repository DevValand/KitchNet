package com.example.kitchnet.adapters;


import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.PopupMenu;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.kitchnet.R;
import com.example.kitchnet.models.Table;
import java.util.ArrayList;
import java.util.List;

public class TableAdapter extends RecyclerView.Adapter<TableAdapter.TableViewHolder> {

    private List<Table> tables = new ArrayList<>();
    private OnTableClickListener listener;

    public interface OnTableClickListener {
        void onEditClick(Table table);
        void onDeleteClick(Table table);
    }

    public TableAdapter(OnTableClickListener listener) {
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
        ImageButton btnMenu;

        TableViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTableName = itemView.findViewById(R.id.tvTableName);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvSeats = itemView.findViewById(R.id.tvSeats);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            btnMenu = itemView.findViewById(R.id.btnMenu);
        }

        void bind(Table table) {
            tvTableName.setText(table.getTableName());
            tvCategory.setText(table.getCategory());
            tvSeats.setText(table.getSeatingCapacity() + " seats");
            tvStatus.setText(table.getStatus());

            // Set status color
            switch (table.getStatus()) {
                case "Available":
                    tvStatus.setTextColor(itemView.getContext().getColor(android.R.color.holo_green_dark));
                    break;
                case "Occupied":
                    tvStatus.setTextColor(itemView.getContext().getColor(android.R.color.holo_red_dark));
                    break;
                case "Reserved":
                    tvStatus.setTextColor(itemView.getContext().getColor(android.R.color.holo_orange_dark));
                    break;
            }

            btnMenu.setOnClickListener(v -> showPopupMenu(v, table));
        }

        private void showPopupMenu(View view, Table table) {
            PopupMenu popupMenu = new PopupMenu(view.getContext(), view);
            popupMenu.inflate(R.menu.menu_table_options);

            popupMenu.setOnMenuItemClickListener(item -> {
                int itemId = item.getItemId();
                if (itemId == R.id.action_edit) {
                    listener.onEditClick(table);
                    return true;
                } else if (itemId == R.id.action_delete) {
                    listener.onDeleteClick(table);
                    return true;
                }
                return false;
            });

            popupMenu.show();
        }
    }
}