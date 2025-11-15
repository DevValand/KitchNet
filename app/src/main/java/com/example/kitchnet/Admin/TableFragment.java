//package com.example.kitchnet.Admin;
//
//import android.app.AlertDialog;
//import android.os.Bundle;
//import android.view.LayoutInflater;
//import android.view.View;
//import android.view.ViewGroup;
//import android.widget.ProgressBar;
//import android.widget.TextView;
//import android.widget.Toast;
//
//import androidx.annotation.NonNull;
//import androidx.annotation.Nullable;
//import androidx.fragment.app.Fragment;
//import androidx.recyclerview.widget.LinearLayoutManager;
//import androidx.recyclerview.widget.RecyclerView;
//
//import com.example.kitchnet.R;
//import com.example.kitchnet.adapters.TableAdapter;
//import com.example.kitchnet.models.Table;
//import com.google.android.material.floatingactionbutton.FloatingActionButton;
//import com.google.firebase.firestore.FirebaseFirestore;
//import com.google.firebase.firestore.QueryDocumentSnapshot;
//
//import java.util.ArrayList;
//import java.util.List;
//
///**
// * ⭐ Shows list of Tables (Add, Edit, Delete)
// * ⭐ Uses RecyclerView + Firestore real-time updates
// */
//public class TableFragment extends Fragment {
//
//    private RecyclerView recyclerView;
//    private TableAdapter adapter;
//    private FloatingActionButton fabAddTable;
//    private ProgressBar progressBar;
//    private TextView tvEmptyState;
//    private FirebaseFirestore db;
//    private List<Table> tableList = new ArrayList<>();   // ⭐ stores table items
//
//    @Nullable
//    @Override
//    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
//                             @Nullable Bundle savedInstanceState) {
//
//        View view = inflater.inflate(R.layout.fragment_table, container, false);
//
//        initViews(view);        // ⭐ bind all views
//        setupRecyclerView();    // ⭐ attach adapter
//        setupFirestore();       // ⭐ init Firestore
//        loadTables();           // ⭐ load tables real-time
//
//        return view;
//    }
//
//    /**
//     * ⭐ Initialize views + FAB action
//     */
//    private void initViews(View view) {
//        recyclerView = view.findViewById(R.id.recyclerViewTables);
//        fabAddTable = view.findViewById(R.id.fabAddTable);
//        progressBar = view.findViewById(R.id.progressBar);
//        tvEmptyState = view.findViewById(R.id.tvEmptyState);
//
//        fabAddTable.setOnClickListener(v -> {
//            AddTableFragment dialog = AddTableFragment.newInstance(null); // ⭐ null = Add new table
//            dialog.show(getChildFragmentManager(), "AddTableDialog");
//        });
//    }
//
//    /**
//     * ⭐ Setup RecyclerView
//     */
//    private void setupRecyclerView() {
//        adapter = new TableAdapter(this);  // ⭐ this = click listener for edit/delete
//        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
//        recyclerView.setAdapter(adapter);
//    }
//
//    /**
//     * ⭐ Setup Firestore instance
//     */
//    private void setupFirestore() {
//        db = FirebaseFirestore.getInstance();
//    }
//
//    /**
//     * ⭐ Load tables in real-time using snapshot listener
//     */
//    private void loadTables() {
//        showLoading(true);
//
//        db.collection("tables")
//                .addSnapshotListener((value, error) -> {
//
//                    if (error != null) {
//                        showLoading(false);
//                        Toast.makeText(getContext(),
//                                "Error loading tables: " + error.getMessage(),
//                                Toast.LENGTH_SHORT).show();
//                        return;
//                    }
//
//                    tableList.clear();   // ⭐ clear old list
//
//                    if (value != null) {
//                        for (QueryDocumentSnapshot doc : value) {
//                            Table table = doc.toObject(Table.class);
//                            table.setId(doc.getId());  // ⭐ save Firestore document ID
//                            tableList.add(table);
//                        }
//                    }
//
//                    adapter.setTables(tableList);  // ⭐ update RecyclerView
//                    showLoading(false);
//
//                    // ⭐ show empty UI if no tables
//                    if (tableList.isEmpty()) {
//                        tvEmptyState.setVisibility(View.VISIBLE);
//                        recyclerView.setVisibility(View.GONE);
//                    } else {
//                        tvEmptyState.setVisibility(View.GONE);
//                        recyclerView.setVisibility(View.VISIBLE);
//                    }
//                });
//    }
//
//    /**
//     * ⭐ Show or hide progress bar
//     */
//    private void showLoading(boolean show) {
//        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
//        recyclerView.setVisibility(show ? View.GONE : View.VISIBLE);
//    }
//
//    /**
//     * ⭐ Edit table clicked
//     */
////    @Override
////    public void onEditClick(Table table) {
////        AddTableFragment dialog = AddTableFragment.newInstance(table); // ⭐ pass table to edit
////        dialog.show(getChildFragmentManager(), "AddTableDialog");
////    }
//
//    /**
//     * ⭐ Delete table clicked
//     */
//    @Override
//    public void onDeleteClick(Table table) {
//        if (!isAdded()) return;
//
//        new AlertDialog.Builder(requireContext())
//                .setTitle("Delete Table")
//                .setMessage("Are you sure you want to delete " + table.getTableName() + "?")
//                .setPositiveButton("Delete", (dialog, which) -> {
//
//                    if (table.getId() == null || table.getId().isEmpty()) {
//                        Toast.makeText(getContext(), "Table ID not found", Toast.LENGTH_SHORT).show();
//                        return;
//                    }
//
//                    db.collection("tables")
//                            .document(table.getId())
//                            .delete()
//                            .addOnSuccessListener(aVoid ->
//                                    Toast.makeText(getContext(), "Table deleted successfully",
//                                            Toast.LENGTH_SHORT).show())
//                            .addOnFailureListener(e ->
//                                    Toast.makeText(getContext(), "Error deleting table: "
//                                            + e.getMessage(), Toast.LENGTH_SHORT).show());
//                })
//                .setNegativeButton("Cancel", null)
//                .show();
//    }
//}

