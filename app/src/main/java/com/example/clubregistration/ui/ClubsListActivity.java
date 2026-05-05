package com.example.clubregistration.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.clubregistration.databinding.ActivityClubsListBinding;
import com.example.clubregistration.models.Club;
import com.example.clubregistration.ui.adapters.ClubAdapter;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ClubsListActivity extends AppCompatActivity implements ClubAdapter.OnClubClickListener {
    private ActivityClubsListBinding binding;
    private DatabaseReference mDatabase;
    private List<Club> clubList;
    private ClubAdapter adapter;
    private String userRole = "STUDENT";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityClubsListBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        mDatabase = FirebaseDatabase.getInstance().getReference();
        fetchUserRole();
        clubList = new ArrayList<>();
        // Adapter will be initialized in fetchUserRole
    }

    private void fetchUserRole() {
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        mDatabase.child("users").child(uid).child("role").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                userRole = snapshot.getValue(String.class);
                if (userRole == null) userRole = "STUDENT";
                
                adapter = new ClubAdapter(clubList, userRole, new ArrayList<>(), ClubsListActivity.this);
                binding.clubsRecyclerView.setLayoutManager(new LinearLayoutManager(ClubsListActivity.this));
                binding.clubsRecyclerView.setAdapter(adapter);
                loadClubs();
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void loadClubs() {
        binding.progressBar.setVisibility(View.VISIBLE);
        mDatabase.child("clubs").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                clubList.clear();
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    Club club = snapshot.getValue(Club.class);
                    if (club != null) {
                        if ("ADMIN".equals(userRole)) {
                            clubList.add(club);
                        } else if ("APPROVED".equals(club.getStatus())) {
                            clubList.add(club);
                        }
                    }
                }
                adapter.notifyDataSetChanged();
                binding.progressBar.setVisibility(View.GONE);
                binding.emptyStateText.setVisibility(clubList.isEmpty() ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                binding.progressBar.setVisibility(View.GONE);
                Toast.makeText(ClubsListActivity.this, "Failed to load clubs", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onClubClick(Club club) {
        if ("ADMIN".equals(userRole)) {
            showAdminOptions(club);
        } else {
            Toast.makeText(this, club.getName(), Toast.LENGTH_SHORT).show();
        }
    }

    private void showAdminOptions(Club club) {
        String[] options;
        if ("PENDING".equals(club.getStatus())) {
            options = new String[]{"Approve Club", "View Members", "Delete Club", "Cancel"};
        } else {
            options = new String[]{"View Members", "Delete Club", "Cancel"};
        }

        new androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Manage " + club.getName())
            .setItems(options, (dialog, which) -> {
                String selected = options[which];
                if ("Approve Club".equals(selected)) {
                    updateClubStatus(club, "APPROVED");
                } else if ("View Members".equals(selected)) {
                    Intent intent = new Intent(this, MemberListActivity.class);
                    intent.putExtra("TARGET_ID", club.getId());
                    intent.putExtra("TARGET_TYPE", "CLUB");
                    intent.putExtra("TARGET_NAME", club.getName());
                    startActivity(intent);
                } else if ("Delete Club".equals(selected)) {
                    deleteClub(club);
                }
            })
            .show();
    }

    private void updateClubStatus(Club club, String status) {
        mDatabase.child("clubs").child(club.getId()).child("status").setValue(status)
            .addOnSuccessListener(aVoid -> Toast.makeText(this, "Club " + status, Toast.LENGTH_SHORT).show());
    }

    private void deleteClub(Club club) {
        mDatabase.child("clubs").child(club.getId()).removeValue()
            .addOnSuccessListener(aVoid -> Toast.makeText(this, "Club deleted", Toast.LENGTH_SHORT).show());
    }

    @Override
    public void onJoinClick(Club club) {
        joinClub(club);
    }

    private void joinClub(Club club) {
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        
        Map<String, Object> membership = new HashMap<>();
        membership.put("userId", uid);
        membership.put("clubId", club.getId());
        membership.put("clubName", club.getName());
        membership.put("role", "MEMBER");
        membership.put("timestamp", System.currentTimeMillis());

        mDatabase.child("club_members").child(club.getId()).child(uid).setValue(membership)
            .addOnSuccessListener(aVoid -> {
                // Also add to user's joined clubs
                mDatabase.child("users").child(uid).child("joinedClubs").child(club.getId()).setValue(true);
                Toast.makeText(this, "Joined " + club.getName(), Toast.LENGTH_SHORT).show();
            })
            .addOnFailureListener(e -> Toast.makeText(this, "Failed to join club", Toast.LENGTH_SHORT).show());
    }
}
