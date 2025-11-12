package com.example.kitchnet.Manager;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;

import com.example.kitchnet.Admin.DashboardFragment;
import com.example.kitchnet.Admin.ReservationFragment;
import com.example.kitchnet.R;
import com.example.kitchnet.auth.LogIn;
import com.example.kitchnet.common.SettingsFragment;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class ManagerDashboardActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private BottomNavigationView bottomNavigationView;
    private MaterialToolbar topAppBar;
    private FirebaseAuth mAuth;

    @SuppressLint("SetTextI18n")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_manager_dashboard);

        // Initialize views
        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.navigation_view);
        bottomNavigationView = findViewById(R.id.bottom_nav);
        topAppBar = findViewById(R.id.topAppBar);
        mAuth = FirebaseAuth.getInstance();

        Menu bmenu = bottomNavigationView.getMenu();
        bmenu.removeItem(R.id.b_staff);
        bmenu.removeItem(R.id.b_menu);
//        Add Chef-specific items
        bmenu.add(Menu.NONE, R.id.b_table, Menu.NONE, "Tables")
                .setIcon(R.drawable.table_selector);
        bmenu.add(Menu.NONE, R.id.b_checkout, Menu.NONE, "Checkout")
                .setIcon(R.drawable.checkout_selector);

        Menu smenu = navigationView.getMenu();
        smenu.removeItem(R.id.s_recipes);
        smenu.removeItem(R.id.s_staff);


        // Drawer toggle (hamburger icon)
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, topAppBar, R.string.open_drawer, R.string.close_drawer);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // Load username in sidebar header
        FirebaseUser user = mAuth.getCurrentUser();
        View headerView = navigationView.getHeaderView(0);
        TextView tvWelcome = headerView.findViewById(R.id.tvWelcome);
        if (user != null && user.getEmail() != null) {
            String username = user.getEmail().split("@")[0];
            tvWelcome.setText("Welcome, Manager " + username);

        }

        // Default fragment
        if (savedInstanceState == null) {
            replaceFragment(new ManagerDashboardFragment(), "Dashboard");
            setActiveMenu(R.id.s_dashboard, R.id.b_dashboard);
        }

        // Sidebar clicks
        navigationView.setNavigationItemSelectedListener(item -> {
            handleSideNavigation(item);
            drawerLayout.closeDrawers();
            return true;
        });

        // Bottom bar clicks
        bottomNavigationView.setOnItemSelectedListener(item -> {
            handleBottomNavigation(item);
            return true;
        });
    }

    // Handle SIDEBAR clicks
    private void handleSideNavigation(@NonNull MenuItem item) {
        Fragment fragment = null;
        String title = "";

        if (item.getItemId() == R.id.s_dashboard) {
            fragment = new ManagerDashboardFragment();
            title = "Dashboard";
            bottomNavigationView.setSelectedItemId(R.id.b_dashboard);

        }  else if (item.getItemId() == R.id.s_table) {
            fragment = new TableListFragment();
            title = "Tables Manage.";
            bottomNavigationView.setSelectedItemId(R.id.b_table);

        } else if (item.getItemId() == R.id.s_orders) {
            fragment = new OrderTakingFragment();
            title = "Orders";
            bottomNavigationView.setSelectedItemId(R.id.b_orders);

        } else if (item.getItemId() == R.id.s_checkout) {
            fragment = new OrderTakingFragment();
            title = "CheckOut";
            bottomNavigationView.setSelectedItemId(R.id.b_checkout);

        } else if (item.getItemId() == R.id.s_reserv) {
            fragment = new ReservationFragment();
            title = "Reservations";
            bottomNavigationView.setSelectedItemId(R.id.b_reserv);

        } else if (item.getItemId() == R.id.s_settings) {
            fragment = new SettingsFragment();
            title = "Settings";

        } else if (item.getItemId() == R.id.logout) {
//            mAuth.signOut();
//            Intent intent = new Intent(ManagerDashboardActivity.this, LogIn.class);
//            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
//            startActivity(intent);
//            finish();
            showLogoutDialog();

            return;
        }

        if (fragment != null) {
            replaceFragment(fragment, title);
        }
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(this)  // 'this' refers to the current Activity context
                .setTitle("Log Out")
                .setMessage("Are you sure you want to log out?")
                .setPositiveButton("Log Out", (dialog, which) -> {
                    performLogout();  // Perform logout action if the user confirms
                })
                .setNegativeButton("Cancel", null)  // Dismiss dialog if "Cancel" is clicked
                .show();
    }

    private void performLogout() {
        if (mAuth != null) {
            mAuth.signOut(); // ✅ Sign out the current Firebase user
        }

        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();

        // Navigate to the login screen and clear the back stack
        Intent intent = new Intent(this, LogIn.class); // 'this' refers to the activity context
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK); // Clears the back stack
        startActivity(intent);

        // Close the current activity (AdminDashboardActivity) after logging out
        finish();
    }

    // Handle BOTTOM NAV clicks
    private void handleBottomNavigation(@NonNull MenuItem item) {
        Fragment fragment = null;
        String title = "";

        if (item.getItemId() == R.id.b_dashboard) {
            fragment = new ManagerDashboardFragment();
            title = "Dashboard";
            navigationView.setCheckedItem(R.id.s_dashboard);

        }else if (item.getItemId() == R.id.b_table) {
            fragment = new TableListFragment();
            title = "Tables Manage.";
            navigationView.setCheckedItem(R.id.s_table);

        } else if (item.getItemId() == R.id.b_orders) {
            fragment = new OrderTakingFragment();
            title = "Orders";
            navigationView.setCheckedItem(R.id.s_orders);

        } else if (item.getItemId() == R.id.b_checkout) {
            fragment = new CheckoutFragment();
            title = "CheckOut";
            navigationView.setCheckedItem(R.id.s_checkout);

        }  else if (item.getItemId() == R.id.b_reserv) {
            fragment = new ReservationFragment();
            title = "Reservations";
            navigationView.setCheckedItem(R.id.s_reserv);

        }
        if (fragment != null) {
            replaceFragment(fragment, title);
        }
    }

    // Helpers
    private void replaceFragment(Fragment fragment, String title) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_managerDash_container, fragment)
                .commit();
        topAppBar.setTitle(title);
    }

    private void setActiveMenu(int sidebarId, int bottomId) {
        navigationView.setCheckedItem(sidebarId);
        bottomNavigationView.setSelectedItemId(bottomId);
    }
}
