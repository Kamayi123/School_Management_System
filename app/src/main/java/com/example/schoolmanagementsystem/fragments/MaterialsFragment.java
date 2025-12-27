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
import com.example.schoolmanagementsystem.adapters.MaterialAdapter;
import com.example.schoolmanagementsystem.models.StudyMaterial;
import com.example.schoolmanagementsystem.models.User;
import com.example.schoolmanagementsystem.utils.FirebaseHelper;
import com.example.schoolmanagementsystem.utils.PreferenceManager;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

/**
 * Materials Fragment
 * Displays study materials for students and teachers
 */
public class MaterialsFragment extends Fragment {

    private RecyclerView rvMaterials;
    private ProgressBar progressBar;
    private TextView tvEmpty;
    private FloatingActionButton fabAdd;

    private FirebaseHelper firebaseHelper;
    private User currentUser;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_materials, container, false);

        firebaseHelper = FirebaseHelper.getInstance();
        currentUser = PreferenceManager.getInstance(requireContext()).getUser();

        initViews(view);
        loadMaterials();

        return view;
    }

    private void initViews(View view) {
        rvMaterials = view.findViewById(R.id.rv_materials);
        progressBar = view.findViewById(R.id.progress_bar);
        tvEmpty = view.findViewById(R.id.tv_empty);
        fabAdd = view.findViewById(R.id.fab_add);

        rvMaterials.setLayoutManager(new LinearLayoutManager(getContext()));

        // Show add button only for teachers
        if (currentUser != null && currentUser.isTeacher()) {
            fabAdd.setVisibility(View.VISIBLE);
            fabAdd.setOnClickListener(v -> showAddMaterialDialog());
        } else {
            fabAdd.setVisibility(View.GONE);
        }
    }

    private void loadMaterials() {
        if (currentUser == null || currentUser.getClassId() == null) {
            progressBar.setVisibility(View.GONE);
            showEmpty(true);
            return;
        }

        progressBar.setVisibility(View.VISIBLE);

        firebaseHelper.getMaterialsByClass(currentUser.getClassId(),
                new FirebaseHelper.OnCompleteListener<List<StudyMaterial>>() {
            @Override
            public void onSuccess(List<StudyMaterial> materials) {
                progressBar.setVisibility(View.GONE);
                if (materials != null && !materials.isEmpty()) {
                    showEmpty(false);
                    MaterialAdapter adapter = new MaterialAdapter(getContext(), materials);
                    rvMaterials.setAdapter(adapter);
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

    private void showAddMaterialDialog() {
        // TODO: Implement add material dialog
    }

    private void showEmpty(boolean show) {
        tvEmpty.setVisibility(show ? View.VISIBLE : View.GONE);
        rvMaterials.setVisibility(show ? View.GONE : View.VISIBLE);
    }
}

