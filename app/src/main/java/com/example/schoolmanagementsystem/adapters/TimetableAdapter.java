package com.example.schoolmanagementsystem.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.schoolmanagementsystem.R;
import com.example.schoolmanagementsystem.models.TimetableEntry;
import com.example.schoolmanagementsystem.utils.DateUtils;

import java.util.List;

/**
 * Adapter for displaying timetable entries in a RecyclerView
 */
public class TimetableAdapter extends RecyclerView.Adapter<TimetableAdapter.ViewHolder> {

    private final Context context;
    private final List<TimetableEntry> timetable;

    public TimetableAdapter(Context context, List<TimetableEntry> timetable) {
        this.context = context;
        this.timetable = timetable;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_timetable, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        TimetableEntry entry = timetable.get(position);

        holder.tvPeriod.setText("Period " + entry.getPeriod());
        holder.tvSubject.setText(entry.getSubjectName() != null ?
                entry.getSubjectName() : "Subject");
        holder.tvTime.setText(entry.getTimeSlot());
        holder.tvTeacher.setText(entry.getTeacherName() != null ?
                entry.getTeacherName() : "");
        holder.tvRoom.setText(entry.getRoom() != null ?
                "Room: " + entry.getRoom() : "");
    }

    @Override
    public int getItemCount() {
        return timetable.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        TextView tvPeriod, tvSubject, tvTime, tvTeacher, tvRoom;

        ViewHolder(View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.card_timetable);
            tvPeriod = itemView.findViewById(R.id.tv_period);
            tvSubject = itemView.findViewById(R.id.tv_subject);
            tvTime = itemView.findViewById(R.id.tv_time);
            tvTeacher = itemView.findViewById(R.id.tv_teacher);
            tvRoom = itemView.findViewById(R.id.tv_room);
        }
    }
}

