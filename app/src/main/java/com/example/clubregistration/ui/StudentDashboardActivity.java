package com.example.clubregistration.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.clubregistration.databinding.ActivityStudentDashboardBinding;
import com.example.clubregistration.models.Broadcast;
import com.example.clubregistration.ui.adapters.BroadcastAdapter;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class StudentDashboardActivity extends AppCompatActivity {
    private ActivityStudentDashboardBinding binding;
    private FirebaseAuth mAuth;
    private List<Broadcast> announcements;
    private BroadcastAdapter broadcastAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityStudentDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        mAuth = FirebaseAuth.getInstance();
        setupAnnouncements();

        binding.btnViewClubs.setOnClickListener(v -> {
            startActivity(new Intent(this, ClubsListActivity.class));
        });

        binding.btnViewEvents.setOnClickListener(v -> {
            startActivity(new Intent(this, EventsListActivity.class));
        });

        binding.btnMyClubs.setOnClickListener(v -> {
            startActivity(new Intent(this, MyClubsActivity.class));
        });

        binding.btnMyEvents.setOnClickListener(v -> {
            startActivity(new Intent(this, MyEventsActivity.class));
        });


        binding.btnLogout.setOnClickListener(v -> {
            mAuth.signOut();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });

        binding.btnEditProfile.setOnClickListener(v -> {
            startActivity(new Intent(this, EditProfileActivity.class));
        });

        binding.btnRequestOrganizer.setOnClickListener(v -> {
            requestOrganizerRole();
        });
    }

    private void requestOrganizerRole() {
        String uid = mAuth.getCurrentUser().getUid();
        DatabaseReference mDatabase = FirebaseDatabase.getInstance().getReference();
        
        mDatabase.child("users").child(uid).child("organizerRequested").setValue(true)
            .addOnSuccessListener(aVoid -> {
                Toast.makeText(this, "Request sent to Admin", Toast.LENGTH_SHORT).show();
                binding.btnRequestOrganizer.setEnabled(false);
                binding.btnRequestOrganizer.setAlpha(0.5f);
            })
            .addOnFailureListener(e -> Toast.makeText(this, "Failed to send request", Toast.LENGTH_SHORT).show());
    }

    private void setupAnnouncements() {
        announcements = new ArrayList<>();
        broadcastAdapter = new BroadcastAdapter(announcements);
        binding.rvAnnouncements.setLayoutManager(new LinearLayoutManager(this));
        binding.rvAnnouncements.setAdapter(broadcastAdapter);

        DatabaseReference mDatabase = FirebaseDatabase.getInstance().getReference();
        mDatabase.child("broadcasts").limitToLast(10).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                announcements.clear();
                for (DataSnapshot postSnapshot : snapshot.getChildren()) {
                    Broadcast broadcast = postSnapshot.getValue(Broadcast.class);
                    if (broadcast != null) announcements.add(0, broadcast);
                }
                broadcastAdapter.notifyDataSetChanged();
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }
}
