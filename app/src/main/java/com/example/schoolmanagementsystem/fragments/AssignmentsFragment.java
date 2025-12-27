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
import com.example.schoolmanagementsystem.adapters.AssignmentAdapter;
import com.example.schoolmanagementsystem.models.Assignment;
import com.example.schoolmanagementsystem.models.User;
import com.example.schoolmanagementsystem.utils.FirebaseHelper;
import com.example.schoolmanagementsystem.utils.PreferenceManager;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

/**
 * Assignments Fragment
 * Displays and manages assignments
 */
public class AssignmentsFragment extends Fragment {

    private RecyclerView rvAssignments;
    private ProgressBar progressBar;
    private TextView tvEmpty;
    private FloatingActionButton fabAdd;

    private FirebaseHelper firebaseHelper;
    private User currentUser;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_assignments, container, false);

        firebaseHelper = FirebaseHelper.getInstance();
        currentUser = PreferenceManager.getInstance(requireContext()).getUser();

        initViews(view);
        loadAssignments();

        return view;
    }

    private void initViews(View view) {
        rvAssignments = view.findViewById(R.id.rv_assignments);
        progressBar = view.findViewById(R.id.progress_bar);
        tvEmpty = view.findViewById(R.id.tv_empty);
        fabAdd = view.findViewById(R.id.fab_add);

        rvAssignments.setLayoutManager(new LinearLayoutManager(getContext()));

        // Show add button only for teachers
        if (currentUser != null && currentUser.isTeacher()) {
            fabAdd.setVisibility(View.VISIBLE);
            fabAdd.setOnClickListener(v -> showAddAssignmentDialog());
        } else {
            fabAdd.setVisibility(View.GONE);
        }
    }

    private void loadAssignments() {
        if (currentUser == null) return;

        progressBar.setVisibility(View.VISIBLE);

        FirebaseHelper.OnCompleteListener<List<Assignment>> listener =
                new FirebaseHelper.OnCompleteListener<List<Assignment>>() {
            @Override
            public void onSuccess(List<Assignment> assignments) {
                progressBar.setVisibility(View.GONE);
                if (assignments != null && !assignments.isEmpty()) {
                    showEmpty(false);
                    boolean isTeacher = currentUser.isTeacher();
                    AssignmentAdapter adapter = new AssignmentAdapter(getContext(), assignments, isTeacher);
                    rvAssignments.setAdapter(adapter);
                } else {
                    showEmpty(true);
                }
            }

            @Override
            public void onError(String error) {
                progressBar.setVisibility(View.GONE);
                showEmpty(true);
                Toast.makeText(getContext(), "Error: " + error, Toast.LENGTH_SHORT).show();
            }
        };

        if (currentUser.isTeacher()) {
            firebaseHelper.getAssignmentsByTeacher(currentUser.getId(), listener);
        } else if (currentUser.getClassId() != null) {
            firebaseHelper.getAssignmentsByClass(currentUser.getClassId(), listener);
        } else {
            progressBar.setVisibility(View.GONE);
            showEmpty(true);
        }
    }

    private void showAddAssignmentDialog() {
        AddAssignmentDialogFragment dialog = new AddAssignmentDialogFragment();
        dialog.setOnAssignmentAddedListener(() -> loadAssignments());
        dialog.show(getChildFragmentManager(), "add_assignment");
    }

    private void showEmpty(boolean show) {
        tvEmpty.setVisibility(show ? View.VISIBLE : View.GONE);
        rvAssignments.setVisibility(show ? View.GONE : View.VISIBLE);
    }
}
