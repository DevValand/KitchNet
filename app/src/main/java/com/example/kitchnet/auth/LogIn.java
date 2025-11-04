package com.example.kitchnet.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.Html;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.kitchnet.Admin.AdminDashboardActivity;
import com.example.kitchnet.Chef.ChefDashboardActivity;
import com.example.kitchnet.Manager.ManagerDashboardActivity;
import com.example.kitchnet.R;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.Objects;

import com.example.kitchnet.models.User;

public class LogIn extends AppCompatActivity {

    private FirebaseAuth auth;
    private DatabaseReference dbRef;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_log_in);
        changeStatusBarColor("#39e079");

        // Initialize Firebase
        auth = FirebaseAuth.getInstance();
        dbRef = FirebaseDatabase.getInstance().getReference("Users");

        TextInputEditText etLogin = findViewById(R.id.etLogIn);
        TextInputEditText etPassword = findViewById(R.id.etPassword);
        Button btnLogin = findViewById(R.id.loginBtn);
        progressBar = findViewById(R.id.progressBar);

        // ✅ Auto-login check
        if (auth.getCurrentUser() != null) {
            String uid = auth.getCurrentUser().getUid();
            dbRef.child(uid).get().addOnSuccessListener(snapshot -> {
                if (snapshot.exists()) {
                    String role = snapshot.child("role").getValue(String.class);
                    String username = snapshot.child("username").getValue(String.class);
                    openDashboard(role, username);
                }
            });
            return;
        }

        // ✅ Login button click
        btnLogin.setOnClickListener(v -> {
            String loginInput = Objects.requireNonNull(etLogin.getText()).toString().trim();
            String password = Objects.requireNonNull(etPassword.getText()).toString().trim();

            if (loginInput.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please enter credentials", Toast.LENGTH_SHORT).show();
                return;
            }

            progressBar.setVisibility(View.VISIBLE);

            if (loginInput.contains("@")) {
                // Login with email directly
                signInWithEmail(loginInput, password);
            } else {
                // Login with username → find email first
                dbRef.get().addOnSuccessListener(snapshot -> {
                    boolean found = false;
                    for (DataSnapshot userSnap : snapshot.getChildren()) {
                        User user = userSnap.getValue(User.class);
                        if (user != null && user.username.equals(loginInput)) {
                            found = true;
                            signInWithEmail(user.email, password);
                            break;
                        }
                    }
                    if (!found) {
                        progressBar.setVisibility(View.GONE);
                        Toast.makeText(this, "Username not found", Toast.LENGTH_SHORT).show();
                    }
                }).addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
            }
        });

        // ✅ SignUp link
        Button openSignUpPage = findViewById(R.id.signupLink);
        String signUpText = "New User? <font color='#39e079'>Sign Up</font>";
        openSignUpPage.setText(Html.fromHtml(signUpText));
        openSignUpPage.setOnClickListener(v -> {
            startActivity(new Intent(LogIn.this, SignUp.class));
        });

        // ✅ Forgot Password link
        Button openForgotPage = findViewById(R.id.forgotLink);
        openForgotPage.setOnClickListener(v -> {
            startActivity(new Intent(LogIn.this, ForgotPassword.class));
        });

        // ✅ Layout insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    // ✅ Function to set status bar color
    private void changeStatusBarColor(String colorCode) {
        Window window = getWindow();
        window.setFlags(WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS, WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS);
        window.setStatusBarColor(android.graphics.Color.parseColor(colorCode));
    }

    // ✅ Email login logic
    private void signInWithEmail(String email, String password) {
        auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    progressBar.setVisibility(View.GONE);
                    if (task.isSuccessful()) {
                        String uid = auth.getCurrentUser().getUid();
                        dbRef.child(uid).get().addOnSuccessListener(snapshot -> {
                            if (snapshot.exists()) {
                                String username = snapshot.child("username").getValue(String.class);
                                String role = snapshot.child("role").getValue(String.class);
                                Toast.makeText(this, "Welcome " + username, Toast.LENGTH_SHORT).show();
                                openDashboard(role, username);
                            } else {
                                Toast.makeText(this, "User data not found", Toast.LENGTH_SHORT).show();
                            }
                        }).addOnFailureListener(e ->
                                Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                        );
                    } else {
                        Toast.makeText(this, "Login Failed: " +
                                Objects.requireNonNull(task.getException()).getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    // ✅ Redirect user by role using only if–else
    private void openDashboard(String role, String username) {
        Intent intent;
        if (role == null) {
            Toast.makeText(this, "Role not assigned", Toast.LENGTH_SHORT).show();
            return;
        }

        role = role.toLowerCase();

        switch (role) {
            case "admin":
                intent = new Intent(LogIn.this, AdminDashboardActivity.class);
                break;
            case "manager":
                intent = new Intent(LogIn.this, ManagerDashboardActivity.class);
                break;
            case "chef":
                intent = new Intent(LogIn.this, ChefDashboardActivity.class);
                break;
            default:
                Toast.makeText(this, "Unknown role: " + role, Toast.LENGTH_SHORT).show();
                return;
        }

        intent.putExtra("username", username);
        startActivity(intent);
        finish();
    }
}
