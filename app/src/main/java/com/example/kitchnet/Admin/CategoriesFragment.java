package com.example.kitchnet.Admin;

import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;

import com.example.kitchnet.R;
import com.example.kitchnet.adapters.CategoryAdapter;
import com.example.kitchnet.models.Category;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CategoriesFragment extends Fragment {

    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    private String mParam1;
    private String mParam2;

    private RecyclerView recyclerCategories;
    private CategoryAdapter adapter;
    private List<Category> categoryList;
    private FirebaseFirestore db;
    private ProgressBar progressBar;

    public CategoriesFragment() {
        // Required empty public constructor
    }

    public static CategoriesFragment newInstance(String param1, String param2) {
        CategoriesFragment fragment = new CategoriesFragment();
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
        View view = inflater.inflate(R.layout.fragment_categories, container, false);

        // Initialize views
        recyclerCategories = view.findViewById(R.id.recyclerCategories);
        progressBar = view.findViewById(R.id.progressBar);

        // Set up RecyclerView with GridLayoutManager (2 columns)
        recyclerCategories.setLayoutManager(new GridLayoutManager(getContext(), 1));

        // Initialize Firebase and list
        db = FirebaseFirestore.getInstance();
        categoryList = new ArrayList<>();

        // Set up adapter
        adapter = new CategoryAdapter(getContext(),  categoryList);
        recyclerCategories.setAdapter(adapter);

        // Load categories with item counts
        loadCategoriesWithCounts();

        return view;
    }

    private void loadCategoriesWithCounts() {
        progressBar.setVisibility(View.VISIBLE);

        db.collection("menu_items")
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        progressBar.setVisibility(View.GONE);
                        return;
                    }

                    // Count items per category
                    Map<String, Integer> categoryCounts = new HashMap<>();
                    categoryCounts.put("Starter", 0);
                    categoryCounts.put("Main Course", 0);
                    categoryCounts.put("Dessert", 0);
                    categoryCounts.put("Beverages", 0);

                    if (value != null) {
                        for (QueryDocumentSnapshot doc : value) {
                            String category = doc.getString("category");
                            if (category != null && categoryCounts.containsKey(category)) {
                                categoryCounts.put(category, categoryCounts.get(category) + 1);
                            }
                        }
                    }

                    // Update category list
                    categoryList.clear();
                    categoryList.add(new Category("Starter", categoryCounts.get("Starter"), R.drawable.ic_menu));
                    categoryList.add(new Category("Main Course", categoryCounts.get("Main Course"), R.drawable.ic_maincourse));
                    categoryList.add(new Category("Desserts", categoryCounts.get("Dessert"), R.drawable.ic_dessert));
                    categoryList.add(new Category("Beverages", categoryCounts.get("Beverages"), R.drawable.ic_beverages));

                    adapter.notifyDataSetChanged();
                    progressBar.setVisibility(View.GONE);
                });
    }
}