package com.example.clubregistration.utils;

import com.example.clubregistration.models.Club;
import com.example.clubregistration.models.Event;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.List;

public class SampleDataSeeder {

    public interface SeedingCallback {
        void onSuccess();
        void onFailure(Exception e);
    }

    public static void seedData(SeedingCallback callback) {
        DatabaseReference mDatabase = FirebaseDatabase.getInstance().getReference();

        List<Club> clubs = new ArrayList<>();
        clubs.add(new Club("c1", "Drama Club", "Expression through performing arts", "Arts", "admin"));
        clubs.get(0).setImageUrl("https://images.unsplash.com/photo-1503091315242-cb8bb9368aae?w=500");
        
        clubs.add(new Club("c2", "Science Club", "Exploring the wonders of the universe", "Science", "admin"));
        clubs.get(1).setImageUrl("https://images.unsplash.com/photo-1507413245164-6160d8298b31?w=500");
        
        clubs.add(new Club("c3", "Debate Club", "Mastering the art of persuasion", "Academic", "admin"));
        clubs.get(2).setImageUrl("https://images.unsplash.com/photo-1475721027785-f74eccf877e2?w=500");
        
        clubs.add(new Club("c4", "Music Club", "Harmony and rhythm for everyone", "Arts", "admin"));
        clubs.get(3).setImageUrl("https://images.unsplash.com/photo-1511671782779-c97d3d27a1d4?w=500");
        
        clubs.add(new Club("c5", "Sports Club", "Fitness and competitive spirit", "Sports", "admin"));
        clubs.get(4).setImageUrl("https://images.unsplash.com/photo-1461896704190-32137b4d1947?w=500");
        
        clubs.add(new Club("c6", "Literature Club", "The beauty of written words", "Academic", "admin"));
        clubs.get(5).setImageUrl("https://images.unsplash.com/photo-1495446815901-a7297e633e8d?w=500");
        
        clubs.add(new Club("c7", "Tech Innovators Club", "Building the future with code", "Technology", "admin"));
        clubs.get(6).setImageUrl("https://images.unsplash.com/photo-1518770660439-4636190af475?w=500");
        
        clubs.add(new Club("c8", "Art & Design Club", "Creativity and visual storytelling", "Arts", "admin"));
        clubs.get(7).setImageUrl("https://images.unsplash.com/photo-1460661419201-fd4cecdf8a8b?w=500");
        
        clubs.add(new Club("c9", "Environmental Club", "Protecting our planet together", "Nature", "admin"));
        clubs.get(8).setImageUrl("https://images.unsplash.com/photo-1473448912268-2022ce9509d8?w=500");
        
        clubs.add(new Club("c10", "Entrepreneurship Club", "Turning ideas into business", "Business", "admin"));
        clubs.get(9).setImageUrl("https://images.unsplash.com/photo-1519389950473-47ba0277781c?w=500");

        List<Event> events = new ArrayList<>();
        events.add(new Event("e1", "c2", "Science Fair", "Annual science exhibition", "2025-06-05", "Innovation Hub", "admin"));
        events.get(0).setImageUrl("https://images.unsplash.com/photo-1532094349884-543bc11b234d?w=500");

        events.add(new Event("e2", "c3", "Debate Competition", "Inter-club debate tournament", "2025-06-10", "Auditorium", "admin"));
        events.get(1).setImageUrl("https://images.unsplash.com/photo-1524178232363-1fb28f74b671?w=500");

        events.add(new Event("e3", "c4", "Annual Music Fest", "Showcasing local talent", "2025-06-15", "Main Hall", "admin"));
        events.get(2).setImageUrl("https://images.unsplash.com/photo-1459749411177-042180ce673b?w=500");

        events.add(new Event("e4", "c7", "Tech Expo", "Latest in student projects", "2025-06-20", "Innovation Lab", "admin"));
        events.get(3).setImageUrl("https://images.unsplash.com/photo-1485827404703-89b55fcc595e?w=500");

        events.add(new Event("e5", "c1", "Drama Night", "Theatrical performances", "2025-06-25", "Theater", "admin"));
        events.get(4).setImageUrl("https://images.unsplash.com/photo-1507676184212-d03ab07a01bf?w=500");

        events.add(new Event("e6", "c8", "Art Showcase", "Gallery of student art", "2025-07-01", "Art Gallery", "admin"));
        events.get(5).setImageUrl("https://images.unsplash.com/photo-1499781350541-7783f6c6a0c8?w=500");

        events.add(new Event("e7", "c9", "Environmental Awareness", "Tree planting and seminar", "2025-07-05", "Community Park", "admin"));
        events.get(6).setImageUrl("https://images.unsplash.com/photo-1542601906990-b4d3fb778b09?w=500");

        events.add(new Event("e8", "c5", "Sports Tournament", "Multi-sport competition", "2025-07-10", "Stadium", "admin"));
        events.get(7).setImageUrl("https://images.unsplash.com/photo-1504450758481-7338eba7524a?w=500");

        events.add(new Event("e9", "c10", "Startup Pitch Day", "Business plan competition", "2025-07-15", "Business Center", "admin"));
        events.get(8).setImageUrl("https://images.unsplash.com/photo-1515187029135-18ee286d815b?w=500");

        events.add(new Event("e10", "c6", "Literature Reading", "Poetry and prose sharing", "2025-07-20", "Library", "admin"));
        events.get(9).setImageUrl("https://images.unsplash.com/photo-1481627834876-b7833e8f5570?w=500");

        // Push clubs
        for (Club club : clubs) {
            mDatabase.child("clubs").child(club.getId()).setValue(club);
        }

        // Push events
        for (Event event : events) {
            mDatabase.child("events").child(event.getId()).setValue(event);
        }

        callback.onSuccess();
    }
}
