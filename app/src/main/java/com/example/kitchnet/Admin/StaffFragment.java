package com.example.kitchnet.Admin;

import android.app.AlertDialog;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.SearchView;
import android.widget.Toast;

import com.example.kitchnet.R;
import com.example.kitchnet.adapters.StaffAdapter;
import com.example.kitchnet.models.User;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link StaffFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class StaffFragment extends Fragment {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    public StaffFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment StaffFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static StaffFragment newInstance(String param1, String param2) {
        StaffFragment fragment = new StaffFragment();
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


    RecyclerView recyclerStaff;
    StaffAdapter staffAdapter;
    List<User> userList = new ArrayList<>();

    DatabaseReference dbRef;
    FirebaseAuth auth;

    List<User> filteredList = new ArrayList<>();
    SearchView searchStaff;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_staff, container, false);

        recyclerStaff = view.findViewById(R.id.recyclerStaff);

        searchStaff = view.findViewById(R.id.searchStaff);


        recyclerStaff.setLayoutManager(new LinearLayoutManager(getContext()));

        dbRef = FirebaseDatabase.getInstance().getReference("Users");
        auth = FirebaseAuth.getInstance();

        staffAdapter = new StaffAdapter(getContext(), userList, user -> confirmDelete(user));
        recyclerStaff.setAdapter(staffAdapter);

        loadUsers();

        setupSearch();

        return view;
    }

    private void loadUsers() {
        dbRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                userList.clear();

                for (DataSnapshot child : snapshot.getChildren()) {
                    User user = child.getValue(User.class);
                    if (user != null)
                        userList.add(user);
                }

                staffAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(DatabaseError error) {}
        });
    }

    private void setupSearch() {

        searchStaff.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                filterUsers(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filterUsers(newText);
                return true;
            }
        });
    }

    private void filterUsers(String text) {
        filteredList.clear();

        for (User user : userList) {
            if (user.getUsername().toLowerCase().contains(text.toLowerCase()) ||
                    user.getEmail().toLowerCase().contains(text.toLowerCase()) ||
                    user.getRole().toLowerCase().contains(text.toLowerCase())) {

                filteredList.add(user);
            }
        }

        staffAdapter.filterList(filteredList);
    }

    private void confirmDelete(User user) {
        new AlertDialog.Builder(getContext())
                .setTitle("Delete User")
                .setMessage("Are you sure you want to delete " + user.getUsername() + "?")
                .setPositiveButton("Delete", (dialog, which) -> deleteUser(user))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteUser(User user) {

        String uid = user.getUid();

        // DELETE FROM REALTIME DB
        dbRef.child(uid).removeValue()
                .addOnSuccessListener(aVoid -> {

                    // DELETE FROM FIREBASE AUTH USING ADMIN SDK (Server)
                    deleteAuthAccount(uid);

                    Toast.makeText(getContext(), "User deleted", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(getContext(), "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }

    private void deleteAuthAccount(String uid) {
        // NOTE: This must be done on server side using Firebase Admin SDK
        // You cannot delete another user directly from Android app.
        // Your server cloud function will handle the actual deletion.

        // Example cloud function call logic (pseudo-code):
        // send UID → Cloud Function → delete user in Firebase Auth

        // For now just log:
        Log.d("DELETE", "Send UID to server to delete: " + uid);
    }

}