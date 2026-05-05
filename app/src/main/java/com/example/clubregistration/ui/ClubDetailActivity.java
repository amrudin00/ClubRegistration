package com.example.clubregistration.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.clubregistration.R;
import com.example.clubregistration.databinding.ActivityClubDetailBinding;
import com.example.clubregistration.models.Club;
import com.example.clubregistration.models.User;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class ClubDetailActivity extends AppCompatActivity {
    private ActivityClubDetailBinding binding;
    private DatabaseReference mDatabase;
    private String clubId;
    private Club currentClub;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityClubDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            binding.toolbar.setNavigationOnClickListener(v -> finish());
        }

        mDatabase = FirebaseDatabase.getInstance().getReference();
        clubId = getIntent().getStringExtra("CLUB_ID");

        if (clubId != null) {
            loadClubDetails();
            checkMembership();
            checkUserRole();
        }
    }

    private void loadClubDetails() {
        mDatabase.child("clubs").child(clubId).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                currentClub = snapshot.getValue(Club.class);
                if (currentClub != null) {
                    binding.collapsingToolbar.setTitle(currentClub.getName());
                    binding.tvClubDescription.setText(currentClub.getDescription());
                    
                    if (currentClub.getImageUrl() != null && !currentClub.getImageUrl().isEmpty()) {
                        Glide.with(ClubDetailActivity.this)
                            .load(currentClub.getImageUrl())
                            .placeholder(R.color.glass_overlay)
                            .centerCrop()
                            .error(R.drawable.ic_launcher_background)
                            .into(binding.ivClubCover);
                    }

                    // Fetch Organizer Name
                    mDatabase.child("users").child(currentClub.getOrganizerId()).child("name").addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot snapshot) {
                            String name = snapshot.getValue(String.class);
                            binding.tvOrganizerName.setText("Managed by: " + (name != null ? name : "Unknown"));
                        }
                        @Override
                        public void onCancelled(@NonNull DatabaseError error) {}
                    });
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void checkMembership() {
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        mDatabase.child("memberships").child(clubId).child(uid).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    binding.btnJoinClub.setText("Leave Club");
                    binding.btnJoinClub.setEnabled(true);
                    binding.btnJoinClub.setAlpha(1.0f);
                    binding.btnJoinClub.setBackgroundColor(getResources().getColor(R.color.error));
                    binding.btnJoinClub.setOnClickListener(v -> leaveClub());
                } else {
                    binding.btnJoinClub.setText("Join Club");
                    binding.btnJoinClub.setEnabled(true);
                    binding.btnJoinClub.setAlpha(1.0f);
                    binding.btnJoinClub.setBackgroundColor(getResources().getColor(R.color.primary));
                    binding.btnJoinClub.setOnClickListener(v -> joinClub());
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void leaveClub() {
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        mDatabase.child("memberships").child(clubId).child(uid).removeValue()
            .addOnSuccessListener(aVoid -> Toast.makeText(this, "You have left the club", Toast.LENGTH_SHORT).show());
    }

    private void checkUserRole() {
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        mDatabase.child("users").child(uid).child("role").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                String role = snapshot.getValue(String.class);
                if ("ADMIN".equals(role)) {
                    if (currentClub != null && "PENDING".equals(currentClub.getStatus())) {
                        binding.btnApproveClub.setVisibility(View.VISIBLE);
                        binding.btnApproveClub.setOnClickListener(v -> approveClub());
                    }
                }
                
                if ("ADMIN".equals(role) || (currentClub != null && uid.equals(currentClub.getOrganizerId()))) {
                    binding.btnViewMembers.setVisibility(View.VISIBLE);
                    binding.btnViewMembers.setOnClickListener(v -> {
                        android.content.Intent intent = new android.content.Intent(ClubDetailActivity.this, MemberListActivity.class);
                        intent.putExtra("TARGET_ID", clubId);
                        intent.putExtra("TARGET_TYPE", "CLUB");
                        intent.putExtra("TARGET_NAME", currentClub.getName());
                        intent.putExtra("ORGANIZER_ID", currentClub.getOrganizerId());
                        startActivity(intent);
                    });

                    binding.btnEditClub.setVisibility(View.VISIBLE);
                    binding.btnEditClub.setOnClickListener(v -> {
                        android.content.Intent intent = new android.content.Intent(ClubDetailActivity.this, CreateClubActivity.class);
                        intent.putExtra("CLUB_ID", clubId);
                        startActivity(intent);
                    });

                    binding.btnDeleteClub.setVisibility(View.VISIBLE);
                    binding.btnDeleteClub.setOnClickListener(v -> deleteClub());
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void joinClub() {
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        mDatabase.child("memberships").child(clubId).child(uid).setValue(true)
            .addOnSuccessListener(aVoid -> Toast.makeText(this, "Welcome to " + currentClub.getName(), Toast.LENGTH_SHORT).show());
    }

    private void approveClub() {
        mDatabase.child("clubs").child(clubId).child("status").setValue("APPROVED")
            .addOnSuccessListener(aVoid -> {
                Toast.makeText(this, "Club Approved Successfully!", Toast.LENGTH_SHORT).show();
                binding.btnApproveClub.setVisibility(View.GONE);
                currentClub.setStatus("APPROVED");
            })
            .addOnFailureListener(e -> Toast.makeText(this, "Failed to approve club", Toast.LENGTH_SHORT).show());
    }

    private void deleteClub() {
        new androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Delete Club")
            .setMessage("Are you sure you want to delete this club? This will also delete all events and memberships associated with it. This action cannot be undone.")
            .setPositiveButton("Delete", (dialog, which) -> {
                // Delete memberships
                mDatabase.child("memberships").child(clubId).removeValue();
                
                // Delete associated events
                mDatabase.child("events").orderByChild("clubId").equalTo(clubId).addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        for (DataSnapshot eventSnapshot : snapshot.getChildren()) {
                            String eventId = eventSnapshot.getKey();
                            if (eventId != null) {
                                // Delete event registrations
                                mDatabase.child("registrations").child(eventId).removeValue();
                                // Delete the event
                                eventSnapshot.getRef().removeValue();
                            }
                        }
                        
                        // Finally delete the club itself
                        mDatabase.child("clubs").child(clubId).removeValue()
                            .addOnSuccessListener(aVoid -> {
                                Toast.makeText(ClubDetailActivity.this, "Club and all associated data deleted", Toast.LENGTH_SHORT).show();
                                finish();
                            });
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(ClubDetailActivity.this, "Failed to delete associated data", Toast.LENGTH_SHORT).show();
                    }
                });
            })
            .setNegativeButton("Cancel", null)
            .show();
    }
}
