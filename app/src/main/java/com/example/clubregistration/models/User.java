package com.example.clubregistration.models;

public class User {
    public enum Role {
        ADMIN, ORGANIZER, STUDENT
    }

    private String id;
    private String name;
    private String email;
    private String profilePic;
    private Role role;
    private boolean organizerRequested = false;

    public User() {
        // Required for Firebase
    }

    public User(String id, String name, String email, Role role) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.role = role;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getProfilePic() { return profilePic; }
    public void setProfilePic(String profilePic) { this.profilePic = profilePic; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public boolean isOrganizerRequested() { return organizerRequested; }
    public void setOrganizerRequested(boolean organizerRequested) { this.organizerRequested = organizerRequested; }
}
