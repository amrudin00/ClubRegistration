package com.example.clubregistration.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.clubregistration.databinding.ActivityMemberListBinding;
import com.example.clubregistration.models.User;
import com.example.clubregistration.ui.adapters.UserAdapter;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class MemberListActivity extends AppCompatActivity implements UserAdapter.OnUserClickListener {
    private ActivityMemberListBinding binding;
    private DatabaseReference mDatabase;
    private List<User> memberList;
    private UserAdapter adapter;
    private String targetId;
    private String targetType; // CLUB or EVENT
    private String organizerId;
    private String currentUserRole = "STUDENT";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMemberListBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        targetId = getIntent().getStringExtra("TARGET_ID");
        targetType = getIntent().getStringExtra("TARGET_TYPE");
        organizerId = getIntent().getStringExtra("ORGANIZER_ID");
        String title = getIntent().getStringExtra("TARGET_NAME");

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(title != null ? title + " Members" : "Members");
        }
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        mDatabase = FirebaseDatabase.getInstance().getReference();
        memberList = new ArrayList<>();
        adapter = new UserAdapter(memberList, this);

        binding.memberRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        binding.memberRecyclerView.setAdapter(adapter);

        fetchCurrentUserRole();
        loadMembers();
    }

    private void fetchCurrentUserRole() {
        String uid = com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser().getUid();
        mDatabase.child("users").child(uid).child("role").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                currentUserRole = snapshot.getValue(String.class);
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void loadMembers() {
        binding.progressBar.setVisibility(View.VISIBLE);
        String node = "EVENT".equals(targetType) ? "registrations" : "memberships";
        
        mDatabase.child(node).child(targetId).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                List<String> userIds = new ArrayList<>();
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    userIds.add(snapshot.getKey());
                }
                
                if (userIds.isEmpty()) {
                    binding.progressBar.setVisibility(View.GONE);
                    binding.emptyStateText.setVisibility(View.VISIBLE);
                    memberList.clear();
                    adapter.notifyDataSetChanged();
                } else {
                    fetchUserDetails(userIds);
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                binding.progressBar.setVisibility(View.GONE);
            }
        });
    }

    private void fetchUserDetails(List<String> userIds) {
        mDatabase.child("users").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                memberList.clear();
                for (String uid : userIds) {
                    User user = dataSnapshot.child(uid).getValue(User.class);
                    if (user != null) {
                        memberList.add(user);
                    }
                }
                adapter.notifyDataSetChanged();
                binding.progressBar.setVisibility(View.GONE);
                binding.emptyStateText.setVisibility(memberList.isEmpty() ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                binding.progressBar.setVisibility(View.GONE);
            }
        });
    }

    @Override
    public void onUserClick(User user) {
        String uid = com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser().getUid();
        
        // Show removal option if admin or organizer
        if ("ADMIN".equals(currentUserRole) || uid.equals(organizerId)) {
            String action = "EVENT".equals(targetType) ? "Remove from Event" : "Remove from Club";
            
            new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle(user.getName())
                .setItems(new String[]{action, "Cancel"}, (dialog, which) -> {
                    if (which == 0) {
                        confirmRemoval(user);
                    }
                })
                .show();
        }
    }

    private void confirmRemoval(User user) {
        new androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Confirm Removal")
            .setMessage("Are you sure you want to remove " + user.getName() + "?")
            .setPositiveButton("Remove", (dialog, which) -> removeUser(user))
            .setNegativeButton("Cancel", null)
            .show();
    }

    private void removeUser(User user) {
        String node = "EVENT".equals(targetType) ? "registrations" : "memberships";
        mDatabase.child(node).child(targetId).child(user.getId()).removeValue()
            .addOnSuccessListener(aVoid -> Toast.makeText(this, "Removed successfully", Toast.LENGTH_SHORT).show());
    }
}
