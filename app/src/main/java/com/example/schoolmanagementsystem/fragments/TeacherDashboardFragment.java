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
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.schoolmanagementsystem.R;
import com.example.schoolmanagementsystem.adapters.TimetableAdapter;
import com.example.schoolmanagementsystem.models.TimetableEntry;
import com.example.schoolmanagementsystem.models.User;
import com.example.schoolmanagementsystem.utils.DateUtils;
import com.example.schoolmanagementsystem.utils.FirebaseHelper;
import com.example.schoolmanagementsystem.utils.PreferenceManager;

import java.util.ArrayList;
import java.util.List;

/**
 * Teacher Dashboard Fragment
 * Shows overview of teacher's schedule and activities
 */
public class TeacherDashboardFragment extends Fragment {

    private TextView tvWelcome, tvTodayDate, tvClassesToday;
    private CardView cardAttendance, cardAssignments, cardGrades, cardMaterials;
    private RecyclerView rvTodaySchedule;

    private FirebaseHelper firebaseHelper;
    private PreferenceManager preferenceManager;
    private User currentUser;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_teacher_dashboard, container, false);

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
        tvTodayDate = view.findViewById(R.id.tv_today_date);
        tvClassesToday = view.findViewById(R.id.tv_classes_today);

        cardAttendance = view.findViewById(R.id.card_attendance);
        cardAssignments = view.findViewById(R.id.card_assignments);
        cardGrades = view.findViewById(R.id.card_grades);
        cardMaterials = view.findViewById(R.id.card_materials);

        rvTodaySchedule = view.findViewById(R.id.rv_today_schedule);
        if (rvTodaySchedule != null) {
            rvTodaySchedule.setLayoutManager(new LinearLayoutManager(getContext()));
        }
    }

    private void setupClickListeners() {
        if (cardAttendance != null) cardAttendance.setOnClickListener(v -> navigateToFragment(new AttendanceFragment()));
        if (cardAssignments != null) cardAssignments.setOnClickListener(v -> navigateToFragment(new AssignmentsFragment()));
        if (cardGrades != null) cardGrades.setOnClickListener(v -> navigateToFragment(new GradesFragment()));
        if (cardMaterials != null) cardMaterials.setOnClickListener(v -> navigateToFragment(new MaterialsFragment()));
    }

    private void loadDashboardData() {
        if (currentUser != null && tvWelcome != null) {
            tvWelcome.setText("Welcome, " + currentUser.getFullName());
        }

        tvTodayDate.setText(DateUtils.formatDate(DateUtils.getCurrentDate()));

        loadTodaySchedule();
    }

    private void loadTodaySchedule() {
        if (currentUser == null) return;

        String today = DateUtils.getDayOfWeek();

        firebaseHelper.getTimetableByTeacher(currentUser.getId(),
                new FirebaseHelper.OnCompleteListener<List<TimetableEntry>>() {
            @Override
            public void onSuccess(List<TimetableEntry> timetable) {
                if (getContext() != null && timetable != null) {
                    // Filter for today only
                    List<TimetableEntry> todayClasses = new ArrayList<>();
                    for (TimetableEntry entry : timetable) {
                        if (today.equalsIgnoreCase(entry.getDayOfWeek())) {
                            todayClasses.add(entry);
                        }
                    }

                    tvClassesToday.setText(todayClasses.size() + " classes today");
                    TimetableAdapter adapter = new TimetableAdapter(getContext(), todayClasses);
                    rvTodaySchedule.setAdapter(adapter);
                }
            }

            @Override
            public void onError(String error) {
                tvClassesToday.setText("0 classes today");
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

