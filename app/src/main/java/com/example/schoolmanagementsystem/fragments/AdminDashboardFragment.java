package com.example.schoolmanagementsystem.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;

import com.example.schoolmanagementsystem.R;
import com.example.schoolmanagementsystem.models.User;
import com.example.schoolmanagementsystem.utils.FirebaseHelper;
import com.example.schoolmanagementsystem.utils.PreferenceManager;

import java.util.List;

/**
 * Admin Dashboard Fragment
 * Shows system overview and management options
 */
public class AdminDashboardFragment extends Fragment {

    private TextView tvWelcome, tvTotalStudents, tvTotalTeachers, tvTotalClasses;
    private CardView cardUsers, cardClasses, cardAnnouncements, cardSettings;

    private FirebaseHelper firebaseHelper;
    private PreferenceManager preferenceManager;
    private User currentUser;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_dashboard, container, false);

        try {
            firebaseHelper = FirebaseHelper.getInstance();
        } catch (Exception e) {
            // Firebase not available
        }
        preferenceManager = PreferenceManager.getInstance(requireContext());
        currentUser = preferenceManager.getUser();

        initViews(view);
        setupClickListeners();
        loadDashboardData();

        return view;
    }

    private void initViews(View view) {
        tvWelcome = view.findViewById(R.id.tv_welcome);
        tvTotalStudents = view.findViewById(R.id.tv_total_students);
        tvTotalTeachers = view.findViewById(R.id.tv_total_teachers);
        tvTotalClasses = view.findViewById(R.id.tv_total_classes);

        cardUsers = view.findViewById(R.id.card_users);
        cardClasses = view.findViewById(R.id.card_classes);
        cardAnnouncements = view.findViewById(R.id.card_announcements);
        cardSettings = view.findViewById(R.id.card_settings);
    }

    private void setupClickListeners() {
        if (cardUsers != null) cardUsers.setOnClickListener(v -> {
            // Navigate to user management
        });

        if (cardClasses != null) cardClasses.setOnClickListener(v -> {
            // Navigate to class management
        });

        if (cardAnnouncements != null) cardAnnouncements.setOnClickListener(v -> navigateToFragment(new AnnouncementsFragment()));

        if (cardSettings != null) cardSettings.setOnClickListener(v -> {
            // Navigate to settings
        });
    }

    private void loadDashboardData() {
        if (currentUser != null && tvWelcome != null) {
            tvWelcome.setText("Welcome, " + currentUser.getFullName());
        }

        loadStats();
    }

    private void loadStats() {
        // Load student count
        firebaseHelper.getUsersByRole("student", new FirebaseHelper.OnCompleteListener<List<User>>() {
            @Override
            public void onSuccess(List<User> users) {
                if (getContext() != null) {
                    tvTotalStudents.setText(String.valueOf(users.size()));
                }
            }

            @Override
            public void onError(String error) {
                tvTotalStudents.setText("0");
            }
        });

        // Load teacher count
        firebaseHelper.getUsersByRole("teacher", new FirebaseHelper.OnCompleteListener<List<User>>() {
            @Override
            public void onSuccess(List<User> users) {
                if (getContext() != null) {
                    tvTotalTeachers.setText(String.valueOf(users.size()));
                }
            }

            @Override
            public void onError(String error) {
                tvTotalTeachers.setText("0");
            }
        });

        // Load class count
        firebaseHelper.getAllClasses(new FirebaseHelper.OnCompleteListener<List<com.example.schoolmanagementsystem.models.SchoolClass>>() {
            @Override
            public void onSuccess(List<com.example.schoolmanagementsystem.models.SchoolClass> classes) {
                if (getContext() != null) {
                    tvTotalClasses.setText(String.valueOf(classes.size()));
                }
            }

            @Override
            public void onError(String error) {
                tvTotalClasses.setText("0");
            }
        });
    }

    private void navigateToFragment(Fragment fragment) {
        if (getActivity() != null) {
            getActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_container, fragment)
                    .addToBackStack(null)
                    .commit();
        }
    }
}

