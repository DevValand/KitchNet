package com.example.kitchnet.Admin;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.widget.SearchView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.example.kitchnet.R;
import com.example.kitchnet.adapters.MenuItemAdapter;
import com.example.kitchnet.models.MenuItem;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

public class ItemsFragment extends Fragment {

    private RecyclerView recyclerItems;
    private MenuItemAdapter adapter;
    private List<MenuItem> itemList;
    private List<MenuItem> filteredList;
    private FirebaseFirestore db;
    private FloatingActionButton btnAddItem;
    private SearchView searchView;

    private final ActivityResultLauncher<Intent> editItemLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK) {
                    // No manual refresh needed due to SnapshotListener
                }
            });

    public ItemsFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_items, container, false);

        recyclerItems = view.findViewById(R.id.recyclerItems);
        recyclerItems.setLayoutManager(new LinearLayoutManager(getContext()));
        btnAddItem = view.findViewById(R.id.btnAddItem);
        searchView = view.findViewById(R.id.searchView);

        db = FirebaseFirestore.getInstance();
        itemList = new ArrayList<>();
        filteredList = new ArrayList<>();

        adapter = new MenuItemAdapter(getContext(), filteredList, item -> {
            Intent intent = new Intent(getContext(), AddMenuItemActivity.class);
            intent.putExtra("isEditMode", true);
            intent.putExtra("itemId", item.getId());
            intent.putExtra("name", item.getName());
            intent.putExtra("price", item.getPrice());
            intent.putExtra("category", item.getCategory());
            intent.putExtra("description", item.getDescription());
            intent.putExtra("imageUrl", item.getImageUrl());
            editItemLauncher.launch(intent);
        });
        recyclerItems.setAdapter(adapter);

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                filterItems(query);
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filterItems(newText);
                return false;
            }
        });

        btnAddItem.setOnClickListener(v -> {
            Intent intent = new Intent(getContext(), AddMenuItemActivity.class);
            editItemLauncher.launch(intent);
        });

        loadItems();

        return view;
    }

    private void loadItems() {
        db.collection("menu_items")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .addSnapshotListener((value, error) -> {
                    if (error != null) return;

                    itemList.clear();
                    for (DocumentSnapshot doc : value.getDocuments()) {
                        MenuItem item = doc.toObject(MenuItem.class);
                        if (item != null) {
                            item.setId(doc.getId());
                            itemList.add(item);
                        }
                    }

                    filterItems(searchView.getQuery().toString());
                });
    }

    private void filterItems(String query) {
        filteredList.clear();

        if (query == null || query.trim().isEmpty()) {
            filteredList.addAll(itemList);
        } else {
            String lowerCaseQuery = query.toLowerCase().trim();
            for (MenuItem item : itemList) {
                if (item.getName().toLowerCase().contains(lowerCaseQuery) ||
                        item.getCategory().toLowerCase().contains(lowerCaseQuery) ||
                        (item.getDescription() != null &&
                                item.getDescription().toLowerCase().contains(lowerCaseQuery))) {
                    filteredList.add(item);
                }
            }
        }
        adapter.notifyDataSetChanged();
    }
}
