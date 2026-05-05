package com.example.clubregistration.ui.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.example.clubregistration.R;
import com.example.clubregistration.databinding.FragmentAdminBinding;
import com.example.clubregistration.ui.CategoryManagerActivity;
import com.example.clubregistration.ui.UserListActivity;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.auth.FirebaseAuth;

import java.util.HashMap;
import java.util.Map;

public class AdminFragment extends Fragment {
    private FragmentAdminBinding binding;
    private DatabaseReference mDatabase;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentAdminBinding.inflate(inflater, container, false);
        mDatabase = FirebaseDatabase.getInstance().getReference();

        setupStats();
        setupActions();

        return binding.getRoot();
    }

    private void setupStats() {
        mDatabase.child("users").orderByChild("role").equalTo("STUDENT").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                View view = binding.statUsers.getRoot();
                ((TextView)view.findViewById(R.id.tv_stat_value)).setText(String.valueOf(snapshot.getChildrenCount()));
                ((TextView)view.findViewById(R.id.tv_stat_label)).setText("Students");
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });

        mDatabase.child("clubs").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                View view = binding.statClubs.getRoot();
                ((TextView)view.findViewById(R.id.tv_stat_value)).setText(String.valueOf(snapshot.getChildrenCount()));
                ((TextView)view.findViewById(R.id.tv_stat_label)).setText("Clubs");
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void setupActions() {
        binding.cardOrganizerRequests.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), UserListActivity.class);
            intent.putExtra("SHOW_REQUESTS", true);
            startActivity(intent);
        });

        binding.cardBroadcast.setOnClickListener(v -> showBroadcastDialog());

        binding.cardCategories.setOnClickListener(v -> {
            startActivity(new Intent(getActivity(), CategoryManagerActivity.class));
        });
    }

    private void showBroadcastDialog() {
        EditText input = new EditText(getContext());
        input.setHint("Type your message here...");
        
        new AlertDialog.Builder(getContext())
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
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        long timestamp = System.currentTimeMillis();
        
        com.example.clubregistration.models.Broadcast broadcast = new com.example.clubregistration.models.Broadcast(id, "Admin Announcement", message, uid, timestamp);

        if (id != null) {
            mDatabase.child("broadcasts").child(id).setValue(broadcast)
                .addOnSuccessListener(aVoid -> Toast.makeText(getContext(), "Broadcast sent", Toast.LENGTH_SHORT).show());
        }
    }
}
