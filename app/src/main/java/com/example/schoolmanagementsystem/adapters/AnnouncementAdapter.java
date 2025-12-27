package com.example.schoolmanagementsystem.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.schoolmanagementsystem.R;
import com.example.schoolmanagementsystem.models.Announcement;
import com.example.schoolmanagementsystem.utils.DateUtils;

import java.util.List;

/**
 * Adapter for displaying announcements in a RecyclerView
 */
public class AnnouncementAdapter extends RecyclerView.Adapter<AnnouncementAdapter.ViewHolder> {

    private final Context context;
    private final List<Announcement> announcements;

    public AnnouncementAdapter(Context context, List<Announcement> announcements) {
        this.context = context;
        this.announcements = announcements;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_announcement, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Announcement announcement = announcements.get(position);

        holder.tvTitle.setText(announcement.getTitle());
        holder.tvContent.setText(announcement.getContent());
        holder.tvAuthor.setText(announcement.getAuthorName() != null ?
                "By: " + announcement.getAuthorName() : "");
        holder.tvTime.setText(DateUtils.getRelativeTime(announcement.getCreatedAt()));

        if (announcement.isImportant()) {
            holder.ivImportant.setVisibility(View.VISIBLE);
        } else {
            holder.ivImportant.setVisibility(View.GONE);
        }

        if (announcement.getAttachmentUrl() != null && !announcement.getAttachmentUrl().isEmpty()) {
            holder.ivAttachment.setVisibility(View.VISIBLE);
        } else {
            holder.ivAttachment.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return announcements.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvContent, tvAuthor, tvTime;
        ImageView ivImportant, ivAttachment;

        ViewHolder(View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tv_title);
            tvContent = itemView.findViewById(R.id.tv_content);
            tvAuthor = itemView.findViewById(R.id.tv_author);
            tvTime = itemView.findViewById(R.id.tv_time);
            ivImportant = itemView.findViewById(R.id.iv_important);
            ivAttachment = itemView.findViewById(R.id.iv_attachment);
        }
    }
}

