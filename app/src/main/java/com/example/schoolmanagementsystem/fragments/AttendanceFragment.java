package com.example.schoolmanagementsystem.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.schoolmanagementsystem.R;
import com.example.schoolmanagementsystem.adapters.AttendanceAdapter;
import com.example.schoolmanagementsystem.models.Attendance;
import com.example.schoolmanagementsystem.models.User;
import com.example.schoolmanagementsystem.utils.DateUtils;
import com.example.schoolmanagementsystem.utils.FirebaseHelper;
import com.example.schoolmanagementsystem.utils.PreferenceManager;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

/**
 * Attendance Fragment
 * Displays and manages attendance records
 */
public class AttendanceFragment extends Fragment {

    private RecyclerView rvAttendance;
    private ProgressBar progressBar;
    private TextView tvEmpty, tvAttendanceStats;
    private FloatingActionButton fabMarkAttendance;

    private FirebaseHelper firebaseHelper;
    private User currentUser;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_attendance, container, false);

        firebaseHelper = FirebaseHelper.getInstance();
        currentUser = PreferenceManager.getInstance(requireContext()).getUser();

        initViews(view);
        loadAttendance();

        return view;
    }

    private void initViews(View view) {
        rvAttendance = view.findViewById(R.id.rv_attendance);
        progressBar = view.findViewById(R.id.progress_bar);
        tvEmpty = view.findViewById(R.id.tv_empty);
        tvAttendanceStats = view.findViewById(R.id.tv_attendance_stats);
        fabMarkAttendance = view.findViewById(R.id.fab_mark_attendance);

        rvAttendance.setLayoutManager(new LinearLayoutManager(getContext()));

        // Show mark attendance button only for teachers
        if (currentUser != null && currentUser.isTeacher()) {
            fabMarkAttendance.setVisibility(View.VISIBLE);
            fabMarkAttendance.setOnClickListener(v -> openAttendanceMarker());
        } else {
            fabMarkAttendance.setVisibility(View.GONE);
        }
    }

    private void loadAttendance() {
        if (currentUser == null) return;

        progressBar.setVisibility(View.VISIBLE);

        if (currentUser.isStudent()) {
            loadStudentAttendance();
        } else if (currentUser.isTeacher()) {
            // Show today's attendance for teacher's class
            loadTodayAttendance();
        } else {
            progressBar.setVisibility(View.GONE);
            showEmpty(true);
        }
    }

    private void loadStudentAttendance() {
        firebaseHelper.getAttendanceByStudent(currentUser.getId(),
                new FirebaseHelper.OnCompleteListener<List<Attendance>>() {
            @Override
            public void onSuccess(List<Attendance> attendanceList) {
                progressBar.setVisibility(View.GONE);
                if (attendanceList != null && !attendanceList.isEmpty()) {
                    showEmpty(false);
                    displayAttendance(attendanceList);
                    calculateStats(attendanceList);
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

    private void loadTodayAttendance() {
        if (currentUser.getClassId() == null) {
            progressBar.setVisibility(View.GONE);
            tvAttendanceStats.setText("No class assigned");
            showEmpty(true);
            return;
        }

        String today = DateUtils.getCurrentDate();
        firebaseHelper.getAttendanceByClassAndDate(currentUser.getClassId(), today,
                new FirebaseHelper.OnCompleteListener<List<Attendance>>() {
            @Override
            public void onSuccess(List<Attendance> attendanceList) {
                progressBar.setVisibility(View.GONE);
                if (attendanceList != null && !attendanceList.isEmpty()) {
                    showEmpty(false);
                    displayAttendance(attendanceList);

                    int present = 0;
                    for (Attendance a : attendanceList) {
                        if (a.isPresent()) present++;
                    }
                    tvAttendanceStats.setText("Today: " + present + "/" + attendanceList.size() + " present");
                } else {
                    tvAttendanceStats.setText("No attendance marked today");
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

    private void displayAttendance(List<Attendance> attendanceList) {
        AttendanceAdapter adapter = new AttendanceAdapter(getContext(), attendanceList);
        rvAttendance.setAdapter(adapter);
    }

    private void calculateStats(List<Attendance> attendanceList) {
        int present = 0, absent = 0, late = 0;

        for (Attendance attendance : attendanceList) {
            if (attendance.isPresent()) present++;
            else if (attendance.isAbsent()) absent++;
            else if (attendance.isLate()) late++;
        }

        int total = attendanceList.size();
        double percentage = total > 0 ? (present * 100.0) / total : 0;

        tvAttendanceStats.setText(String.format("Attendance: %.1f%% (%d/%d present)",
                percentage, present, total));
    }

    private void openAttendanceMarker() {
        // Open QR scanner or manual attendance marking
        Toast.makeText(getContext(), "Opening attendance marker...", Toast.LENGTH_SHORT).show();
        // TODO: Implement QR code scanner for attendance
    }

    private void showEmpty(boolean show) {
        tvEmpty.setVisibility(show ? View.VISIBLE : View.GONE);
        rvAttendance.setVisibility(show ? View.GONE : View.VISIBLE);
    }
}

