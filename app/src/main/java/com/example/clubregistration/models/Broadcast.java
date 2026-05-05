package com.example.clubregistration.models;

public class Broadcast {
    private String id;
    private String title;
    private String message;
    private String organizerId;
    private long timestamp;

    public Broadcast() {}

    public Broadcast(String id, String title, String message, String organizerId, long timestamp) {
        this.id = id;
        this.title = title;
        this.message = message;
        this.organizerId = organizerId;
        this.timestamp = timestamp;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getMessage() { return message; }
    public String getOrganizerId() { return organizerId; }
    public long getTimestamp() { return timestamp; }
}
