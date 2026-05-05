package com.example.clubregistration.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.clubregistration.databinding.ActivityUserListBinding;
import com.example.clubregistration.models.User;
import com.example.clubregistration.ui.adapters.UserAdapter;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class UserListActivity extends AppCompatActivity implements UserAdapter.OnUserClickListener {
    private ActivityUserListBinding binding;
    private DatabaseReference mDatabase;
    private List<User> userList;
    private UserAdapter adapter;
    private String roleFilter;
    private boolean showRequestsOnly = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityUserListBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        roleFilter = getIntent().getStringExtra("ROLE_FILTER");
        
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            showRequestsOnly = getIntent().getBooleanExtra("SHOW_REQUESTS", false);
            if (showRequestsOnly) {
                getSupportActionBar().setTitle("Organizer Requests");
            } else if (roleFilter != null) {
                getSupportActionBar().setTitle("Manage " + roleFilter + "s");
            }
        }
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        mDatabase = FirebaseDatabase.getInstance().getReference();
        userList = new ArrayList<>();
        adapter = new UserAdapter(userList, this);

        binding.userRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        binding.userRecyclerView.setAdapter(adapter);

        loadUsers();
    }

    private void loadUsers() {
        binding.progressBar.setVisibility(View.VISIBLE);
        mDatabase.child("users").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                userList.clear();
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    User user = snapshot.getValue(User.class);
                    if (user != null) {
                        if (showRequestsOnly) {
                            if (user.isOrganizerRequested()) {
                                userList.add(user);
                            }
                        } else if (roleFilter == null || user.getRole().name().equalsIgnoreCase(roleFilter)) {
                            userList.add(user);
                        }
                    }
                }
                adapter.notifyDataSetChanged();
                binding.progressBar.setVisibility(View.GONE);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                binding.progressBar.setVisibility(View.GONE);
                Toast.makeText(UserListActivity.this, "Failed to load users", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onUserClick(User user) {
        String[] tempOptions = {"Promote to Organizer", "Delete User", "Cancel"};
        if (user.getRole() == User.Role.ORGANIZER) {
            tempOptions[0] = "Demote to Student";
        } else if (user.getRole() == User.Role.ADMIN) {
            tempOptions = new String[]{"Delete User", "Cancel"};
        }

        final String[] options = tempOptions;
        new androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Manage " + user.getName())
            .setItems(options, (dialog, which) -> {
                String selected = options[which];
                if (selected.equals("Promote to Organizer")) {
                    updateUserRole(user, User.Role.ORGANIZER);
                } else if (selected.equals("Demote to Student")) {
                    updateUserRole(user, User.Role.STUDENT);
                } else if (selected.equals("Delete User")) {
                    deleteUser(user);
                }
            })
            .show();
    }

    private void updateUserRole(User user, User.Role newRole) {
        mDatabase.child("users").child(user.getId()).child("role").setValue(newRole.name());
        mDatabase.child("users").child(user.getId()).child("organizerRequested").setValue(false)
            .addOnSuccessListener(aVoid -> Toast.makeText(this, "Role updated to " + newRole, Toast.LENGTH_SHORT).show())
            .addOnFailureListener(e -> Toast.makeText(this, "Failed to update role", Toast.LENGTH_SHORT).show());
    }

    private void deleteUser(User user) {
        String userId = user.getId();
        DatabaseReference rootRef = FirebaseDatabase.getInstance().getReference();

        // 1. Delete user node
        rootRef.child("users").child(userId).removeValue();

        // 2. Cascade delete if Organizer
        if (user.getRole() == User.Role.ORGANIZER) {
            // Delete their clubs
            rootRef.child("clubs").orderByChild("organizerId").equalTo(userId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        for (DataSnapshot clubSnap : snapshot.getChildren()) {
                            clubSnap.getRef().removeValue();
                            // Also delete memberships for these clubs
                            rootRef.child("memberships").child(clubSnap.getKey()).removeValue();
                        }
                    }
                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });

            // Delete their events
            rootRef.child("events").orderByChild("organizerId").equalTo(userId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        for (DataSnapshot eventSnap : snapshot.getChildren()) {
                            eventSnap.getRef().removeValue();
                            // Also delete registrations for these events
                            rootRef.child("registrations").child(eventSnap.getKey()).removeValue();
                        }
                    }
                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });
        }

        // 3. Remove their memberships from other clubs (if Student)
        rootRef.child("memberships").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                for (DataSnapshot clubMembershipSnap : snapshot.getChildren()) {
                    if (clubMembershipSnap.hasChild(userId)) {
                        clubMembershipSnap.child(userId).getRef().removeValue();
                    }
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });

        // 4. Remove their registrations from other events (if Student)
        rootRef.child("registrations").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                for (DataSnapshot eventRegSnap : snapshot.getChildren()) {
                    if (eventRegSnap.hasChild(userId)) {
                        eventRegSnap.child(userId).getRef().removeValue();
                    }
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });

        Toast.makeText(this, "User and associated data deleted", Toast.LENGTH_SHORT).show();
    }
}
