package com.example.kitchnet.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.Html;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.kitchnet.R;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.Objects;

import com.example.kitchnet.models.User;

public class SignUp extends AppCompatActivity {

    private ProgressBar progressBar;
    private FirebaseAuth auth;
    private DatabaseReference dbRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_sign_up);

        // Back button
        ImageButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> {
            Intent intent = new Intent(SignUp.this, IntroScreen.class);
            startActivity(intent);
            finish();
        });

        // UI Elements
        TextInputEditText etUsername = findViewById(R.id.etUsername);
        TextInputEditText etEmail = findViewById(R.id.etEmail);
        TextInputEditText etMobile = findViewById(R.id.etMobileNo);
        TextInputEditText etPassword = findViewById(R.id.etPassword);
        TextInputEditText etConfirmPassword = findViewById(R.id.etConfirmPassword);
        Button btnSignup = findViewById(R.id.signupbtn);
        progressBar = findViewById(R.id.progressBar);

        // Dropdown list
        AutoCompleteTextView roleDropdown = findViewById(R.id.roleDropdown);
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, R.array.user_roles, android.R.layout.simple_dropdown_item_1line);
        roleDropdown.setAdapter(adapter);


        auth = FirebaseAuth.getInstance();
        dbRef = FirebaseDatabase.getInstance().getReference("Users");



        // ------------------ SIGN UP BUTTON ------------------
        btnSignup.setOnClickListener(v -> {
            String username = Objects.requireNonNull(etUsername.getText()).toString().trim();
            String mobile = Objects.requireNonNull(etMobile.getText()).toString().trim();
            String email = Objects.requireNonNull(etEmail.getText()).toString().trim();
            String password = Objects.requireNonNull(etPassword.getText()).toString().trim();
            String confirmPassword = Objects.requireNonNull(etConfirmPassword.getText()).toString().trim();
            String selectedRole = roleDropdown.getText().toString().trim();


            // Validation
            if (username.isEmpty() || mobile.isEmpty() || email.isEmpty() ||
                    password.isEmpty() || confirmPassword.isEmpty()) {
                Toast.makeText(SignUp.this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            } else if (selectedRole.isEmpty()) {
                Toast.makeText(SignUp.this, "Please select a role", Toast.LENGTH_SHORT).show();
                return;
            } else if (!password.equals(confirmPassword)) {
                Toast.makeText(SignUp.this, "Passwords do not match", Toast.LENGTH_SHORT).show();
                return;
            } else if (!isValidPassword(password)) {
                Toast.makeText(SignUp.this, "Password must be 8–20 chars with letters, numbers & symbols.", Toast.LENGTH_LONG).show();
                return;
            }

            progressBar.setVisibility(View.VISIBLE);


            progressBar.setVisibility(View.VISIBLE);
            progressBar.setVisibility(View.VISIBLE);

            // Step 1 — Check if username or mobile already exists
            dbRef.get().addOnSuccessListener(snapshot -> {
                boolean exists = false;
                for (DataSnapshot userSnap : snapshot.getChildren()) {
                    User user = userSnap.getValue(User.class);
                    if (user != null && (user.username.equalsIgnoreCase(username) || user.mobile.equals(mobile))) {
                        exists = true;
                        break;
                    }
                }

                if (exists) {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Username or mobile number already registered!", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Step 2 — Create Firebase Authentication account
                auth.createUserWithEmailAndPassword(email, password)
                        .addOnCompleteListener(task -> {
                            if (task.isSuccessful()) {
                                FirebaseUser firebaseUser = auth.getCurrentUser();
                                if (firebaseUser == null) {
                                    progressBar.setVisibility(View.GONE);
                                    Toast.makeText(this, "Unexpected error: Firebase user null", Toast.LENGTH_SHORT).show();
                                    return;
                                }

                                String uid = firebaseUser.getUid();
                                // Default role set to pending (until admin approval)
                                User newUser = new User(username, mobile, email, selectedRole);

                                // Step 3 — Save user data to Firebase Realtime Database
                                dbRef.child(uid).setValue(newUser)
                                        .addOnSuccessListener(aVoid -> {
                                            // Step 4 — Send email verification
                                            firebaseUser.sendEmailVerification()
                                                    .addOnSuccessListener(a -> {
                                                        progressBar.setVisibility(View.GONE);
                                                        Toast.makeText(this,
                                                                "Signup successful! Please verify your email.\nWaiting for admin approval.",
                                                                Toast.LENGTH_LONG).show();

                                                        // Logout user until verified & approved
                                                        auth.signOut();
                                                        startActivity(new Intent(this, LogIn.class));
                                                        finish();
                                                    })
                                                    .addOnFailureListener(e -> {
                                                        progressBar.setVisibility(View.GONE);
                                                        Toast.makeText(this, "Email verification failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                                    });
                                        })
                                        .addOnFailureListener(e -> {
                                            progressBar.setVisibility(View.GONE);
                                            Toast.makeText(this, "Database error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                        });

                            } else {
                                progressBar.setVisibility(View.GONE);
                                Toast.makeText(this, "Signup Failed: " +
                                        Objects.requireNonNull(task.getException()).getMessage(), Toast.LENGTH_SHORT).show();
                            }
                        });
            }).addOnFailureListener(e -> {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(this, "Database error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            });
        });

        // ------------------ AGREEMENT TEXTS ------------------
        TextView agreements = findViewById(R.id.agreements);
        Button logInLink = findViewById(R.id.logInLink);

        String fullText = "By signing up, you agree to our <br> <font color='#39e079'>Terms of Service</font> and <font color='#39e079'>Privacy Policy</font>";
        String logInText = "Already have an account? <font color='#39e079'>Login</font>";

        agreements.setText(Html.fromHtml(fullText));
        logInLink.setText(Html.fromHtml(logInText));

        logInLink.setOnClickListener(v -> {
            Intent intent = new Intent(SignUp.this, LogIn.class);
            startActivity(intent);
        });

        // Handle insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    // ------------------ PASSWORD VALIDATION ------------------
    private boolean isValidPassword(String password) {
        // Must contain at least one letter, one number, one special char, 8–20 length
        String passwordPattern = "^(?=.*[A-Za-z])(?=.*\\d)(?=.*[@$!%*#?&])[A-Za-z\\d@$!%*#?&]{8,20}$";
        return password.matches(passwordPattern);
    }
}
