package com.example.kitchnet.adapters;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.kitchnet.Admin.AddMenuItemActivity;
import com.example.kitchnet.R;
import com.example.kitchnet.models.MenuItem;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.List;

public class MenuItemAdapter extends RecyclerView.Adapter<MenuItemAdapter.ViewHolder> {

    private Context context;
    private List<MenuItem> itemList;
    private FirebaseFirestore db;

    public MenuItemAdapter(Context context, List<MenuItem> itemList) {
        this.context = context;
        this.itemList = itemList;
        db = FirebaseFirestore.getInstance();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_menu_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        MenuItem item = itemList.get(position);

        holder.tvItemName.setText(item.getName());
        holder.tvItemPrice.setText("₹" + item.getPrice());
        holder.tvItemCategory.setText(item.getCategory());

        Glide.with(context)
                .load(item.getImageUrl())
                .placeholder(R.drawable.ic_upload)
                .into(holder.ivItemImage);

        // Edit
//        holder.btnEdit.setOnClickListener(v -> {
//            // Optional: open dialog or navigate to edit activity
//            Toast.makeText(context, "Edit feature coming soon", Toast.LENGTH_SHORT).show();
//        });

        holder.btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(context, AddMenuItemActivity.class);
            intent.putExtra("isEditMode", true);
            intent.putExtra("itemId", item.getId());
            intent.putExtra("name", item.getName());
            intent.putExtra("price", item.getPrice());
            intent.putExtra("category", item.getCategory());
            intent.putExtra("description", item.getDescription());
            intent.putExtra("imageUrl", item.getImageUrl());

            // start new activity from adapter
            context.startActivity(intent);
        });


        // Delete
        holder.btnDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Delete Item")
                    .setMessage("Are you sure you want to delete this item?")
                    .setPositiveButton("Delete", (dialog, which) -> {
                        db.collection("menu_items").document(item.getId())
                                .delete()
                                .addOnSuccessListener(aVoid -> Toast.makeText(context, "Deleted!", Toast.LENGTH_SHORT).show())
                                .addOnFailureListener(e -> Toast.makeText(context, "Failed to delete", Toast.LENGTH_SHORT).show());
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }

    @Override
    public int getItemCount() {
        return itemList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivItemImage;
        TextView tvItemName, tvItemPrice, tvItemCategory;
        ImageButton btnEdit, btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivItemImage = itemView.findViewById(R.id.ivItemImage);
            tvItemName = itemView.findViewById(R.id.tvItemName);
            tvItemPrice = itemView.findViewById(R.id.tvItemPrice);
            tvItemCategory = itemView.findViewById(R.id.tvItemCategory);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
