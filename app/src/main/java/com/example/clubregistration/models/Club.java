package com.example.clubregistration.models;

public class Club {
    private String id;
    private String name;
    private String description;
    private String category;
    private String imageUrl;
    private String organizerId;
    private String status = "PENDING"; // PENDING, APPROVED, REJECTED

    public Club() {
        // Required for Firebase
    }

    public Club(String id, String name, String description, String category, String organizerId) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.category = category;
        this.organizerId = organizerId;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getOrganizerId() { return organizerId; }
    public void setOrganizerId(String organizerId) { this.organizerId = organizerId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
