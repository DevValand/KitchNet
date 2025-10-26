package com.example.kitchnet.auth;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.WindowManager;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.kitchnet.R;

public class SplashScreen extends AppCompatActivity {

    Animation fadeIn;
    ImageView logo;
    TextView slogan,logoName;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,WindowManager.LayoutParams.FLAG_FULLSCREEN);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_splash_screen);

        fadeIn = AnimationUtils.loadAnimation(this,R.anim.fade_in);

        logo = findViewById(R.id.logo);
        logoName = findViewById(R.id.logoName);
        slogan = findViewById(R.id.slogan);

        logo.startAnimation(fadeIn);
        logoName.startAnimation(fadeIn);
        slogan.startAnimation(fadeIn);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Vibrator vibrator = (Vibrator) getSystemService(VIBRATOR_SERVICE);
        if (vibrator.hasVibrator()) {
            VibrationEffect effect = VibrationEffect.createOneShot(100, VibrationEffect.DEFAULT_AMPLITUDE);
            vibrator.vibrate(effect);
        }

        new Handler().postDelayed(() -> {
            startActivity(new Intent(SplashScreen.this, IntroScreen.class));
            finish();
        }, 1000);
    }
}