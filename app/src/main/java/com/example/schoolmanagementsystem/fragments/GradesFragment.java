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
import com.example.schoolmanagementsystem.adapters.GradeAdapter;
import com.example.schoolmanagementsystem.models.Grade;
import com.example.schoolmanagementsystem.models.User;
import com.example.schoolmanagementsystem.utils.FirebaseHelper;
import com.example.schoolmanagementsystem.utils.PreferenceManager;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.utils.ColorTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Grades Fragment
 * Displays student grades with charts
 */
public class GradesFragment extends Fragment {

    private PieChart pieChart;
    private RecyclerView rvGrades;
    private ProgressBar progressBar;
    private TextView tvEmpty, tvOverallGrade, tvAveragePercent;

    private FirebaseHelper firebaseHelper;
    private User currentUser;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_grades, container, false);

        firebaseHelper = FirebaseHelper.getInstance();
        currentUser = PreferenceManager.getInstance(requireContext()).getUser();

        initViews(view);
        loadGrades();

        return view;
    }

    private void initViews(View view) {
        pieChart = view.findViewById(R.id.pie_chart);
        rvGrades = view.findViewById(R.id.rv_grades);
        progressBar = view.findViewById(R.id.progress_bar);
        tvEmpty = view.findViewById(R.id.tv_empty);
        tvOverallGrade = view.findViewById(R.id.tv_overall_grade);
        tvAveragePercent = view.findViewById(R.id.tv_average_percent);

        rvGrades.setLayoutManager(new LinearLayoutManager(getContext()));

        setupPieChart();
    }

    private void setupPieChart() {
        pieChart.setUsePercentValues(true);
        pieChart.getDescription().setEnabled(false);
        pieChart.setDrawHoleEnabled(true);
        pieChart.setHoleColor(android.graphics.Color.WHITE);
        pieChart.setHoleRadius(40f);
        pieChart.setTransparentCircleRadius(45f);
        pieChart.setEntryLabelTextSize(12f);
    }

    private void loadGrades() {
        if (currentUser == null) return;

        progressBar.setVisibility(View.VISIBLE);

        if (currentUser.isStudent()) {
            loadStudentGrades();
        } else if (currentUser.isTeacher() && currentUser.getClassId() != null) {
            loadClassGrades();
        } else {
            progressBar.setVisibility(View.GONE);
            showEmpty(true);
        }
    }

    private void loadStudentGrades() {
        firebaseHelper.getGradesByStudent(currentUser.getId(),
                new FirebaseHelper.OnCompleteListener<List<Grade>>() {
            @Override
            public void onSuccess(List<Grade> grades) {
                progressBar.setVisibility(View.GONE);
                if (grades != null && !grades.isEmpty()) {
                    showEmpty(false);
                    displayGrades(grades);
                    updateChart(grades);
                    calculateOverall(grades);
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

    private void loadClassGrades() {
        firebaseHelper.getGradesByClass(currentUser.getClassId(),
                new FirebaseHelper.OnCompleteListener<List<Grade>>() {
            @Override
            public void onSuccess(List<Grade> grades) {
                progressBar.setVisibility(View.GONE);
                if (grades != null && !grades.isEmpty()) {
                    showEmpty(false);
                    displayGrades(grades);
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

    private void displayGrades(List<Grade> grades) {
        GradeAdapter adapter = new GradeAdapter(getContext(), grades);
        rvGrades.setAdapter(adapter);
    }

    private void updateChart(List<Grade> grades) {
        Map<String, Integer> gradeCount = new HashMap<>();
        gradeCount.put("A+", 0);
        gradeCount.put("A", 0);
        gradeCount.put("B", 0);
        gradeCount.put("C", 0);
        gradeCount.put("D", 0);
        gradeCount.put("F", 0);

        for (Grade grade : grades) {
            String g = grade.getGrade();
            if (gradeCount.containsKey(g)) {
                gradeCount.put(g, gradeCount.get(g) + 1);
            }
        }

        List<PieEntry> entries = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : gradeCount.entrySet()) {
            if (entry.getValue() > 0) {
                entries.add(new PieEntry(entry.getValue(), entry.getKey()));
            }
        }

        if (!entries.isEmpty()) {
            PieDataSet dataSet = new PieDataSet(entries, "Grades");
            dataSet.setColors(ColorTemplate.MATERIAL_COLORS);
            dataSet.setValueTextSize(14f);

            PieData data = new PieData(dataSet);
            pieChart.setData(data);
            pieChart.invalidate();
            pieChart.setVisibility(View.VISIBLE);
        } else {
            pieChart.setVisibility(View.GONE);
        }
    }

    private void calculateOverall(List<Grade> grades) {
        if (grades.isEmpty()) return;

        double totalPercent = 0;
        for (Grade grade : grades) {
            totalPercent += grade.getPercentage();
        }

        double average = totalPercent / grades.size();
        tvAveragePercent.setText(String.format("%.1f%%", average));

        String overallGrade;
        if (average >= 90) overallGrade = "A+";
        else if (average >= 80) overallGrade = "A";
        else if (average >= 70) overallGrade = "B";
        else if (average >= 60) overallGrade = "C";
        else if (average >= 50) overallGrade = "D";
        else overallGrade = "F";

        tvOverallGrade.setText(overallGrade);
    }

    private void showEmpty(boolean show) {
        tvEmpty.setVisibility(show ? View.VISIBLE : View.GONE);
        rvGrades.setVisibility(show ? View.GONE : View.VISIBLE);
        if (show) {
            pieChart.setVisibility(View.GONE);
        }
    }
}

