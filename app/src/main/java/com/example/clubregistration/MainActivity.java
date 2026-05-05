package com.example.clubregistration;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.clubregistration.databinding.ActivityMainBinding;
import com.example.clubregistration.models.User;
import com.example.clubregistration.ui.LoginActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;
    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        mAuth = FirebaseAuth.getInstance();
        mDatabase = FirebaseDatabase.getInstance().getReference();

        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
            return;
        }

        startActivity(new Intent(MainActivity.this, com.example.clubregistration.ui.MainContainerActivity.class));
        finish();
        seedInitialData();
    }

    private void seedInitialData() {
        mDatabase.child("clubs").limitToFirst(1).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if (!dataSnapshot.exists()) {
                    // Add some dummy clubs
                    String club1Id = "club_001";
                    mDatabase.child("clubs").child(club1Id).setValue(new com.example.clubregistration.models.Club(club1Id, "Tech Innovators", "Exploring the latest in technology and software development.", "Technology", "student_uid"));
                    
                    String club2Id = "club_002";
                    mDatabase.child("clubs").child(club2Id).setValue(new com.example.clubregistration.models.Club(club2Id, "Art & Design", "A creative space for artists and designers to collaborate.", "Arts", "student_uid"));

                    String club3Id = "club_003";
                    mDatabase.child("clubs").child(club3Id).setValue(new com.example.clubregistration.models.Club(club3Id, "Sports Club", "Staying fit and competing in various sports activities.", "Sports", "student_uid"));

                    // Add some dummy events
                    String event1Id = "event_001";
                    mDatabase.child("events").child(event1Id).setValue(new com.example.clubregistration.models.Event(event1Id, club1Id, "Hackathon 2026", "Join us for a 24-hour coding challenge.", "2026-05-15", "Innovation Lab", "organizer_uid"));

                    String event2Id = "event_002";
                    mDatabase.child("events").child(event2Id).setValue(new com.example.clubregistration.models.Event(event2Id, club2Id, "Art Exhibition", "Showcasing the best works of our members.", "2026-06-01", "Main Gallery", "organizer_uid"));
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {}
        });
    }
}
