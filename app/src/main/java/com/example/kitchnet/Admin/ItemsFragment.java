package com.example.kitchnet.Admin;

import android.content.Intent;
import android.os.Bundle;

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

    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    private String mParam1;
    private String mParam2;

    private RecyclerView recyclerItems;
    private MenuItemAdapter adapter;
    private List<MenuItem> itemList;
    private List<MenuItem> filteredList;
    private FirebaseFirestore db;
    private FloatingActionButton btnAddItem;
    private SearchView searchView;

    public ItemsFragment() {
        // Required empty public constructor
    }

    public static ItemsFragment newInstance(String param1, String param2) {
        ItemsFragment fragment = new ItemsFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_items, container, false);

        // Initialize views
        recyclerItems = view.findViewById(R.id.recyclerItems);
        recyclerItems.setLayoutManager(new LinearLayoutManager(getContext()));
        btnAddItem = view.findViewById(R.id.btnAddItem);
        searchView = view.findViewById(R.id.searchView);

        // Initialize Firebase and lists
        db = FirebaseFirestore.getInstance();
        itemList = new ArrayList<>();
        filteredList = new ArrayList<>();

        // Set up adapter with filtered list
        adapter = new MenuItemAdapter(getContext(), filteredList);
        recyclerItems.setAdapter(adapter);

        // Set up SearchView listener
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

        // Add button click
        btnAddItem.setOnClickListener(v -> {
            Intent intent = new Intent(getContext(), AddMenuItemActivity.class);
            startActivity(intent);
        });

        // Load items from Firestore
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

                    // Apply current search filter
                    filterItems(searchView.getQuery().toString());
                });
    }

    private void filterItems(String query) {
        filteredList.clear();

        if (query == null || query.trim().isEmpty()) {
            // Show all items if search is empty
            filteredList.addAll(itemList);
        } else {
            // Filter items based on search query
            String lowerCaseQuery = query.toLowerCase().trim();

            for (MenuItem item : itemList) {
                // Search in name, category, and description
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
