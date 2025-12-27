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
import com.example.schoolmanagementsystem.models.Event;
import com.example.schoolmanagementsystem.utils.DateUtils;

import java.util.List;

/**
 * Adapter for displaying events in a RecyclerView
 */
public class EventAdapter extends RecyclerView.Adapter<EventAdapter.ViewHolder> {

    private final Context context;
    private final List<Event> events;

    public EventAdapter(Context context, List<Event> events) {
        this.context = context;
        this.events = events;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_event, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Event event = events.get(position);

        holder.tvTitle.setText(event.getTitle());
        holder.tvDescription.setText(event.getDescription());
        holder.tvDate.setText(DateUtils.formatDate(event.getDate()));

        if (event.getLocation() != null && !event.getLocation().isEmpty()) {
            holder.tvLocation.setVisibility(View.VISIBLE);
            holder.tvLocation.setText(event.getLocation());
        } else {
            holder.tvLocation.setVisibility(View.GONE);
        }

        if (event.isAllDay()) {
            holder.tvTime.setText("All Day");
        } else if (event.getStartTime() != null) {
            String timeText = DateUtils.formatTime(event.getStartTime());
            if (event.getEndTime() != null) {
                timeText += " - " + DateUtils.formatTime(event.getEndTime());
            }
            holder.tvTime.setText(timeText);
        } else {
            holder.tvTime.setVisibility(View.GONE);
        }

        // Set event type indicator
        int colorRes;
        int iconRes;
        String eventType = event.getEventType();

        if (eventType != null) {
            switch (eventType.toLowerCase()) {
                case "holiday":
                    colorRes = R.color.event_holiday;
                    iconRes = R.drawable.ic_celebration;
                    break;
                case "exam":
                    colorRes = R.color.event_exam;
                    iconRes = R.drawable.ic_assignment;
                    break;
                case "meeting":
                    colorRes = R.color.event_meeting;
                    iconRes = R.drawable.ic_meeting;
                    break;
                case "activity":
                    colorRes = R.color.event_activity;
                    iconRes = R.drawable.ic_activity;
                    break;
                default:
                    colorRes = R.color.primary;
                    iconRes = R.drawable.ic_event;
            }
        } else {
            colorRes = R.color.primary;
            iconRes = R.drawable.ic_event;
        }

        holder.ivEventType.setImageResource(iconRes);
        holder.ivEventType.setColorFilter(ContextCompat.getColor(context, colorRes));
        holder.viewIndicator.setBackgroundColor(ContextCompat.getColor(context, colorRes));
    }

    @Override
    public int getItemCount() {
        return events.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDescription, tvDate, tvTime, tvLocation;
        ImageView ivEventType;
        View viewIndicator;

        ViewHolder(View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tv_title);
            tvDescription = itemView.findViewById(R.id.tv_description);
            tvDate = itemView.findViewById(R.id.tv_date);
            tvTime = itemView.findViewById(R.id.tv_time);
            tvLocation = itemView.findViewById(R.id.tv_location);
            ivEventType = itemView.findViewById(R.id.iv_event_type);
            viewIndicator = itemView.findViewById(R.id.view_indicator);
        }
    }
}

