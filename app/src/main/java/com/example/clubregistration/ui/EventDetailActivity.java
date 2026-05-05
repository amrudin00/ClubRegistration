package com.example.clubregistration.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.clubregistration.R;
import com.example.clubregistration.databinding.ActivityEventDetailBinding;
import com.example.clubregistration.models.Event;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class EventDetailActivity extends AppCompatActivity {
    private ActivityEventDetailBinding binding;
    private DatabaseReference mDatabase;
    private String eventId;
    private Event currentEvent;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityEventDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            binding.toolbar.setNavigationOnClickListener(v -> finish());
        }

        mDatabase = FirebaseDatabase.getInstance().getReference();
        eventId = getIntent().getStringExtra("EVENT_ID");

        if (eventId != null) {
            loadEventDetails();
            checkRegistration();
            checkUserRole();
        }
    }

    private void loadEventDetails() {
        mDatabase.child("events").child(eventId).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                currentEvent = snapshot.getValue(Event.class);
                if (currentEvent != null) {
                    binding.collapsingToolbar.setTitle(currentEvent.getTitle());
                    binding.tvEventDescription.setText(currentEvent.getDescription());
                    binding.tvEventDate.setText(currentEvent.getDate());
                    binding.tvEventLocation.setText(currentEvent.getLocation());
                    
                    if (currentEvent.getImageUrl() != null && !currentEvent.getImageUrl().isEmpty()) {
                        Glide.with(EventDetailActivity.this)
                            .load(currentEvent.getImageUrl())
                            .placeholder(R.color.glass_overlay)
                            .centerCrop()
                            .error(R.drawable.ic_launcher_background)
                            .into(binding.ivEventCover);
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void checkRegistration() {
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        mDatabase.child("registrations").child(eventId).child(uid).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    binding.btnRegisterEvent.setText("Unregister");
                    binding.btnRegisterEvent.setEnabled(true);
                    binding.btnRegisterEvent.setAlpha(1.0f);
                    binding.btnRegisterEvent.setBackgroundColor(getResources().getColor(R.color.error));
                    binding.btnRegisterEvent.setOnClickListener(v -> unregisterFromEvent());
                } else {
                    binding.btnRegisterEvent.setText("Register Now");
                    binding.btnRegisterEvent.setEnabled(true);
                    binding.btnRegisterEvent.setAlpha(1.0f);
                    binding.btnRegisterEvent.setBackgroundColor(getResources().getColor(R.color.primary));
                    binding.btnRegisterEvent.setOnClickListener(v -> registerForEvent());
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void unregisterFromEvent() {
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        mDatabase.child("registrations").child(eventId).child(uid).removeValue()
            .addOnSuccessListener(aVoid -> Toast.makeText(this, "Unregistered from " + currentEvent.getTitle(), Toast.LENGTH_SHORT).show());
    }

    private void registerForEvent() {
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        mDatabase.child("registrations").child(eventId).child(uid).setValue(true)
            .addOnSuccessListener(aVoid -> Toast.makeText(this, "Successfully registered for " + currentEvent.getTitle(), Toast.LENGTH_SHORT).show());
    }

    private void checkUserRole() {
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        mDatabase.child("users").child(uid).child("role").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                String role = snapshot.getValue(String.class);
                if ("ADMIN".equals(role)) {
                    if (currentEvent != null && "PENDING".equals(currentEvent.getStatus())) {
                        binding.btnApproveEvent.setVisibility(View.VISIBLE);
                        binding.btnApproveEvent.setOnClickListener(v -> approveEvent());
                    }
                }

                if ("ADMIN".equals(role) || (currentEvent != null && uid.equals(currentEvent.getOrganizerId()))) {
                    binding.btnViewRegistrants.setVisibility(View.VISIBLE);
                    binding.btnViewRegistrants.setOnClickListener(v -> {
                        android.content.Intent intent = new android.content.Intent(EventDetailActivity.this, MemberListActivity.class);
                        intent.putExtra("TARGET_ID", eventId);
                        intent.putExtra("TARGET_TYPE", "EVENT");
                        intent.putExtra("TARGET_NAME", currentEvent.getTitle());
                        intent.putExtra("ORGANIZER_ID", currentEvent.getOrganizerId());
                        startActivity(intent);
                    });

                    binding.btnEditEvent.setVisibility(View.VISIBLE);
                    binding.btnEditEvent.setOnClickListener(v -> {
                        android.content.Intent intent = new android.content.Intent(EventDetailActivity.this, CreateEventActivity.class);
                        intent.putExtra("EVENT_ID", eventId);
                        startActivity(intent);
                    });

                    binding.btnDeleteEvent.setVisibility(View.VISIBLE);
                    binding.btnDeleteEvent.setOnClickListener(v -> cancelEvent());
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void approveEvent() {
        mDatabase.child("events").child(eventId).child("status").setValue("APPROVED")
            .addOnSuccessListener(aVoid -> {
                Toast.makeText(this, "Event Approved Successfully!", Toast.LENGTH_SHORT).show();
                binding.btnApproveEvent.setVisibility(View.GONE);
                currentEvent.setStatus("APPROVED");
            })
            .addOnFailureListener(e -> Toast.makeText(this, "Failed to approve event", Toast.LENGTH_SHORT).show());
    }

    private void cancelEvent() {
        new androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Cancel Event")
            .setMessage("Are you sure you want to cancel this event? This will also remove all registrations.")
            .setPositiveButton("Yes, Cancel", (dialog, which) -> {
                // Delete registrations first
                mDatabase.child("registrations").child(eventId).removeValue();
                
                // Delete event
                mDatabase.child("events").child(eventId).removeValue()
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Event cancelled", Toast.LENGTH_SHORT).show();
                        finish();
                    });
            })
            .setNegativeButton("No", null)
            .show();
    }
}
