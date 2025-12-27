package com.example.schoolmanagementsystem;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.example.schoolmanagementsystem.auth.LoginActivity;
import com.example.schoolmanagementsystem.fragments.AdminDashboardFragment;
import com.example.schoolmanagementsystem.fragments.AnnouncementsFragment;
import com.example.schoolmanagementsystem.fragments.AssignmentsFragment;
import com.example.schoolmanagementsystem.fragments.AttendanceFragment;
import com.example.schoolmanagementsystem.fragments.CalendarFragment;
import com.example.schoolmanagementsystem.fragments.GradesFragment;
import com.example.schoolmanagementsystem.fragments.MaterialsFragment;
import com.example.schoolmanagementsystem.fragments.ProfileFragment;
import com.example.schoolmanagementsystem.fragments.StudentDashboardFragment;
import com.example.schoolmanagementsystem.fragments.TeacherDashboardFragment;
import com.example.schoolmanagementsystem.fragments.TimetableFragment;
import com.example.schoolmanagementsystem.models.User;
import com.example.schoolmanagementsystem.utils.FirebaseHelper;
import com.example.schoolmanagementsystem.utils.PreferenceManager;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;

import de.hdodenhof.circleimageview.CircleImageView;

/**
 * Dashboard Activity - Main hub after login
 * Displays role-specific dashboard and navigation
 */
public class DashboardActivity extends AppCompatActivity
        implements NavigationView.OnNavigationItemSelectedListener {

    private static final String TAG = "DashboardActivity";

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private Toolbar toolbar;

    private FirebaseAuth mAuth;
    private FirebaseHelper firebaseHelper;
    private PreferenceManager preferenceManager;
    private User currentUser;
    private boolean firebaseAvailable = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        // Initialize helpers
        preferenceManager = PreferenceManager.getInstance(this);

        // Try to initialize Firebase
        try {
            mAuth = FirebaseAuth.getInstance();
            firebaseHelper = FirebaseHelper.getInstance();
            firebaseAvailable = true;
        } catch (Exception e) {
            Log.e(TAG, "Firebase not available: " + e.getMessage());
            firebaseAvailable = false;
        }

        // Initialize views
        initViews();

        // Setup navigation
        setupNavigation();

        // Load user data
        loadUserData();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);
    }

    private void setupNavigation() {
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar,
                R.string.navigation_drawer_open,
                R.string.navigation_drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        navigationView.setNavigationItemSelectedListener(this);
    }

    private void loadUserData() {
        // First, try to get user from local preferences (for demo login)
        currentUser = preferenceManager.getUser();

        if (currentUser != null) {
            // User found in preferences, use it
            updateNavigationHeader(currentUser);
            setupMenuForRole(currentUser.getRole());
            loadDashboardForRole(currentUser.getRole());
            return;
        }

        // If not in preferences and Firebase is available, try Firebase
        if (firebaseAvailable) {
            String userId = firebaseHelper.getCurrentUserId();
            if (userId == null) {
                navigateToLogin();
                return;
            }

            firebaseHelper.getCurrentUser(new FirebaseHelper.OnCompleteListener<User>() {
                @Override
                public void onSuccess(User user) {
                    if (user != null) {
                        currentUser = user;
                        preferenceManager.saveUser(user);
                        updateNavigationHeader(user);
                        setupMenuForRole(user.getRole());
                        loadDashboardForRole(user.getRole());
                    } else {
                        Toast.makeText(DashboardActivity.this,
                                "Error loading user data", Toast.LENGTH_SHORT).show();
                        navigateToLogin();
                    }
                }

                @Override
                public void onError(String error) {
                    Toast.makeText(DashboardActivity.this,
                            "Error: " + error, Toast.LENGTH_SHORT).show();
                    navigateToLogin();
                }
            });
        } else {
            // No user and no Firebase - go to login
            navigateToLogin();
        }
    }

    private void updateNavigationHeader(User user) {
        View headerView = navigationView.getHeaderView(0);

        CircleImageView ivProfile = headerView.findViewById(R.id.iv_nav_profile);
        TextView tvName = headerView.findViewById(R.id.tv_nav_name);
        TextView tvEmail = headerView.findViewById(R.id.tv_nav_email);
        TextView tvRole = headerView.findViewById(R.id.tv_nav_role);

        tvName.setText(user.getFullName());
        tvEmail.setText(user.getEmail());
        tvRole.setText(capitalizeFirst(user.getRole()));

        if (user.getProfileImageUrl() != null && !user.getProfileImageUrl().isEmpty()) {
            Glide.with(this)
                    .load(user.getProfileImageUrl())
                    .placeholder(R.drawable.ic_profile_placeholder)
                    .into(ivProfile);
        }
    }

    private void setupMenuForRole(String role) {
        navigationView.getMenu().clear();

        switch (role) {
            case "student":
                navigationView.inflateMenu(R.menu.menu_nav_student);
                break;
            case "teacher":
                navigationView.inflateMenu(R.menu.menu_nav_teacher);
                break;
            case "admin":
                navigationView.inflateMenu(R.menu.menu_nav_admin);
                break;
            default:
                navigationView.inflateMenu(R.menu.menu_nav_student);
        }
    }

    private void loadDashboardForRole(String role) {
        Fragment fragment;
        String title;

        switch (role) {
            case "student":
                fragment = new StudentDashboardFragment();
                title = "Student Dashboard";
                break;
            case "teacher":
                fragment = new TeacherDashboardFragment();
                title = "Teacher Dashboard";
                break;
            case "admin":
                fragment = new AdminDashboardFragment();
                title = "Admin Dashboard";
                break;
            default:
                fragment = new StudentDashboardFragment();
                title = "Dashboard";
        }

        loadFragment(fragment, title);
    }

    private void loadFragment(Fragment fragment, String title) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(title);
        }
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        Fragment fragment = null;
        String title = "";

        int itemId = item.getItemId();

        if (itemId == R.id.nav_dashboard) {
            if (currentUser != null) {
                loadDashboardForRole(currentUser.getRole());
            }
            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        } else if (itemId == R.id.nav_timetable) {
            fragment = new TimetableFragment();
            title = "Timetable";
        } else if (itemId == R.id.nav_assignments) {
            fragment = new AssignmentsFragment();
            title = "Assignments";
        } else if (itemId == R.id.nav_grades) {
            fragment = new GradesFragment();
            title = "Grades";
        } else if (itemId == R.id.nav_attendance) {
            fragment = new AttendanceFragment();
            title = "Attendance";
        } else if (itemId == R.id.nav_materials) {
            fragment = new MaterialsFragment();
            title = "Study Materials";
        } else if (itemId == R.id.nav_calendar) {
            fragment = new CalendarFragment();
            title = "Calendar";
        } else if (itemId == R.id.nav_announcements) {
            fragment = new AnnouncementsFragment();
            title = "Announcements";
        } else if (itemId == R.id.nav_profile) {
            fragment = new ProfileFragment();
            title = "My Profile";
        } else if (itemId == R.id.nav_logout) {
            logout();
            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        }

        if (fragment != null) {
            loadFragment(fragment, title);
        }

        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    private void logout() {
        if (mAuth != null) {
            mAuth.signOut();
        }
        preferenceManager.clearAll();
        navigateToLogin();
    }

    private void navigateToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private String capitalizeFirst(String text) {
        if (text == null || text.isEmpty()) return "";
        return text.substring(0, 1).toUpperCase() + text.substring(1).toLowerCase();
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }

    public User getCurrentUser() {
        return currentUser;
    }
}

