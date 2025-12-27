package com.example.schoolmanagementsystem.fragments;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.example.schoolmanagementsystem.R;
import com.example.schoolmanagementsystem.models.User;
import com.example.schoolmanagementsystem.utils.FirebaseHelper;
import com.example.schoolmanagementsystem.utils.PreferenceManager;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import de.hdodenhof.circleimageview.CircleImageView;

/**
 * Profile Fragment
 * Displays and allows editing of user profile
 */
public class ProfileFragment extends Fragment {

    private CircleImageView ivProfile;
    private TextView tvChangePhoto;
    private EditText etFullName, etEmail, etPhone;
    private EditText etStudentId, etClass, etSection; // Student fields
    private EditText etDepartment, etDesignation; // Teacher fields
    private Button btnSave;
    private ProgressBar progressBar;

    private FirebaseHelper firebaseHelper;
    private PreferenceManager preferenceManager;
    private User currentUser;
    private Uri selectedImageUri;

    private ActivityResultLauncher<Intent> imagePickerLauncher;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        firebaseHelper = FirebaseHelper.getInstance();
        preferenceManager = PreferenceManager.getInstance(requireContext());
        currentUser = preferenceManager.getUser();

        setupImagePicker();
        initViews(view);
        loadUserData();

        return view;
    }

    private void setupImagePicker() {
        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        selectedImageUri = result.getData().getData();
                        if (selectedImageUri != null) {
                            Glide.with(this)
                                    .load(selectedImageUri)
                                    .into(ivProfile);
                        }
                    }
                });
    }

    private void initViews(View view) {
        ivProfile = view.findViewById(R.id.iv_profile);
        tvChangePhoto = view.findViewById(R.id.tv_change_photo);
        etFullName = view.findViewById(R.id.et_full_name);
        etEmail = view.findViewById(R.id.et_email);
        etPhone = view.findViewById(R.id.et_phone);
        etStudentId = view.findViewById(R.id.et_student_id);
        etClass = view.findViewById(R.id.et_class);
        etSection = view.findViewById(R.id.et_section);
        etDepartment = view.findViewById(R.id.et_department);
        etDesignation = view.findViewById(R.id.et_designation);
        btnSave = view.findViewById(R.id.btn_save);
        progressBar = view.findViewById(R.id.progress_bar);

        tvChangePhoto.setOnClickListener(v -> openImagePicker());
        ivProfile.setOnClickListener(v -> openImagePicker());
        btnSave.setOnClickListener(v -> saveProfile());

        // Show/hide role-specific fields
        if (currentUser != null) {
            if (currentUser.isStudent()) {
                showStudentFields(true);
                showTeacherFields(false);
            } else if (currentUser.isTeacher()) {
                showStudentFields(false);
                showTeacherFields(true);
            } else {
                showStudentFields(false);
                showTeacherFields(false);
            }
        }
    }

    private void showStudentFields(boolean show) {
        int visibility = show ? View.VISIBLE : View.GONE;
        etStudentId.setVisibility(visibility);
        etClass.setVisibility(visibility);
        etSection.setVisibility(visibility);
    }

    private void showTeacherFields(boolean show) {
        int visibility = show ? View.VISIBLE : View.GONE;
        etDepartment.setVisibility(visibility);
        etDesignation.setVisibility(visibility);
    }

    private void loadUserData() {
        if (currentUser == null) return;

        etFullName.setText(currentUser.getFullName());
        etEmail.setText(currentUser.getEmail());
        etEmail.setEnabled(false); // Email cannot be changed
        etPhone.setText(currentUser.getPhoneNumber());

        if (currentUser.getProfileImageUrl() != null && !currentUser.getProfileImageUrl().isEmpty()) {
            Glide.with(this)
                    .load(currentUser.getProfileImageUrl())
                    .placeholder(R.drawable.ic_profile_placeholder)
                    .into(ivProfile);
        }

        if (currentUser.isStudent()) {
            etStudentId.setText(currentUser.getStudentId());
            etClass.setText(currentUser.getClassId());
            etSection.setText(currentUser.getSection());
        } else if (currentUser.isTeacher()) {
            etDepartment.setText(currentUser.getDepartment());
            etDesignation.setText(currentUser.getDesignation());
        }
    }

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");
        imagePickerLauncher.launch(Intent.createChooser(intent, "Select Profile Picture"));
    }

    private void saveProfile() {
        if (currentUser == null) return;

        String fullName = etFullName.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();

        if (fullName.isEmpty()) {
            etFullName.setError("Name is required");
            etFullName.requestFocus();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        btnSave.setEnabled(false);

        currentUser.setFullName(fullName);
        currentUser.setPhoneNumber(phone);

        if (currentUser.isStudent()) {
            currentUser.setStudentId(etStudentId.getText().toString().trim());
            currentUser.setSection(etSection.getText().toString().trim());
        } else if (currentUser.isTeacher()) {
            currentUser.setDepartment(etDepartment.getText().toString().trim());
            currentUser.setDesignation(etDesignation.getText().toString().trim());
        }

        if (selectedImageUri != null) {
            uploadImageAndSave();
        } else {
            saveUserToDatabase();
        }
    }

    private void uploadImageAndSave() {
        StorageReference storageRef = FirebaseStorage.getInstance().getReference()
                .child("profile_images")
                .child(currentUser.getId() + ".jpg");

        storageRef.putFile(selectedImageUri)
                .addOnSuccessListener(taskSnapshot -> {
                    storageRef.getDownloadUrl().addOnSuccessListener(uri -> {
                        currentUser.setProfileImageUrl(uri.toString());
                        saveUserToDatabase();
                    });
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    btnSave.setEnabled(true);
                    Toast.makeText(getContext(), "Failed to upload image", Toast.LENGTH_SHORT).show();
                });
    }

    private void saveUserToDatabase() {
        firebaseHelper.updateUser(currentUser, new FirebaseHelper.OnCompleteListener<Void>() {
            @Override
            public void onSuccess(Void result) {
                progressBar.setVisibility(View.GONE);
                btnSave.setEnabled(true);
                preferenceManager.saveUser(currentUser);
                Toast.makeText(getContext(), "Profile updated successfully", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onError(String error) {
                progressBar.setVisibility(View.GONE);
                btnSave.setEnabled(true);
                Toast.makeText(getContext(), "Error: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }
}

