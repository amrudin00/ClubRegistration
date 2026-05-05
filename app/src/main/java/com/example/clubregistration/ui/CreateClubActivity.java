package com.example.clubregistration.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.clubregistration.databinding.ActivityCreateClubBinding;
import com.example.clubregistration.models.Club;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class CreateClubActivity extends AppCompatActivity {
    private ActivityCreateClubBinding binding;
    private DatabaseReference mDatabase;
    private String clubId = null;
    private Club currentClub;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCreateClubBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        mDatabase = FirebaseDatabase.getInstance().getReference();

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        if (getIntent().hasExtra("CLUB_ID")) {
            clubId = getIntent().getStringExtra("CLUB_ID");
            loadClubData();
            binding.toolbar.setTitle("Update Club");
            binding.btnCreateClub.setText("Update Club");
        }

        binding.btnCreateClub.setOnClickListener(v -> saveClub());
    }

    private void loadClubData() {
        mDatabase.child("clubs").child(clubId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                currentClub = snapshot.getValue(Club.class);
                if (currentClub != null) {
                    binding.etClubName.setText(currentClub.getName());
                    binding.etClubDesc.setText(currentClub.getDescription());
                    // Category selection will happen after categories load
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }



    private void saveClub() {
        String name = binding.etClubName.getText().toString().trim();
        String desc = binding.etClubDesc.getText().toString().trim();
        String category = "General";

        if (name.isEmpty() || desc.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (clubId == null) {
            clubId = mDatabase.child("clubs").push().getKey();
        }

        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        Club club = new Club(clubId, name, desc, category, uid);
        club.setStatus("PENDING"); 

        if (clubId != null) {
            mDatabase.child("clubs").child(clubId).setValue(club)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Club saved! Waiting for approval.", Toast.LENGTH_LONG).show();
                    finish();
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Failed to save club", Toast.LENGTH_SHORT).show());
        }
    }
}
