package com.example.schoolmanagementsystem.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.schoolmanagementsystem.R;
import com.example.schoolmanagementsystem.models.Assignment;
import com.example.schoolmanagementsystem.utils.DateUtils;

import java.util.List;

/**
 * Adapter for displaying assignments in a RecyclerView
 */
public class AssignmentAdapter extends RecyclerView.Adapter<AssignmentAdapter.ViewHolder> {

    private final Context context;
    private final List<Assignment> assignments;
    private final boolean isTeacher;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(Assignment assignment);
    }

    public AssignmentAdapter(Context context, List<Assignment> assignments, boolean isTeacher) {
        this.context = context;
        this.assignments = assignments;
        this.isTeacher = isTeacher;
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_assignment, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Assignment assignment = assignments.get(position);

        holder.tvTitle.setText(assignment.getTitle());
        holder.tvDescription.setText(assignment.getDescription());
        holder.tvSubject.setText(assignment.getSubjectName() != null ?
                assignment.getSubjectName() : "General");
        holder.tvDueDate.setText("Due: " + DateUtils.formatDate(assignment.getDueDate()));
        holder.tvMarks.setText(assignment.getTotalMarks() + " marks");

        // Show teacher name for students
        if (!isTeacher && assignment.getTeacherName() != null) {
            holder.tvTeacher.setVisibility(View.VISIBLE);
            holder.tvTeacher.setText("By: " + assignment.getTeacherName());
        } else {
            holder.tvTeacher.setVisibility(View.GONE);
        }

        // Highlight overdue assignments
        if (DateUtils.isPast(assignment.getDueDate())) {
            holder.cardView.setCardBackgroundColor(
                    ContextCompat.getColor(context, R.color.color_overdue));
            holder.tvStatus.setVisibility(View.VISIBLE);
            holder.tvStatus.setText("Overdue");
        } else {
            holder.cardView.setCardBackgroundColor(
                    ContextCompat.getColor(context, R.color.white));

            long daysUntil = DateUtils.getDaysUntil(assignment.getDueDate());
            if (daysUntil <= 2) {
                holder.tvStatus.setVisibility(View.VISIBLE);
                holder.tvStatus.setText(daysUntil == 0 ? "Due Today" : daysUntil + " day(s) left");
            } else {
                holder.tvStatus.setVisibility(View.GONE);
            }
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(assignment);
            }
        });
    }

    @Override
    public int getItemCount() {
        return assignments.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        TextView tvTitle, tvDescription, tvSubject, tvDueDate, tvMarks, tvTeacher, tvStatus;

        ViewHolder(View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.card_assignment);
            tvTitle = itemView.findViewById(R.id.tv_title);
            tvDescription = itemView.findViewById(R.id.tv_description);
            tvSubject = itemView.findViewById(R.id.tv_subject);
            tvDueDate = itemView.findViewById(R.id.tv_due_date);
            tvMarks = itemView.findViewById(R.id.tv_marks);
            tvTeacher = itemView.findViewById(R.id.tv_teacher);
            tvStatus = itemView.findViewById(R.id.tv_status);
        }
    }
}

