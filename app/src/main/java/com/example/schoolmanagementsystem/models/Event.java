package com.example.schoolmanagementsystem.models;

import java.io.Serializable;

/**
 * Event model class for school calendar
 */
public class Event implements Serializable {

    private String id;
    private String title;
    private String description;
    private String date;
    private String startTime;
    private String endTime;
    private String eventType; // "holiday", "exam", "meeting", "activity", "reminder"
    private String location;
    private String createdBy;
    private String createdAt;
    private boolean isAllDay;

    // Default constructor for Firebase
    public Event() {}

    public Event(String title, String description, String date, String eventType) {
        this.title = title;
        this.description = description;
        this.date = date;
        this.eventType = eventType;
        this.createdAt = String.valueOf(System.currentTimeMillis());
        this.isAllDay = false;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getStartTime() { return startTime; }
    public void setStartTime(String startTime) { this.startTime = startTime; }

    public String getEndTime() { return endTime; }
    public void setEndTime(String endTime) { this.endTime = endTime; }

    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public boolean isAllDay() { return isAllDay; }
    public void setAllDay(boolean allDay) { isAllDay = allDay; }
}

