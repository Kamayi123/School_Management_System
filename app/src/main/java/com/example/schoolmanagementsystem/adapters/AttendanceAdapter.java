package com.example.schoolmanagementsystem.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.schoolmanagementsystem.R;
import com.example.schoolmanagementsystem.models.Attendance;
import com.example.schoolmanagementsystem.utils.DateUtils;

import java.util.List;

/**
 * Adapter for displaying attendance records in a RecyclerView
 */
public class AttendanceAdapter extends RecyclerView.Adapter<AttendanceAdapter.ViewHolder> {

    private final Context context;
    private final List<Attendance> attendanceList;

    public AttendanceAdapter(Context context, List<Attendance> attendanceList) {
        this.context = context;
        this.attendanceList = attendanceList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_attendance, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Attendance attendance = attendanceList.get(position);

        holder.tvDate.setText(DateUtils.formatDate(attendance.getDate()));
        holder.tvStudentName.setText(attendance.getStudentName() != null ?
                attendance.getStudentName() : "Student");

        String status = attendance.getStatus();
        holder.tvStatus.setText(capitalizeFirst(status));

        int colorRes;
        int iconRes;

        switch (status.toLowerCase()) {
            case "present":
                colorRes = R.color.status_present;
                iconRes = R.drawable.ic_check_circle;
                break;
            case "absent":
                colorRes = R.color.status_absent;
                iconRes = R.drawable.ic_cancel;
                break;
            case "late":
                colorRes = R.color.status_late;
                iconRes = R.drawable.ic_schedule;
                break;
            case "excused":
                colorRes = R.color.status_excused;
                iconRes = R.drawable.ic_info;
                break;
            default:
                colorRes = R.color.text_secondary;
                iconRes = R.drawable.ic_help;
        }

        holder.tvStatus.setTextColor(ContextCompat.getColor(context, colorRes));
        holder.ivStatus.setImageResource(iconRes);
        holder.ivStatus.setColorFilter(ContextCompat.getColor(context, colorRes));

        if (attendance.getRemarks() != null && !attendance.getRemarks().isEmpty()) {
            holder.tvRemarks.setVisibility(View.VISIBLE);
            holder.tvRemarks.setText(attendance.getRemarks());
        } else {
            holder.tvRemarks.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return attendanceList.size();
    }

    private String capitalizeFirst(String text) {
        if (text == null || text.isEmpty()) return "";
        return text.substring(0, 1).toUpperCase() + text.substring(1).toLowerCase();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvDate, tvStudentName, tvStatus, tvRemarks;
        ImageView ivStatus;

        ViewHolder(View itemView) {
            super(itemView);
            tvDate = itemView.findViewById(R.id.tv_date);
            tvStudentName = itemView.findViewById(R.id.tv_student_name);
            tvStatus = itemView.findViewById(R.id.tv_status);
            tvRemarks = itemView.findViewById(R.id.tv_remarks);
            ivStatus = itemView.findViewById(R.id.iv_status);
        }
    }
}

