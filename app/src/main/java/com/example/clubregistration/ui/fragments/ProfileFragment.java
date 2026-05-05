package com.example.clubregistration.ui.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.clubregistration.databinding.FragmentProfileBinding;
import com.example.clubregistration.models.User;
import com.example.clubregistration.ui.EditProfileActivity;
import com.example.clubregistration.ui.LoginActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class ProfileFragment extends Fragment {
    private FragmentProfileBinding binding;
    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        mAuth = FirebaseAuth.getInstance();
        mDatabase = FirebaseDatabase.getInstance().getReference();

        loadUserProfile();

        binding.btnEditProfile.setOnClickListener(v -> {
            startActivity(new Intent(getActivity(), EditProfileActivity.class));
        });

        binding.btnLogout.setOnClickListener(v -> {
            mAuth.signOut();
            startActivity(new Intent(getActivity(), LoginActivity.class));
            getActivity().finish();
        });

        binding.btnRequestOrganizer.setOnClickListener(v -> requestOrganizerStatus());

        return binding.getRoot();
    }

    private void requestOrganizerStatus() {
        String uid = mAuth.getCurrentUser().getUid();
        mDatabase.child("users").child(uid).child("organizerRequested").setValue(true)
            .addOnSuccessListener(aVoid -> {
                if (isAdded()) {
                    android.widget.Toast.makeText(getActivity(), "Request submitted to Admin", android.widget.Toast.LENGTH_SHORT).show();
                }
            });
    }

    private void loadUserProfile() {
        String uid = mAuth.getCurrentUser().getUid();
        mDatabase.child("users").child(uid).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                User user = snapshot.getValue(User.class);
                if (user != null) {
                    binding.tvName.setText(user.getName());
                    binding.tvEmail.setText(user.getEmail());
                    binding.tvRole.setText(user.getRole().name());
                    
                    if (user.getRole() == User.Role.STUDENT && !user.isOrganizerRequested()) {
                        binding.btnRequestOrganizer.setVisibility(View.VISIBLE);
                    } else if (user.isOrganizerRequested()) {
                        binding.btnRequestOrganizer.setVisibility(View.VISIBLE);
                        binding.btnRequestOrganizer.setText("Request Pending...");
                        binding.btnRequestOrganizer.setEnabled(false);
                        binding.btnRequestOrganizer.setAlpha(0.6f);
                    } else {
                        binding.btnRequestOrganizer.setVisibility(View.GONE);
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }
}
