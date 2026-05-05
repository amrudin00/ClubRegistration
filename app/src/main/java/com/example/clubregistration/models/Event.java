package com.example.clubregistration.models;

public class Event {
    private String id;
    private String clubId;
    private String title;
    private String description;
    private String date;
    private String location;
    private String imageUrl;
    private String organizerId;
    private String status = "PENDING"; // PENDING, APPROVED, REJECTED

    public Event() {
        // Required for Firebase
    }

    public Event(String id, String clubId, String title, String description, String date, String location, String organizerId) {
        this.id = id;
        this.clubId = clubId;
        this.title = title;
        this.description = description;
        this.date = date;
        this.location = location;
        this.organizerId = organizerId;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getClubId() { return clubId; }
    public void setClubId(String clubId) { this.clubId = clubId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getOrganizerId() { return organizerId; }
    public void setOrganizerId(String organizerId) { this.organizerId = organizerId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
