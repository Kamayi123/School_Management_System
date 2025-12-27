package com.example.schoolmanagementsystem.fragments;

import android.os.Bundle;
import android.util.Log;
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
import com.example.schoolmanagementsystem.adapters.AnnouncementAdapter;
import com.example.schoolmanagementsystem.adapters.AssignmentAdapter;
import com.example.schoolmanagementsystem.models.Announcement;
import com.example.schoolmanagementsystem.models.Assignment;
import com.example.schoolmanagementsystem.models.User;
import com.example.schoolmanagementsystem.utils.FirebaseHelper;
import com.example.schoolmanagementsystem.utils.PreferenceManager;

import java.util.List;

/**
 * Student Dashboard Fragment
 * Shows overview of student's academic information
 */
public class StudentDashboardFragment extends Fragment {

    private static final String TAG = "StudentDashboard";

    private TextView tvWelcome, tvClass, tvAttendancePercent;
    private CardView cardTimetable, cardAssignments, cardGrades, cardAttendance;
    private RecyclerView rvUpcomingAssignments, rvAnnouncements;

    private FirebaseHelper firebaseHelper;
    private PreferenceManager preferenceManager;
    private User currentUser;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_student_dashboard, container, false);

        try {
            firebaseHelper = FirebaseHelper.getInstance();
        } catch (Exception e) {
            Log.e(TAG, "Firebase not available: " + e.getMessage());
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
        tvClass = view.findViewById(R.id.tv_class);
        tvAttendancePercent = view.findViewById(R.id.tv_attendance_percent);

        cardTimetable = view.findViewById(R.id.card_timetable);
        cardAssignments = view.findViewById(R.id.card_assignments);
        cardGrades = view.findViewById(R.id.card_grades);
        cardAttendance = view.findViewById(R.id.card_attendance);

        rvUpcomingAssignments = view.findViewById(R.id.rv_upcoming_assignments);
        rvAnnouncements = view.findViewById(R.id.rv_announcements);

        if (rvUpcomingAssignments != null) {
            rvUpcomingAssignments.setLayoutManager(new LinearLayoutManager(getContext()));
        }
        if (rvAnnouncements != null) {
            rvAnnouncements.setLayoutManager(new LinearLayoutManager(getContext()));
        }
    }

    private void setupClickListeners() {
        if (cardTimetable != null) {
            cardTimetable.setOnClickListener(v -> navigateToFragment(new TimetableFragment(), "Timetable"));
        }
        if (cardAssignments != null) {
            cardAssignments.setOnClickListener(v -> navigateToFragment(new AssignmentsFragment(), "Assignments"));
        }
        if (cardGrades != null) {
            cardGrades.setOnClickListener(v -> navigateToFragment(new GradesFragment(), "Grades"));
        }
        if (cardAttendance != null) {
            cardAttendance.setOnClickListener(v -> navigateToFragment(new AttendanceFragment(), "Attendance"));
        }
    }

    private void loadDashboardData() {
        if (currentUser != null) {
            if (tvWelcome != null) {
                tvWelcome.setText("Welcome, " + currentUser.getFullName());
            }

            if (currentUser.getClassId() != null && tvClass != null) {
                tvClass.setText("Class: " + currentUser.getClassId());
                loadUpcomingAssignments();
            } else if (tvClass != null) {
                tvClass.setText("Class: Not assigned");
            }
        } else {
            if (tvWelcome != null) {
                tvWelcome.setText("Welcome!");
            }
            if (tvClass != null) {
                tvClass.setText("Demo Mode");
            }
        }

        loadAnnouncements();
    }

    private void loadUpcomingAssignments() {
        if (firebaseHelper == null || currentUser == null || currentUser.getClassId() == null) {
            return;
        }

        try {
            firebaseHelper.getAssignmentsByClass(currentUser.getClassId(),
                    new FirebaseHelper.OnCompleteListener<List<Assignment>>() {
                @Override
                public void onSuccess(List<Assignment> assignments) {
                    if (getContext() != null && assignments != null && rvUpcomingAssignments != null) {
                        List<Assignment> limited = assignments.size() > 3 ?
                                assignments.subList(0, 3) : assignments;
                        AssignmentAdapter adapter = new AssignmentAdapter(getContext(), limited, false);
                        rvUpcomingAssignments.setAdapter(adapter);
                    }
                }

                @Override
                public void onError(String error) {
                    Log.e(TAG, "Error loading assignments: " + error);
                }
            });
        } catch (Exception e) {
            Log.e(TAG, "Error: " + e.getMessage());
        }
    }

    private void loadAnnouncements() {
        if (firebaseHelper == null) {
            return;
        }

        try {
            firebaseHelper.getAnnouncements(new FirebaseHelper.OnCompleteListener<List<Announcement>>() {
                @Override
                public void onSuccess(List<Announcement> announcements) {
                    if (getContext() != null && announcements != null && rvAnnouncements != null) {
                        List<Announcement> limited = announcements.size() > 3 ?
                                announcements.subList(0, 3) : announcements;
                        AnnouncementAdapter adapter = new AnnouncementAdapter(getContext(), limited);
                        rvAnnouncements.setAdapter(adapter);
                    }
                }

                @Override
                public void onError(String error) {
                    Log.e(TAG, "Error loading announcements: " + error);
                }
            });
        } catch (Exception e) {
            Log.e(TAG, "Error: " + e.getMessage());
        }
    }

    private void navigateToFragment(Fragment fragment, String title) {
        if (getActivity() != null) {
            getActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_container, fragment)
                    .addToBackStack(null)
                    .commit();
        }
    }
}

