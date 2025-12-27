package com.example.schoolmanagementsystem.fragments;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.example.schoolmanagementsystem.R;
import com.example.schoolmanagementsystem.models.Assignment;
import com.example.schoolmanagementsystem.models.SchoolClass;
import com.example.schoolmanagementsystem.models.User;
import com.example.schoolmanagementsystem.utils.FirebaseHelper;
import com.example.schoolmanagementsystem.utils.PreferenceManager;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

/**
 * Dialog fragment for adding new assignments
 */
public class AddAssignmentDialogFragment extends DialogFragment {

    private EditText etTitle, etDescription, etDueDate, etTotalMarks;
    private Spinner spinnerClass;
    private Button btnCancel, btnSave;
    private ProgressBar progressBar;

    private FirebaseHelper firebaseHelper;
    private User currentUser;
    private List<SchoolClass> classList = new ArrayList<>();
    private OnAssignmentAddedListener listener;

    public interface OnAssignmentAddedListener {
        void onAssignmentAdded();
    }

    public void setOnAssignmentAddedListener(OnAssignmentAddedListener listener) {
        this.listener = listener;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(DialogFragment.STYLE_NORMAL, R.style.FullScreenDialog);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.dialog_add_assignment, container, false);

        firebaseHelper = FirebaseHelper.getInstance();
        currentUser = PreferenceManager.getInstance(requireContext()).getUser();

        initViews(view);
        loadClasses();

        return view;
    }

    private void initViews(View view) {
        etTitle = view.findViewById(R.id.et_title);
        etDescription = view.findViewById(R.id.et_description);
        etDueDate = view.findViewById(R.id.et_due_date);
        etTotalMarks = view.findViewById(R.id.et_total_marks);
        spinnerClass = view.findViewById(R.id.spinner_class);
        btnCancel = view.findViewById(R.id.btn_cancel);
        btnSave = view.findViewById(R.id.btn_save);
        progressBar = view.findViewById(R.id.progress_bar);

        etDueDate.setOnClickListener(v -> showDatePicker());
        btnCancel.setOnClickListener(v -> dismiss());
        btnSave.setOnClickListener(v -> saveAssignment());
    }

    private void loadClasses() {
        firebaseHelper.getAllClasses(new FirebaseHelper.OnCompleteListener<List<SchoolClass>>() {
            @Override
            public void onSuccess(List<SchoolClass> classes) {
                if (classes != null) {
                    classList = classes;
                    List<String> classNames = new ArrayList<>();
                    classNames.add("Select Class");
                    for (SchoolClass c : classes) {
                        classNames.add(c.getFullName());
                    }

                    ArrayAdapter<String> adapter = new ArrayAdapter<>(
                            requireContext(),
                            android.R.layout.simple_spinner_dropdown_item,
                            classNames);
                    spinnerClass.setAdapter(adapter);
                }
            }

            @Override
            public void onError(String error) {
                Toast.makeText(getContext(), "Error loading classes", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(
                requireContext(),
                (view, year, month, dayOfMonth) -> {
                    String date = String.format(Locale.getDefault(),
                            "%04d-%02d-%02d", year, month + 1, dayOfMonth);
                    etDueDate.setText(date);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        dialog.getDatePicker().setMinDate(System.currentTimeMillis());
        dialog.show();
    }

    private void saveAssignment() {
        String title = etTitle.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String dueDate = etDueDate.getText().toString().trim();
        String marksStr = etTotalMarks.getText().toString().trim();
        int classPosition = spinnerClass.getSelectedItemPosition();

        // Validation
        if (TextUtils.isEmpty(title)) {
            etTitle.setError("Title is required");
            etTitle.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(dueDate)) {
            etDueDate.setError("Due date is required");
            etDueDate.requestFocus();
            return;
        }

        if (classPosition == 0) {
            Toast.makeText(getContext(), "Please select a class", Toast.LENGTH_SHORT).show();
            return;
        }

        int totalMarks = 100; // Default
        if (!TextUtils.isEmpty(marksStr)) {
            try {
                totalMarks = Integer.parseInt(marksStr);
            } catch (NumberFormatException e) {
                etTotalMarks.setError("Invalid marks");
                return;
            }
        }

        SchoolClass selectedClass = classList.get(classPosition - 1);

        progressBar.setVisibility(View.VISIBLE);
        btnSave.setEnabled(false);

        Assignment assignment = new Assignment(
                title,
                description,
                null, // subjectId - can be added later
                selectedClass.getId(),
                currentUser != null ? currentUser.getId() : "",
                dueDate,
                totalMarks
        );

        if (currentUser != null) {
            assignment.setTeacherName(currentUser.getFullName());
        }

        firebaseHelper.saveAssignment(assignment, new FirebaseHelper.OnCompleteListener<String>() {
            @Override
            public void onSuccess(String result) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(getContext(), "Assignment created successfully", Toast.LENGTH_SHORT).show();
                if (listener != null) {
                    listener.onAssignmentAdded();
                }
                dismiss();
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

