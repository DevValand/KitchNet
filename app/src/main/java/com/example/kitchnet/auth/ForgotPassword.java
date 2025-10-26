package com.example.kitchnet.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.kitchnet.R;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class ForgotPassword extends AppCompatActivity {

    private TextInputEditText etEmail;
    private Button btnReset;
    private ProgressBar progressBar;
    private FirebaseAuth auth;
    private DatabaseReference dbRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_forgot_password);

        // Initialize Firebase
        auth = FirebaseAuth.getInstance();
        dbRef = FirebaseDatabase.getInstance().getReference("Users");

        // Initialize UI
        etEmail = findViewById(R.id.etForgotPassEmail);
        btnReset = findViewById(R.id.btnReset);
        progressBar = findViewById(R.id.progressBar);
        ImageButton btnBack = findViewById(R.id.btnBack);

        // Back button
        btnBack.setOnClickListener(v -> {
            startActivity(new Intent(ForgotPassword.this, LogIn.class));
            finish();
        });

        // Reset password button
        btnReset.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();

            if (email.isEmpty()) {
                Toast.makeText(ForgotPassword.this, "Please enter your email", Toast.LENGTH_SHORT).show();
                return;
            }

            progressBar.setVisibility(View.VISIBLE);

            // Check if email exists in Firebase Realtime DB
            dbRef.get().addOnCompleteListener(task -> {
                progressBar.setVisibility(View.GONE);
                if (task.isSuccessful()) {
                    boolean emailExists = false;
                    for (DataSnapshot snapshot : task.getResult().getChildren()) {
                        String userEmail = snapshot.child("email").getValue(String.class);
                        if (email.equals(userEmail)) {
                            emailExists = true;
                            break;
                        }
                    }

                    if (emailExists) {
                        progressBar.setVisibility(View.VISIBLE);
                        auth.sendPasswordResetEmail(email)
                                .addOnCompleteListener(resetTask -> {
                                    progressBar.setVisibility(View.GONE);
                                    if (resetTask.isSuccessful()) {
                                        Toast.makeText(ForgotPassword.this,
                                                "Password reset link sent to your email", Toast.LENGTH_LONG).show();
                                        startActivity(new Intent(ForgotPassword.this, LogIn.class));
                                        finish();
                                    } else {
                                        Toast.makeText(ForgotPassword.this,
                                                "Error: " + resetTask.getException().getMessage(), Toast.LENGTH_SHORT).show();
                                    }
                                });
                    } else {
                        Toast.makeText(ForgotPassword.this,
                                "This email is not registered", Toast.LENGTH_SHORT).show();
                    }

                } else {
                    Toast.makeText(ForgotPassword.this,
                            "Error fetching users: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                }
            });

        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}
