package com.example.kitchnet.common;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.example.kitchnet.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class EditProfileFragment extends DialogFragment {

    private EditText etUsername, etEmail, etMobile;
    private Button btnSave, btnCancel;
    private ProgressBar progressBar;

    private FirebaseAuth mAuth;
    private DatabaseReference dbRef;
    private String uid;

    public EditProfileFragment() {
        // Required empty public constructor
    }

    public static EditProfileFragment newInstance(String param1, String param2) {
        EditProfileFragment fragment = new EditProfileFragment();
        Bundle args = new Bundle();
        args.putString("param1", param1);
        args.putString("param2", param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(DialogFragment.STYLE_NORMAL, R.style.CustomDialog);
        mAuth = FirebaseAuth.getInstance();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_edit_profile, container, false);

        etUsername = view.findViewById(R.id.etEPUserName);
        etEmail = view.findViewById(R.id.etEPemail);
        etMobile = view.findViewById(R.id.etEPmobile);
        btnSave = view.findViewById(R.id.btnSave);
        progressBar = view.findViewById(R.id.progressBar);
        ImageView backButton = view.findViewById(R.id.backButton);

        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {
            uid = user.getUid();
            dbRef = FirebaseDatabase.getInstance().getReference("Users").child(uid);
            loadUserData();
        }

        btnSave.setOnClickListener(v -> updateUserData());

        backButton.setOnClickListener(v -> dismiss());

        return view;
    }

    private void loadUserData() {
        progressBar.setVisibility(View.VISIBLE);

        dbRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                progressBar.setVisibility(View.GONE);
                if (snapshot.exists()) {
                    String username = String.valueOf(snapshot.child("username").getValue());
                    String email = String.valueOf(snapshot.child("email").getValue());
                    String mobile = String.valueOf(snapshot.child("mobile").getValue());

                    etUsername.setText(username != null ? username : "");
                    etEmail.setText(email != null ? email : "");
                    etMobile.setText(mobile != null ? mobile : "");
                } else {
                    Toast.makeText(requireContext(), "User data not found", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(requireContext(), "Failed to load data: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void
    updateUserData() {
        String username = etUsername.getText().toString().trim();
//        String email = etEmail.getText().toString().trim();
        String mobile = etMobile.getText().toString().trim();

        if (TextUtils.isEmpty(username)) {
            etUsername.setError("Enter username");
            return;
        }
/*        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Enter email");
            return;
        }*/
        if (TextUtils.isEmpty(mobile)) {
            etMobile.setError("Enter mobile number");
            return;
        }

        progressBar.setVisibility(View.VISIBLE);

        // Update data in Firebase Database
        dbRef.child("username").setValue(username);
//        dbRef.child("email").setValue(email);
        dbRef.child("mobile").setValue(mobile)
                .addOnCompleteListener(task -> {
                    progressBar.setVisibility(View.GONE);
                    if (task.isSuccessful()) {
                        Toast.makeText(requireContext(), "Profile updated successfully", Toast.LENGTH_SHORT).show();
                        dismiss();
                    } else {
                        Toast.makeText(requireContext(), "Failed to update profile", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
