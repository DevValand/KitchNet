package com.example.kitchnet.Admin;

import android.content.Intent;
import android.os.Bundle;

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
import com.google.firebase.firestore.DocumentChange;


import java.util.ArrayList;
import java.util.List;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link ItemsFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class ItemsFragment extends Fragment {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    public ItemsFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment ItemsFragment.
     */
    // TODO: Rename and change types and number of parameters

    private RecyclerView recyclerItems;
    private MenuItemAdapter adapter;
    private List<MenuItem> itemList;
    private FirebaseFirestore db;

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

    FloatingActionButton btnAddItem;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_items, container, false);
        recyclerItems = view.findViewById(R.id.recyclerItems);
        recyclerItems.setLayoutManager(new LinearLayoutManager(getContext()));

        btnAddItem = view.findViewById(R.id.btnAddItem);

        db = FirebaseFirestore.getInstance();
        itemList = new ArrayList<>();
        adapter = new MenuItemAdapter(getContext(), itemList);
        recyclerItems.setAdapter(adapter);

        // Listen for Firestore updates
        db.collection("menu_items").addSnapshotListener((value, error) -> {
            if (error != null || value == null) return;

            itemList.clear();
            for (DocumentChange dc : value.getDocumentChanges()) {
                if (dc.getType() == DocumentChange.Type.ADDED) {
                    itemList.add(dc.getDocument().toObject(MenuItem.class));
                }
            }
            adapter.notifyDataSetChanged();
        });

        // Add button click
        btnAddItem.setOnClickListener(v -> {
            Intent intent = new Intent(getContext(), AddMenuItemActivity.class);
            startActivity(intent);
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
                        if (item != null) item.setId(doc.getId());
                        itemList.add(item);
                    }
                    adapter.notifyDataSetChanged();
                });
    }
}