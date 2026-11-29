package com.example.nhatroapp.view;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.nhatroapp.R;
import com.example.nhatroapp.model.User;
import com.example.nhatroapp.utils.SharedPrefManager;
import com.example.nhatroapp.view.fragment.BookingFragment;
import com.example.nhatroapp.view.fragment.DashboardFragment;
import com.example.nhatroapp.view.fragment.HomeFragment;
import com.example.nhatroapp.view.fragment.ProfileFragment;
import com.example.nhatroapp.view.fragment.RoomFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.snackbar.Snackbar;

/**
 * VIEW – Màn hình chính phân quyền BottomNavigationView (Admin & Customer).
 * Nhấp vào Logo Top ở bất kỳ màn hình nào cũng tự động chuyển về Trang Chủ phù hợp.
 */
public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigationView;
    private View containerHeaderLogo;
    private User currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        currentUser = SharedPrefManager.getInstance(this).getUser();
        bottomNavigationView = findViewById(R.id.bottomNavigationView);
        containerHeaderLogo  = findViewById(R.id.containerHeaderLogo);

        bottomNavigationView.setItemIconTintList(null);

        setupBottomNavigation();
        setupLogoClickListener();
        checkAndShowSuccessMessage(getIntent());
    }

    private void setupLogoClickListener() {
        if (containerHeaderLogo != null) {
            containerHeaderLogo.setOnClickListener(v -> {
                if (currentUser != null && currentUser.isAdmin()) {
                    bottomNavigationView.setSelectedItemId(R.id.nav_dashboard);
                    loadFragment(new DashboardFragment());
                } else {
                    bottomNavigationView.setSelectedItemId(R.id.nav_home);
                    loadFragment(new HomeFragment());
                }
            });
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        checkAndShowSuccessMessage(intent);
    }

    private void checkAndShowSuccessMessage(Intent intent) {
        if (intent != null && intent.hasExtra("EXTRA_SUCCESS_MESSAGE")) {
            String message = intent.getStringExtra("EXTRA_SUCCESS_MESSAGE");
            if (message != null && !message.isEmpty()) {
                Snackbar.make(findViewById(android.R.id.content), message, Snackbar.LENGTH_LONG).show();
                intent.removeExtra("EXTRA_SUCCESS_MESSAGE");
            }
        }
    }

    private void setupBottomNavigation() {
        if (currentUser != null && currentUser.isAdmin()) {
            bottomNavigationView.getMenu().clear();
            bottomNavigationView.inflateMenu(R.menu.bottom_nav_admin);
            loadFragment(new DashboardFragment());

            bottomNavigationView.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();
                if (itemId == R.id.nav_dashboard) {
                    loadFragment(new DashboardFragment());
                    return true;
                } else if (itemId == R.id.nav_manage_rooms) {
                    loadFragment(new RoomFragment());
                    return true;
                } else if (itemId == R.id.nav_admin_bookings) {
                    loadFragment(new BookingFragment());
                    return true;
                } else if (itemId == R.id.nav_account) {
                    loadFragment(new ProfileFragment());
                    return true;
                }
                return false;
            });
        } else {
            bottomNavigationView.getMenu().clear();
            bottomNavigationView.inflateMenu(R.menu.bottom_nav_customer);
            loadFragment(new HomeFragment());

            bottomNavigationView.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();
                if (itemId == R.id.nav_home) {
                    loadFragment(new HomeFragment());
                    return true;
                } else if (itemId == R.id.nav_rooms) {
                    loadFragment(new RoomFragment());
                    return true;
                } else if (itemId == R.id.nav_bookings) {
                    loadFragment(new BookingFragment());
                    return true;
                } else if (itemId == R.id.nav_profile) {
                    loadFragment(new ProfileFragment());
                    return true;
                }
                return false;
            });
        }
    }

    private void loadFragment(Fragment fragment) {
        if (fragment != null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragmentContainer, fragment)
                    .commit();
        }
    }
}
