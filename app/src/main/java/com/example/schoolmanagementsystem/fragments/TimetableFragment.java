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
import com.example.schoolmanagementsystem.adapters.TimetableAdapter;
import com.example.schoolmanagementsystem.models.TimetableEntry;
import com.example.schoolmanagementsystem.models.User;
import com.example.schoolmanagementsystem.utils.FirebaseHelper;
import com.example.schoolmanagementsystem.utils.PreferenceManager;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.List;

/**
 * Timetable Fragment
 * Displays class schedule organized by days
 */
public class TimetableFragment extends Fragment {

    private TabLayout tabDays;
    private RecyclerView rvTimetable;
    private ProgressBar progressBar;
    private TextView tvEmpty;

    private FirebaseHelper firebaseHelper;
    private User currentUser;
    private List<TimetableEntry> allTimetable = new ArrayList<>();

    private final String[] DAYS = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday"};

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_timetable, container, false);

        firebaseHelper = FirebaseHelper.getInstance();
        currentUser = PreferenceManager.getInstance(requireContext()).getUser();

        initViews(view);
        setupTabs();
        loadTimetable();

        return view;
    }

    private void initViews(View view) {
        tabDays = view.findViewById(R.id.tab_days);
        rvTimetable = view.findViewById(R.id.rv_timetable);
        progressBar = view.findViewById(R.id.progress_bar);
        tvEmpty = view.findViewById(R.id.tv_empty);

        rvTimetable.setLayoutManager(new LinearLayoutManager(getContext()));
    }

    private void setupTabs() {
        for (String day : DAYS) {
            tabDays.addTab(tabDays.newTab().setText(day));
        }

        tabDays.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                filterByDay(DAYS[tab.getPosition()].toLowerCase());
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    private void loadTimetable() {
        if (currentUser == null) return;

        progressBar.setVisibility(View.VISIBLE);

        FirebaseHelper.OnCompleteListener<List<TimetableEntry>> listener =
                new FirebaseHelper.OnCompleteListener<List<TimetableEntry>>() {
            @Override
            public void onSuccess(List<TimetableEntry> timetable) {
                progressBar.setVisibility(View.GONE);
                if (timetable != null) {
                    allTimetable = timetable;
                    filterByDay("monday");
                } else {
                    showEmpty(true);
                }
            }

            @Override
            public void onError(String error) {
                progressBar.setVisibility(View.GONE);
                showEmpty(true);
            }
        };

        if (currentUser.isTeacher()) {
            firebaseHelper.getTimetableByTeacher(currentUser.getId(), listener);
        } else if (currentUser.getClassId() != null) {
            firebaseHelper.getTimetableByClass(currentUser.getClassId(), listener);
        } else {
            progressBar.setVisibility(View.GONE);
            showEmpty(true);
        }
    }

    private void filterByDay(String day) {
        List<TimetableEntry> filtered = new ArrayList<>();
        for (TimetableEntry entry : allTimetable) {
            if (day.equalsIgnoreCase(entry.getDayOfWeek())) {
                filtered.add(entry);
            }
        }

        if (filtered.isEmpty()) {
            showEmpty(true);
        } else {
            showEmpty(false);
            TimetableAdapter adapter = new TimetableAdapter(getContext(), filtered);
            rvTimetable.setAdapter(adapter);
        }
    }

    private void showEmpty(boolean show) {
        tvEmpty.setVisibility(show ? View.VISIBLE : View.GONE);
        rvTimetable.setVisibility(show ? View.GONE : View.VISIBLE);
    }
}
