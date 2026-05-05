package com.example.clubregistration.ui;

import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.clubregistration.databinding.ActivityCreateEventBinding;
import com.example.clubregistration.models.Event;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;
import android.widget.ArrayAdapter;
import com.example.clubregistration.models.Club;
import com.google.firebase.database.Query;

public class CreateEventActivity extends AppCompatActivity {
    private ActivityCreateEventBinding binding;
    private DatabaseReference mDatabase;
    private String eventId = null;
    private List<Club> myClubs;
    private List<String> clubNames;
    private String selectedClubId = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCreateEventBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        mDatabase = FirebaseDatabase.getInstance().getReference();
        myClubs = new ArrayList<>();
        clubNames = new ArrayList<>();

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        loadMyClubs();

        // Check if we are editing an existing event
        if (getIntent().hasExtra("EVENT_ID")) {
            eventId = getIntent().getStringExtra("EVENT_ID");
            loadEventData(eventId);
            binding.toolbar.setTitle("Update Event");
            binding.saveEventBtn.setText("Update Event");
        }

        binding.saveEventBtn.setOnClickListener(v -> saveEvent());
    }

    private void loadMyClubs() {
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        Query query = mDatabase.child("clubs").orderByChild("organizerId").equalTo(uid);
        query.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                myClubs.clear();
                clubNames.clear();
                for (DataSnapshot postSnapshot : snapshot.getChildren()) {
                    Club club = postSnapshot.getValue(Club.class);
                    if (club != null && "APPROVED".equals(club.getStatus())) {
                        myClubs.add(club);
                        clubNames.add(club.getName());
                    }
                }
                if (clubNames.isEmpty()) {
                    clubNames.add("No approved clubs found");
                }
                ArrayAdapter<String> adapter = new ArrayAdapter<>(CreateEventActivity.this,
                        android.R.layout.simple_spinner_item, clubNames);
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                binding.spinnerClub.setAdapter(adapter);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void loadEventData(String id) {
        mDatabase.child("events").child(id).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                Event event = dataSnapshot.getValue(Event.class);
                if (event != null) {
                    binding.eventTitle.setText(event.getTitle());
                    binding.eventDescription.setText(event.getDescription());
                    binding.eventDate.setText(event.getDate());
                    binding.eventLocation.setText(event.getLocation());
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Toast.makeText(CreateEventActivity.this, "Error loading event", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void saveEvent() {
        String title = binding.eventTitle.getText().toString();
        String desc = binding.eventDescription.getText().toString();
        String date = binding.eventDate.getText().toString();
        String loc = binding.eventLocation.getText().toString();

        if (title.isEmpty() || desc.isEmpty() || date.isEmpty() || loc.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (eventId == null) {
            eventId = mDatabase.child("events").push().getKey();
        }

        if (myClubs.isEmpty()) {
            Toast.makeText(this, "You need an approved club to create events", Toast.LENGTH_SHORT).show();
            return;
        }

        selectedClubId = myClubs.get(binding.spinnerClub.getSelectedItemPosition()).getId();
        String organizerId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        Event event = new Event(eventId, selectedClubId, title, desc, date, loc, organizerId);
        event.setStatus("PENDING"); // New/Edited events need re-approval

        if (eventId != null) {
            mDatabase.child("events").child(eventId).setValue(event)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Event submitted for approval", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error saving event", Toast.LENGTH_SHORT).show();
                });
        }
    }
}
