package com.example.kitchnet.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.example.kitchnet.R;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import java.util.Arrays;
import java.util.List;

public class IntroScreen extends AppCompatActivity {

    ViewPager2 viewPager;
    TabLayout tabLayout;  // TabLayout to show dots

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_intro_screen);

        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);

        viewPager = findViewById(R.id.viewPager);
        tabLayout = findViewById(R.id.tabDots);


        List<Integer> imageList = Arrays.asList(
                R.drawable.introscreen_table_counter,
                R.drawable.introscreen_menu_manag,
                R.drawable.introscreen_chef_dashboard,
                R.drawable.introscreen_payment
        );

        ImageSliderAdapter adapter = new ImageSliderAdapter(this, imageList);
        viewPager.setAdapter(adapter);


        Button btnOpenLogin = findViewById(R.id.logIn);
        Button btnOpenSignUp = findViewById((R.id.signUp));


        new TabLayoutMediator(tabLayout, viewPager, new TabLayoutMediator.TabConfigurationStrategy() {
            @Override
            public void onConfigureTab(TabLayout.Tab tab, int position) {
                // You can set custom icons or text if needed, but dots will show by default.
                tab.setIcon(R.drawable.ic_dot);  // Custom dot icon
            }
        }).attach();


        btnOpenLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Intent to open SecondActivity
                Intent intent = new Intent(IntroScreen.this, LogIn.class);
                startActivity(intent);
            }
        });
        btnOpenSignUp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Intent to open SecondActivity
                Intent intent = new Intent(IntroScreen.this, SignUp.class);
                startActivity(intent);
            }
        });
    }
}