package com.example.kitchnet.Admin;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.kitchnet.R;
import com.example.kitchnet.adapters.TableAdapter;
import com.example.kitchnet.models.Table;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.List;

public class TableFragment extends Fragment implements TableAdapter.OnTableDeleteListener {

    private RecyclerView recyclerView;
    private TableAdapter adapter;
    private FloatingActionButton fabAddTable;
    private ProgressBar progressBar;
    private TextView tvEmptyState;
    private FirebaseFirestore db;
    private List<Table> tableList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_table, container, false);

        initViews(view);
        setupRecyclerView();
        setupFirestore();
        loadTables();

        return view;
    }

    private void initViews(View view) {
        recyclerView = view.findViewById(R.id.recyclerViewTables);
        fabAddTable = view.findViewById(R.id.fabAddTable);
        progressBar = view.findViewById(R.id.progressBar);
        tvEmptyState = view.findViewById(R.id.tvEmptyState);

        fabAddTable.setOnClickListener(v -> openAddTableDialog());
    }

    private void setupRecyclerView() {
        adapter = new TableAdapter(this);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(adapter);
    }

    private void setupFirestore() {
        db = FirebaseFirestore.getInstance();
    }

    private void loadTables() {
        showLoading(true);

        db.collection("tables")
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        showLoading(false);
                        Toast.makeText(getContext(),
                                "Error loading tables: " + error.getMessage(),
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    tableList.clear();

                    if (value != null) {
                        for (QueryDocumentSnapshot doc : value) {
                            Table table = doc.toObject(Table.class);
                            table.setId(doc.getId());
                            tableList.add(table);
                        }
                    }

                    adapter.setTables(tableList);
                    showLoading(false);
                    updateEmptyState();
                });
    }

    private void openAddTableDialog() {
        AddTableFragment dialog = AddTableFragment.newInstance(null);
        dialog.show(getChildFragmentManager(), "AddTableDialog");
    }

    @Override
    public void onDeleteClick(Table table) {
        if (!isAdded()) return;

        new AlertDialog.Builder(requireContext())
                .setTitle("Delete Table")
                .setMessage("Are you sure you want to delete " + table.getTableName() + "?")
                .setPositiveButton("Delete", (dialog, which) -> deleteTable(table))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteTable(Table table) {
        if (table.getId() == null || table.getId().isEmpty()) {
            Toast.makeText(getContext(), "Table ID not found", Toast.LENGTH_SHORT).show();
            return;
        }

        db.collection("tables")
                .document(table.getId())
                .delete()
                .addOnSuccessListener(aVoid ->
                        Toast.makeText(getContext(), "Table deleted successfully",
                                Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e ->
                        Toast.makeText(getContext(), "Error deleting table: "
                                + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        recyclerView.setVisibility(show ? View.GONE : View.VISIBLE);
    }

    private void updateEmptyState() {
        if (tableList.isEmpty()) {
            tvEmptyState.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            tvEmptyState.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }
}