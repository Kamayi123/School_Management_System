package com.example.schoolmanagementsystem.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.schoolmanagementsystem.R;
import com.example.schoolmanagementsystem.models.Grade;

import java.util.List;
import java.util.Locale;

/**
 * Adapter for displaying grades in a RecyclerView
 */
public class GradeAdapter extends RecyclerView.Adapter<GradeAdapter.ViewHolder> {

    private final Context context;
    private final List<Grade> grades;

    public GradeAdapter(Context context, List<Grade> grades) {
        this.context = context;
        this.grades = grades;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_grade, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Grade grade = grades.get(position);

        holder.tvSubject.setText(grade.getSubjectName() != null ?
                grade.getSubjectName() : "Subject");
        holder.tvExamType.setText(grade.getExamType() != null ?
                capitalizeFirst(grade.getExamType()) : "Exam");
        holder.tvMarks.setText(String.format(Locale.getDefault(),
                "%d/%d", grade.getMarksObtained(), grade.getTotalMarks()));
        holder.tvPercentage.setText(String.format(Locale.getDefault(),
                "%.1f%%", grade.getPercentage()));
        holder.tvGrade.setText(grade.getGrade());

        // Color code the grade
        int colorRes;
        switch (grade.getGrade()) {
            case "A+":
            case "A":
                colorRes = R.color.grade_a;
                break;
            case "B":
                colorRes = R.color.grade_b;
                break;
            case "C":
                colorRes = R.color.grade_c;
                break;
            case "D":
                colorRes = R.color.grade_d;
                break;
            default:
                colorRes = R.color.grade_f;
        }
        holder.tvGrade.setTextColor(ContextCompat.getColor(context, colorRes));
    }

    @Override
    public int getItemCount() {
        return grades.size();
    }

    private String capitalizeFirst(String text) {
        if (text == null || text.isEmpty()) return "";
        return text.substring(0, 1).toUpperCase() + text.substring(1).toLowerCase();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvSubject, tvExamType, tvMarks, tvPercentage, tvGrade;

        ViewHolder(View itemView) {
            super(itemView);
            tvSubject = itemView.findViewById(R.id.tv_subject);
            tvExamType = itemView.findViewById(R.id.tv_exam_type);
            tvMarks = itemView.findViewById(R.id.tv_marks);
            tvPercentage = itemView.findViewById(R.id.tv_percentage);
            tvGrade = itemView.findViewById(R.id.tv_grade);
        }
    }
}

