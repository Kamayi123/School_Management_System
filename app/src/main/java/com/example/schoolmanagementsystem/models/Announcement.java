package com.example.schoolmanagementsystem.models;

import java.io.Serializable;

/**
 * Announcement model class
 */
public class Announcement implements Serializable {

    private String id;
    private String title;
    private String content;
    private String authorId;
    private String authorName;
    private String targetAudience; // "all", "students", "teachers", "class_id"
    private String classId; // If targeting specific class
    private String createdAt;
    private boolean isImportant;
    private String attachmentUrl;

    // Default constructor for Firebase
    public Announcement() {}

    public Announcement(String title, String content, String authorId, String targetAudience) {
        this.title = title;
        this.content = content;
        this.authorId = authorId;
        this.targetAudience = targetAudience;
        this.createdAt = String.valueOf(System.currentTimeMillis());
        this.isImportant = false;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getAuthorId() { return authorId; }
    public void setAuthorId(String authorId) { this.authorId = authorId; }

    public String getAuthorName() { return authorName; }
    public void setAuthorName(String authorName) { this.authorName = authorName; }

    public String getTargetAudience() { return targetAudience; }
    public void setTargetAudience(String targetAudience) { this.targetAudience = targetAudience; }

    public String getClassId() { return classId; }
    public void setClassId(String classId) { this.classId = classId; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public boolean isImportant() { return isImportant; }
    public void setImportant(boolean important) { isImportant = important; }

    public String getAttachmentUrl() { return attachmentUrl; }
    public void setAttachmentUrl(String attachmentUrl) { this.attachmentUrl = attachmentUrl; }
}

