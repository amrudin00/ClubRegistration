package com.example.clubregistration.ui;

import android.content.Intent;
import com.example.clubregistration.R;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.clubregistration.databinding.ActivityAdminDashboardBinding;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.example.clubregistration.utils.SampleDataSeeder;
import com.google.firebase.database.ValueEventListener;
import android.view.Menu;
import android.view.MenuItem;
import com.example.clubregistration.models.User;
import com.example.clubregistration.ui.adapters.RecentActivityAdapter;
import androidx.recyclerview.widget.LinearLayoutManager;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.example.clubregistration.models.Club;
import com.example.clubregistration.models.Event;


public class AdminDashboardActivity extends AppCompatActivity {
    private ActivityAdminDashboardBinding binding;
    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;
    private RecentActivityAdapter activityAdapter;
    private List<String> activityList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAdminDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        mAuth = FirebaseAuth.getInstance();
        mDatabase = FirebaseDatabase.getInstance().getReference();

        setSupportActionBar(binding.toolbar);
        loadAdminData();
        loadStats();
        setupRecentActivity();

        binding.btnSeedData.setOnClickListener(v -> {
            SampleDataSeeder.seedData(new SampleDataSeeder.SeedingCallback() {
                @Override
                public void onSuccess() {
                    Toast.makeText(AdminDashboardActivity.this, "Sample data seeded successfully!", Toast.LENGTH_SHORT).show();
                }

                @Override
                public void onFailure(Exception e) {
                    Toast.makeText(AdminDashboardActivity.this, "Failed to seed data: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });

        binding.cardViewClubs.setOnClickListener(v -> {
            startActivity(new Intent(this, ClubsListActivity.class));
        });

        binding.cardViewEvents.setOnClickListener(v -> {
            startActivity(new Intent(this, EventsListActivity.class));
        });

        binding.cardManageStudents.setOnClickListener(v -> {
            Intent intent = new Intent(this, UserListActivity.class);
            intent.putExtra("ROLE_FILTER", "STUDENT");
            startActivity(intent);
        });

        binding.cardBroadcast.setOnClickListener(v -> {
            // Show broadcast dialog
            showBroadcastDialog();
        });

        binding.cardOrganizerRequests.setOnClickListener(v -> {
            Intent intent = new Intent(this, UserListActivity.class);
            intent.putExtra("SHOW_REQUESTS", true);
            startActivity(intent);
        });

        binding.cardManageCategories.setOnClickListener(v -> {
            startActivity(new Intent(this, CategoryManagerActivity.class));
        });
    }

    private void showBroadcastDialog() {
        android.widget.EditText input = new android.widget.EditText(this);
        input.setHint("Type your message here...");
        
        new androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Send Broadcast Message")
            .setView(input)
            .setPositiveButton("Send", (dialog, which) -> {
                String msg = input.getText().toString();
                if (!msg.isEmpty()) {
                    sendBroadcast(msg);
                }
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    private void sendBroadcast(String message) {
        String id = mDatabase.child("broadcasts").push().getKey();
        Map<String, Object> broadcast = new HashMap<>();
        broadcast.put("id", id);
        broadcast.put("message", message);
        broadcast.put("timestamp", System.currentTimeMillis());
        broadcast.put("sender", "Admin");

        if (id != null) {
            mDatabase.child("broadcasts").child(id).setValue(broadcast)
                .addOnSuccessListener(aVoid -> Toast.makeText(this, "Broadcast sent to all users", Toast.LENGTH_SHORT).show());
        }
    }

    private void setupRecentActivity() {
        activityList = new ArrayList<>();
        activityAdapter = new RecentActivityAdapter(activityList);
        binding.recentActivityRecycler.setLayoutManager(new LinearLayoutManager(this));
        binding.recentActivityRecycler.setAdapter(activityAdapter);

        // Fetch latest 5 clubs
        mDatabase.child("clubs").limitToLast(5).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                for (DataSnapshot postSnapshot : snapshot.getChildren()) {
                    Club club = postSnapshot.getValue(Club.class);
                    if (club != null) {
                        String msg = "New Club: " + club.getName();
                        if (!activityList.contains(msg)) activityList.add(0, msg);
                    }
                }
                updateActivityList();
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });

        // Fetch latest 5 events
        mDatabase.child("events").limitToLast(5).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                for (DataSnapshot postSnapshot : snapshot.getChildren()) {
                    Event event = postSnapshot.getValue(Event.class);
                    if (event != null) {
                        String msg = "New Event: " + event.getTitle();
                        if (!activityList.contains(msg)) activityList.add(0, msg);
                    }
                }
                updateActivityList();
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });

        // Fetch latest 5 users
        mDatabase.child("users").limitToLast(5).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                for (DataSnapshot postSnapshot : snapshot.getChildren()) {
                    User user = postSnapshot.getValue(User.class);
                    if (user != null) {
                        String msg = user.getName() + " (" + user.getRole() + ")";
                        if (!activityList.contains(msg)) activityList.add(0, msg);
                    }
                }
                updateActivityList();
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });

        // Fetch latest registrations
        mDatabase.child("registrations").limitToLast(5).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                for (DataSnapshot eventSnapshot : snapshot.getChildren()) {
                    String msg = "New User Registered for an Event";
                    if (!activityList.contains(msg)) activityList.add(0, msg);
                }
                updateActivityList();
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void updateActivityList() {
        if (activityList.size() > 10) {
            activityList = activityList.subList(0, 10);
        }
        activityAdapter.notifyDataSetChanged();
    }

    private void loadAdminData() {
        String uid = mAuth.getCurrentUser().getUid();
        mDatabase.child("users").child(uid).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                User user = snapshot.getValue(User.class);
                if (user != null) {
                    binding.adminName.setText(user.getName());
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void loadStats() {
        mDatabase.child("users").orderByChild("role").equalTo("STUDENT").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                binding.tvTotalStudents.setText(String.valueOf(snapshot.getChildrenCount()));
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });

        mDatabase.child("events").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                binding.tvTotalEvents.setText(String.valueOf(snapshot.getChildrenCount()));
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });

        mDatabase.child("clubs").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                binding.tvTotalClubs.setText(String.valueOf(snapshot.getChildrenCount()));
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.admin_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            mAuth.signOut();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return true;
        } else if (item.getItemId() == R.id.action_edit_profile) {
            startActivity(new Intent(this, EditProfileActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
