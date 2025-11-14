package com.example.kitchnet.common;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.example.kitchnet.R;
import com.example.kitchnet.auth.ChangePasswordFragment;
import com.example.kitchnet.auth.LogIn;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link SettingsFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class SettingsFragment extends Fragment {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    public SettingsFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment SettingsFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static SettingsFragment newInstance(String param1, String param2) {
        SettingsFragment fragment = new SettingsFragment();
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
        mAuth = FirebaseAuth.getInstance(); // ✅ initialize FirebaseAuth
    }

    private LinearLayout btnLogOut, roleBaseSettingSec;
    private LinearLayout btnEditProfile,btnChangePassword; // ✅ ADDED
    private FirebaseAuth mAuth;
    private DatabaseReference dbRef;
    private TextView tvuserName, tvroleName, tvroleSettingHead;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        // ✅ Inflate the layout first
        View view = inflater.inflate(R.layout.fragment_settings, container, false);

        // ✅ Then find the view
        btnLogOut = view.findViewById(R.id.btnLogOut);
        btnEditProfile = view.findViewById(R.id.btnEditProfile);

        tvuserName = view.findViewById(R.id.userName);
        tvroleName = view.findViewById(R.id.roleName);
        roleBaseSettingSec = view.findViewById(R.id.roleBaseSettingSec);
        tvroleSettingHead = view.findViewById(R.id.roleSettingHead);
        btnChangePassword = view.findViewById(R.id.btnChangePassword);

        btnChangePassword.setOnClickListener(v -> {
            ChangePasswordFragment dialog = new ChangePasswordFragment();
            dialog.show(getChildFragmentManager(), "ChangePasswordDialog");
        });

        btnEditProfile.setOnClickListener(v -> {
            EditProfileFragment dialog = new EditProfileFragment();
            dialog.show(getChildFragmentManager(), "EditProfileDialog");
        });



        // 🔹 Show email from Firebase user
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {
//            tvuserName.setText(user.getEmail().split("@")[0]);
            loadUserRole(user.getUid());
        }

        // ✅ Set the click listener
        btnLogOut.setOnClickListener(v -> showLogoutDialog());

        return view;
    }

    private void loadUserRole(String uid) {
        dbRef = FirebaseDatabase.getInstance().getReference("Users").child(uid);

        dbRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String role = snapshot.child("role").getValue(String.class);
                    tvroleName.setText("Role: " + role);
                    tvroleSettingHead.setText(role + " Settings");

                    String userName = snapshot.child("username").getValue(String.class);
                    tvuserName.setText(userName);

                    if (roleBaseSettingSec != null) {
                        if (role == null || role.equalsIgnoreCase("admin")) {
                            roleBaseSettingSec.setVisibility(View.VISIBLE);
                        } else if (role.equalsIgnoreCase("manager")) {
                            roleBaseSettingSec.setVisibility(View.GONE);
                        } else if (role.equalsIgnoreCase("chef")) {
                            roleBaseSettingSec.setVisibility(View.GONE);
                        } else {
                            roleBaseSettingSec.setVisibility(View.GONE);
                        }
                    }
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(requireContext(), "Failed to load user role", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Log Out")
                .setMessage("Are you sure you want to log out?")
                .setPositiveButton("Log Out", (dialog, which) -> {
                    performLogout();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void performLogout() {
        if (mAuth != null) {
            mAuth.signOut(); // ✅ Sign out the current Firebase user
        }

        Toast.makeText(requireContext(), "Logged out successfully", Toast.LENGTH_SHORT).show();

        // Navigate to login screen and clear back stack
        Intent intent = new Intent(requireContext(), LogIn.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);

        // Close the dashboard activity (admin / chef / manager)
        requireActivity().finish();
    }
}