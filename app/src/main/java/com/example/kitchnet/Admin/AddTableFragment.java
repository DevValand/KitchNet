package com.example.kitchnet.Admin;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;

import com.example.kitchnet.R;
import com.example.kitchnet.models.Table;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class AddTableFragment extends DialogFragment {

    private static final String ARG_TABLE = "table";

    private EditText etTableName, etSeatingCapacity;
    private Spinner spinnerCategory, spinnerStatus;
    private Button btnSubmit;
    private ImageButton btnBack;
    private TextView tvTitle;
    private FirebaseFirestore db;
    private Table editingTable;
    private boolean isEditMode = false;

    public static AddTableFragment newInstance(Table table) {
        AddTableFragment fragment = new AddTableFragment();
        Bundle args = new Bundle();
        if (table != null) {
            args.putSerializable(ARG_TABLE, table);
        }
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            editingTable = (Table) getArguments().getSerializable(ARG_TABLE);
            isEditMode = editingTable != null;
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_add_table, container, false);

        initViews(view);
        setupSpinners();
        setupFirestore();

        if (isEditMode) {
            loadTableData();
        }

        return view;
    }

    private void initViews(View view) {
        etTableName = view.findViewById(R.id.etTableName);
        etSeatingCapacity = view.findViewById(R.id.etSeatingCapacity);
        spinnerCategory = view.findViewById(R.id.spinnerCategory);
        spinnerStatus = view.findViewById(R.id.spinnerStatus);
        btnSubmit = view.findViewById(R.id.btnSubmit);
        btnBack = view.findViewById(R.id.btnBack);
        tvTitle = view.findViewById(R.id.tvTitle);

        btnBack.setOnClickListener(v -> dismiss());
        btnSubmit.setOnClickListener(v -> saveTable());

        if (isEditMode) {
            tvTitle.setText("Edit Table");
            btnSubmit.setText("Update Table");
        }
    }

    private void setupSpinners() {
        // Category Spinner
        String[] categories = {"Inside", "Outside"};
        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                categories
        );
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(categoryAdapter);

        // Status Spinner
        String[] statuses = {"Available", "Occupied", "Reserved"};
        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                statuses
        );
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerStatus.setAdapter(statusAdapter);
    }

    private void setupFirestore() {
        db = FirebaseFirestore.getInstance();
    }

    private void loadTableData() {
        if (editingTable != null) {
            etTableName.setText(editingTable.getTableName());
            etSeatingCapacity.setText(String.valueOf(editingTable.getSeatingCapacity()));

            // Set category spinner
            if (editingTable.getCategory().equals("Inside")) {
                spinnerCategory.setSelection(0);
            } else {
                spinnerCategory.setSelection(1);
            }

            // Set status spinner
            String status = editingTable.getStatus();
            if (status.equals("Available")) {
                spinnerStatus.setSelection(0);
            } else if (status.equals("Occupied")) {
                spinnerStatus.setSelection(1);
            } else {
                spinnerStatus.setSelection(2);
            }
        }
    }

    private void saveTable() {
        String tableName = etTableName.getText().toString().trim();
        String seatingCapacityStr = etSeatingCapacity.getText().toString().trim();
        String category = spinnerCategory.getSelectedItem().toString();
        String status = spinnerStatus.getSelectedItem().toString();

        // Validation
        if (TextUtils.isEmpty(tableName)) {
            etTableName.setError("Please enter table name");
            etTableName.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(seatingCapacityStr)) {
            etSeatingCapacity.setError("Please enter seating capacity");
            etSeatingCapacity.requestFocus();
            return;
        }

        int seatingCapacity;
        try {
            seatingCapacity = Integer.parseInt(seatingCapacityStr);
            if (seatingCapacity <= 0) {
                etSeatingCapacity.setError("Capacity must be greater than 0");
                etSeatingCapacity.requestFocus();
                return;
            }
        } catch (NumberFormatException e) {
            etSeatingCapacity.setError("Please enter a valid number");
            etSeatingCapacity.requestFocus();
            return;
        }

        btnSubmit.setEnabled(false);

        Map<String, Object> tableData = new HashMap<>();
        tableData.put("tableName", tableName);
        tableData.put("category", category);
        tableData.put("seatingCapacity", seatingCapacity);
        tableData.put("status", status);

        if (isEditMode && editingTable != null) {
            // Update existing table
            db.collection("tables")
                    .document(editingTable.getId())
                    .update(tableData)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(getContext(), "Table updated successfully",
                                Toast.LENGTH_SHORT).show();
                        dismiss();
                    })
                    .addOnFailureListener(e -> {
                        btnSubmit.setEnabled(true);
                        Toast.makeText(getContext(), "Error updating table: " + e.getMessage(),
                                Toast.LENGTH_SHORT).show();
                    });
        } else {
            // Add new table
            db.collection("tables")
                    .add(tableData)
                    .addOnSuccessListener(documentReference -> {
                        Toast.makeText(getContext(), "Table added successfully",
                                Toast.LENGTH_SHORT).show();
                        dismiss();
                    })
                    .addOnFailureListener(e -> {
                        btnSubmit.setEnabled(true);
                        Toast.makeText(getContext(), "Error adding table: " + e.getMessage(),
                                Toast.LENGTH_SHORT).show();
                    });
        }
    }
}