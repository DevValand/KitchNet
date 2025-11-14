package com.example.kitchnet.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.kitchnet.R;
import com.example.kitchnet.models.User;

import java.util.List;

public class StaffAdapter extends RecyclerView.Adapter<StaffAdapter.StaffViewHolder> {

    private List<User> userList;
    private Context context;
    private OnDeleteClickListener deleteClickListener;

    public interface OnDeleteClickListener {
        void onDeleteClick(User user);
    }

    public StaffAdapter(Context context, List<User> userList, OnDeleteClickListener listener) {
        this.context = context;
        this.userList = userList;
        this.deleteClickListener = listener;
    }

    @Override
    public StaffViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_staff, parent, false);
        return new StaffViewHolder(view);
    }

    @Override
    public void onBindViewHolder(StaffViewHolder holder, int position) {
        User user = userList.get(position);

        holder.txtName.setText(user.getUsername());
        holder.txtRole.setText(user.getRole());

        holder.deletebtn.setOnClickListener(v -> {
            deleteClickListener.onDeleteClick(user);
        });
    }

    @Override
    public int getItemCount() {
        return userList.size();
    }

    class StaffViewHolder extends RecyclerView.ViewHolder {

        ImageView imgProfile, deletebtn;
        TextView txtName, txtRole;

        public StaffViewHolder(View itemView) {
            super(itemView);

            imgProfile = itemView.findViewById(R.id.imgProfile);
            deletebtn = itemView.findViewById(R.id.btnDelete);
            txtName = itemView.findViewById(R.id.txtName);
            txtRole = itemView.findViewById(R.id.txtRole);
        }
    }

    public void filterList(List<User> filteredList) {
        userList = filteredList;
        notifyDataSetChanged();
    }

}

