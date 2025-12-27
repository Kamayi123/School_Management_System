package com.example.schoolmanagementsystem.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.schoolmanagementsystem.R;
import com.example.schoolmanagementsystem.adapters.AnnouncementAdapter;
import com.example.schoolmanagementsystem.models.Announcement;
import com.example.schoolmanagementsystem.models.User;
import com.example.schoolmanagementsystem.utils.FirebaseHelper;
import com.example.schoolmanagementsystem.utils.PreferenceManager;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

/**
 * Announcements Fragment
 * Displays school announcements
 */
public class AnnouncementsFragment extends Fragment {

    private RecyclerView rvAnnouncements;
    private ProgressBar progressBar;
    private TextView tvEmpty;
    private FloatingActionButton fabAdd;

    private FirebaseHelper firebaseHelper;
    private User currentUser;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_announcements, container, false);

        firebaseHelper = FirebaseHelper.getInstance();
        currentUser = PreferenceManager.getInstance(requireContext()).getUser();

        initViews(view);
        loadAnnouncements();

        return view;
    }

    private void initViews(View view) {
        rvAnnouncements = view.findViewById(R.id.rv_announcements);
        progressBar = view.findViewById(R.id.progress_bar);
        tvEmpty = view.findViewById(R.id.tv_empty);
        fabAdd = view.findViewById(R.id.fab_add);

        rvAnnouncements.setLayoutManager(new LinearLayoutManager(getContext()));

        // Show add button for teachers and admins
        if (currentUser != null && (currentUser.isTeacher() || currentUser.isAdmin())) {
            fabAdd.setVisibility(View.VISIBLE);
            fabAdd.setOnClickListener(v -> showAddAnnouncementDialog());
        } else {
            fabAdd.setVisibility(View.GONE);
        }
    }

    private void loadAnnouncements() {
        progressBar.setVisibility(View.VISIBLE);

        firebaseHelper.getAnnouncements(new FirebaseHelper.OnCompleteListener<List<Announcement>>() {
            @Override
            public void onSuccess(List<Announcement> announcements) {
                progressBar.setVisibility(View.GONE);
                if (announcements != null && !announcements.isEmpty()) {
                    showEmpty(false);
                    AnnouncementAdapter adapter = new AnnouncementAdapter(getContext(), announcements);
                    rvAnnouncements.setAdapter(adapter);
                } else {
                    showEmpty(true);
                }
            }

            @Override
            public void onError(String error) {
                progressBar.setVisibility(View.GONE);
                showEmpty(true);
            }
        });
    }

    private void showAddAnnouncementDialog() {
        // TODO: Implement add announcement dialog
    }

    private void showEmpty(boolean show) {
        tvEmpty.setVisibility(show ? View.VISIBLE : View.GONE);
        rvAnnouncements.setVisibility(show ? View.GONE : View.VISIBLE);
    }
}

