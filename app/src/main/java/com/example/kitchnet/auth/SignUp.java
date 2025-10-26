package com.example.kitchnet.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.Html;
import android.view.View;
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
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.Calendar;
import java.util.Objects;

import models.User;

public class SignUp extends AppCompatActivity {
    private ProgressBar progressBar;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_sign_up);

        ImageButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> {
            Intent intent = new Intent(SignUp.this, IntroScreen.class);
            startActivity(intent);
            finish();
        });

//        Authentication
        TextInputEditText etUsername = findViewById(R.id.etUsername);
        TextInputEditText etEmail = findViewById(R.id.etEmail);
        TextInputEditText etMobile = findViewById(R.id.etMobileNo);
        TextInputEditText etPassword = findViewById(R.id.etPassword);
        TextInputEditText etConfirmPassword = findViewById(R.id.etConfirmPassword);
        Button btnSignup = findViewById(R.id.signupbtn);
        progressBar = findViewById(R.id.progressBar);


        btnSignup.setOnClickListener(v -> {
            String username = Objects.requireNonNull(etUsername.getText()).toString().trim();
            String mobile = Objects.requireNonNull(etMobile.getText()).toString().trim();
            String email = Objects.requireNonNull(etEmail.getText()).toString().trim();
            String password = Objects.requireNonNull(etPassword.getText()).toString().trim();
            String confirmPassword = Objects.requireNonNull(etConfirmPassword.getText()).toString().trim();

            if (username.isEmpty() || mobile.isEmpty() || email.isEmpty() ||
                    password.isEmpty() || confirmPassword.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!password.equals(confirmPassword)) {
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!isValidPassword(password)) {
                Toast.makeText(this, "Password: 8–20 chars, include letter, number & symbol.", Toast.LENGTH_LONG).show();
                return;
            }

            progressBar.setVisibility(View.VISIBLE);

            // Passwords match, continue with Firebase sign-up
            FirebaseAuth auth = FirebaseAuth.getInstance();
            DatabaseReference dbRef = FirebaseDatabase.getInstance().getReference("Users");
            // Check if username or mobile already exists before signup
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
                } else {
                    // Proceed with Firebase Auth signup
                    auth.createUserWithEmailAndPassword(email, password)
                            .addOnCompleteListener(task -> {
                                progressBar.setVisibility(View.GONE);
                                if (task.isSuccessful()) {
                                    String uid = auth.getCurrentUser().getUid();
                                    User user = new User(username, mobile, email);
                                    dbRef.child(uid).setValue(user);

                                    Toast.makeText(this, "Signup Successful!", Toast.LENGTH_SHORT).show();
                                    startActivity(new Intent(this, LogIn.class));
                                    finish();
                                } else {
                                    Toast.makeText(this, "Signup Failed: " + Objects.requireNonNull(task.getException()).getMessage(), Toast.LENGTH_SHORT).show();
                                }
                            });
                }
            }).addOnFailureListener(e -> {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(this, "Database error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            });
        });





//        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);

        TextView agreements = findViewById(R.id.agreements);
        Button logInLink = findViewById(R.id.logInLink);

        String fullText = "By signing up, you agree to our <br> <font color='#39e079'> Terms of Service </font> and <font color='#39e079'> Privacy Policy </font>";
        String logInText = "Already have an account? <font color='#39e079'>Login </font>";

        agreements.setText(Html.fromHtml(fullText));
        logInLink.setText(Html.fromHtml(logInText));

        Button btnOpenSecond = findViewById(R.id.logInLink);

        btnOpenSecond.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Intent to open SecondActivity
                Intent intent = new Intent(SignUp.this, LogIn.class);
                startActivity(intent);
            }
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

    }
    private boolean isValidPassword(String password) {
        // Must contain at least one letter, one number, one special char, 8–20 length
        String passwordPattern = "^(?=.*[A-Za-z])(?=.*\\d)(?=.*[@$!%*#?&])[A-Za-z\\d@$!%*#?&]{8,20}$";
        return password.matches(passwordPattern);
    }
}