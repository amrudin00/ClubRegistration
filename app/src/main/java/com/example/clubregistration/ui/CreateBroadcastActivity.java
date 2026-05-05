package com.example.clubregistration.ui;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.clubregistration.databinding.ActivityCreateBroadcastBinding;
import com.example.clubregistration.models.Broadcast;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class CreateBroadcastActivity extends AppCompatActivity {
    private ActivityCreateBroadcastBinding binding;
    private DatabaseReference mDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCreateBroadcastBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        mDatabase = FirebaseDatabase.getInstance().getReference();

        binding.btnSendBroadcast.setOnClickListener(v -> sendBroadcast());
    }

    private void sendBroadcast() {
        String title = binding.etBroadcastTitle.getText().toString().trim();
        String message = binding.etBroadcastMessage.getText().toString().trim();

        if (title.isEmpty() || message.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        String broadcastId = mDatabase.child("broadcasts").push().getKey();
        
        long timestamp = System.currentTimeMillis();
        Broadcast broadcast = new Broadcast(broadcastId, title, message, uid, timestamp);

        if (broadcastId != null) {
            mDatabase.child("broadcasts").child(broadcastId).setValue(broadcast)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Announcement sent successfully!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Failed to send", Toast.LENGTH_SHORT).show());
        }
    }
}
