package com.example.clubregistration.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.clubregistration.databinding.ActivityOrganizerDashboardBinding;
import com.example.clubregistration.models.Broadcast;
import com.google.firebase.auth.FirebaseAuth;
import com.example.clubregistration.models.User;
import com.example.clubregistration.ui.adapters.BroadcastAdapter;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class OrganizerDashboardActivity extends AppCompatActivity {
    private ActivityOrganizerDashboardBinding binding;
    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;
    private List<Broadcast> announcements;
    private BroadcastAdapter broadcastAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityOrganizerDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        mAuth = FirebaseAuth.getInstance();
        mDatabase = FirebaseDatabase.getInstance().getReference();

        loadOrganizerData();
        setupAnnouncements();

        binding.btnCreateClub.setOnClickListener(v -> {
            startActivity(new Intent(this, CreateClubActivity.class));
        });

        binding.btnCreateEvent.setOnClickListener(v -> {
            startActivity(new Intent(this, CreateEventActivity.class));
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
    }

    private void loadOrganizerData() {
        String uid = mAuth.getCurrentUser().getUid();
        mDatabase.child("users").child(uid).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                User user = snapshot.getValue(User.class);
                if (user != null) {
                    binding.tvOrganizerName.setText("Hello, " + user.getName() + "!");
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void setupAnnouncements() {
        announcements = new ArrayList<>();
        broadcastAdapter = new BroadcastAdapter(announcements);
        binding.rvAnnouncements.setLayoutManager(new LinearLayoutManager(this));
        binding.rvAnnouncements.setAdapter(broadcastAdapter);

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
