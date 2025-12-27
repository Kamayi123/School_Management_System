package com.example.schoolmanagementsystem.adapters;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.schoolmanagementsystem.R;
import com.example.schoolmanagementsystem.models.StudyMaterial;
import com.example.schoolmanagementsystem.utils.DateUtils;

import java.util.List;

/**
 * Adapter for displaying study materials in a RecyclerView
 */
public class MaterialAdapter extends RecyclerView.Adapter<MaterialAdapter.ViewHolder> {

    private final Context context;
    private final List<StudyMaterial> materials;

    public MaterialAdapter(Context context, List<StudyMaterial> materials) {
        this.context = context;
        this.materials = materials;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_material, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        StudyMaterial material = materials.get(position);

        holder.tvTitle.setText(material.getTitle());
        holder.tvDescription.setText(material.getDescription());
        holder.tvSubject.setText(material.getSubjectName() != null ?
                material.getSubjectName() : "General");
        holder.tvTeacher.setText(material.getTeacherName() != null ?
                "By: " + material.getTeacherName() : "");
        holder.tvDate.setText(DateUtils.getRelativeTime(material.getCreatedAt()));
        holder.tvFileSize.setText(material.getFormattedFileSize());

        // Set file type icon
        int iconRes = R.drawable.ic_file;
        if (material.getFileType() != null) {
            switch (material.getFileType().toLowerCase()) {
                case "pdf":
                    iconRes = R.drawable.ic_pdf;
                    break;
                case "video":
                    iconRes = R.drawable.ic_video;
                    break;
                case "image":
                    iconRes = R.drawable.ic_image;
                    break;
                case "document":
                    iconRes = R.drawable.ic_document;
                    break;
            }
        }
        holder.ivFileType.setImageResource(iconRes);

        // Open file on click
        holder.itemView.setOnClickListener(v -> {
            if (material.getFileUrl() != null && !material.getFileUrl().isEmpty()) {
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(material.getFileUrl()));
                context.startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() {
        return materials.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDescription, tvSubject, tvTeacher, tvDate, tvFileSize;
        ImageView ivFileType;

        ViewHolder(View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tv_title);
            tvDescription = itemView.findViewById(R.id.tv_description);
            tvSubject = itemView.findViewById(R.id.tv_subject);
            tvTeacher = itemView.findViewById(R.id.tv_teacher);
            tvDate = itemView.findViewById(R.id.tv_date);
            tvFileSize = itemView.findViewById(R.id.tv_file_size);
            ivFileType = itemView.findViewById(R.id.iv_file_type);
        }
    }
}

