package com.uzfit.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.uzfit.app.R;
import com.uzfit.app.adapters.DashboardPagerAdapter;
import com.uzfit.app.data.SessionManager;
import com.uzfit.app.fragments.OverviewFragment;
import com.uzfit.app.fragments.ProgressFragment;

/**
 * Main Dashboard host featuring Navigation Drawer, Options Menu, TabLayout + ViewPager2,
 * and FloatingActionButton for logging workouts (Assignments 2 & 3).
 */
public class DashboardActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private ViewPager2 viewPager;
    private SessionManager sessionManager;
    private TextView tvDrawerName;
    private TextView tvDrawerEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        sessionManager = new SessionManager(this);
        drawerLayout = findViewById(R.id.drawer_layout);
        MaterialToolbar toolbar = findViewById(R.id.toolbar_dashboard);
        setSupportActionBar(toolbar);

        toolbar.setNavigationOnClickListener(v -> drawerLayout.openDrawer(GravityCompat.START));

        // Navigation Drawer
        NavigationView navView = findViewById(R.id.navigation_view);
        View header = navView.getHeaderView(0);
        tvDrawerName = header.findViewById(R.id.tv_drawer_name);
        tvDrawerEmail = header.findViewById(R.id.tv_drawer_email);
        updateDrawerHeader();

        navView.setNavigationItemSelectedListener(this::handleDrawerItem);

        // Tabs + ViewPager2
        viewPager = findViewById(R.id.view_pager_dashboard);
        TabLayout tabLayout = findViewById(R.id.tab_layout_dashboard);
        DashboardPagerAdapter pagerAdapter = new DashboardPagerAdapter(this);
        viewPager.setAdapter(pagerAdapter);

        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            if (position == 0) {
                tab.setText(R.string.tab_overview);
            } else if (position == 1) {
                tab.setText(R.string.tab_workouts);
            } else {
                tab.setText(R.string.tab_progress);
            }
        }).attach();

        // FAB to log workout
        findViewById(R.id.fab_log_workout).setOnClickListener(v ->
                startActivity(new Intent(this, LogWorkoutActivity.class)));

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout != null && drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateDrawerHeader();
    }

    private void updateDrawerHeader() {
        if (tvDrawerName != null) tvDrawerName.setText(sessionManager.getUserName());
        if (tvDrawerEmail != null) tvDrawerEmail.setText(sessionManager.getUserEmail());
    }

    public void selectTab(int index) {
        if (viewPager != null) {
            viewPager.setCurrentItem(index, true);
        }
    }

    private boolean handleDrawerItem(@NonNull MenuItem item) {
        int id = item.getItemId();
        drawerLayout.closeDrawer(GravityCompat.START);

        if (id == R.id.nav_dashboard) {
            selectTab(0);
        } else if (id == R.id.nav_exercises) {
            startActivity(new Intent(this, ExerciseListActivity.class));
        } else if (id == R.id.nav_log_workout) {
            startActivity(new Intent(this, LogWorkoutActivity.class));
        } else if (id == R.id.nav_ai_coach) {
            startActivity(new Intent(this, AiCoachActivity.class));
        } else if (id == R.id.nav_biomechanics) {
            startActivity(new Intent(this, BiomechanicsActivity.class));
        } else if (id == R.id.nav_api_demo) {
            startActivity(new Intent(this, ApiDemoActivity.class));
        } else if (id == R.id.nav_webview) {
            startActivity(new Intent(this, WebViewActivity.class));
        } else if (id == R.id.nav_map) {
            startActivity(new Intent(this, MapActivity.class));
        } else if (id == R.id.nav_profile) {
            startActivity(new Intent(this, ProfileActivity.class));
        } else if (id == R.id.nav_logout) {
            performLogout();
        }
        return true;
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_dashboard_options, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.opt_refresh) {
            refreshFragments();
            Toast.makeText(this, "Dashboard refreshed from SQLite", Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.opt_theme) {
            boolean nextDark = !sessionManager.isDarkModeEnabled();
            sessionManager.setDarkModeEnabled(nextDark);
            AppCompatDelegate.setDefaultNightMode(
                    nextDark ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
            return true;
        } else if (id == R.id.opt_api) {
            startActivity(new Intent(this, ApiDemoActivity.class));
            return true;
        } else if (id == R.id.opt_webview) {
            startActivity(new Intent(this, WebViewActivity.class));
            return true;
        } else if (id == R.id.opt_logout) {
            performLogout();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void refreshFragments() {
        for (Fragment f : getSupportFragmentManager().getFragments()) {
            if (f instanceof OverviewFragment) {
                ((OverviewFragment) f).refreshData();
            } else if (f instanceof ProgressFragment) {
                ((ProgressFragment) f).refreshData();
            }
        }
    }

    private void performLogout() {
        sessionManager.logout();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }
}
