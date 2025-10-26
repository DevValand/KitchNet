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
import com.example.kitchnet.R;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.Objects;

import models.User;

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


        auth = FirebaseAuth.getInstance();
        dbRef = FirebaseDatabase.getInstance().getReference("Users");

        TextInputEditText etLogin = findViewById(R.id.etLogIn);
        TextInputEditText etPassword = findViewById(R.id.etPassword);
        Button btnLogin = findViewById(R.id.loginBtn);
        progressBar = findViewById(R.id.progressBar);

        // If user is already logged in, go directly to MainActivity
        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            Intent intent = new Intent(LogIn.this, AdminDashboardActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK); // Prevent back
            startActivity(intent);
            finish();
            return;
        }


        // Login button click
        btnLogin.setOnClickListener(v -> {

            String loginInput = Objects.requireNonNull(etLogin.getText()).toString().trim();
            String password = Objects.requireNonNull(etPassword.getText()).toString().trim();

            if (loginInput.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please enter credentials", Toast.LENGTH_SHORT).show();
                return;
            }

            if (loginInput.contains("@")) {
                // Login with email
                signInWithEmail(loginInput, password);
            } else {
                // Login with username → find email first
                dbRef.get().addOnSuccessListener(snapshot -> {
                    boolean found = false;
                    for (DataSnapshot userSnap : snapshot.getChildren()) {
                        User user = userSnap.getValue(User.class);
                        if (user != null && user.username.equals(loginInput)) {
                            progressBar.setVisibility(View.VISIBLE);
                            signInWithEmail(user.email, password);
                            found = true;
                            break;
                        }
                    }
                    if (!found) {
                        Toast.makeText(this, "Username not found", Toast.LENGTH_SHORT).show();
                    }
                }).addOnFailureListener(e ->
                        Toast.makeText(this, "Error fetching users: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
            }
        });


//        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);

        Button openSignUpPage = findViewById(R.id.signupLink);

        String signUpText = "New User? <font color='#39e079'>Sign Up </font>";

        openSignUpPage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Intent to open SecondActivity
                Intent intent = new Intent(LogIn.this, SignUp.class);
                startActivity(intent);
            }
        });
        openSignUpPage.setText(Html.fromHtml(signUpText));

        Button openForgotPage = findViewById(R.id.forgotLink);
        openForgotPage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Intent to open SecondActivity
                Intent intent = new Intent(LogIn.this, ForgotPassword.class);
                startActivity(intent);
            }
        });


        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void changeStatusBarColor(String colorCode) {
        // Set the status bar color
        Window window = getWindow();
        window.setFlags(WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS, WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS);  // Optional: This will allow your layout to extend behind the status bar
        window.setStatusBarColor(android.graphics.Color.parseColor(colorCode));  // Set the color here
    }

    private void signInWithEmail(String email, String password) {
        auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    progressBar.setVisibility(View.GONE);
                    if (task.isSuccessful()) {
                        String uid = auth.getCurrentUser().getUid();

                        dbRef.child(uid).get().addOnSuccessListener(snapshot -> {
                            if (snapshot.exists()) {
                                String username = snapshot.child("username").getValue(String.class);
//                                String role = snapshot.child("role").getValue(String.class);

                                Toast.makeText(this, "Welcome " + username, Toast.LENGTH_SHORT).show();

                                Intent i = new Intent(LogIn.this, AdminDashboardActivity.class);
                                i.putExtra("username", username);
//                                i.putExtra("role", role);
                                startActivity(i);
                                finish();
                            } else {
                                Toast.makeText(this, "User data not found", Toast.LENGTH_SHORT).show();
                            }
                        });

                    } else {
                        Toast.makeText(this, "Login Failed: " +
                                Objects.requireNonNull(task.getException()).getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });

    }
}