package com.example.clubregistration.ui.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.clubregistration.databinding.FragmentListBinding;
import com.example.clubregistration.ui.ClubDetailActivity;
import com.example.clubregistration.models.Club;
import com.example.clubregistration.models.User;
import com.example.clubregistration.ui.adapters.ClubAdapter;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class ClubsFragment extends Fragment {
    private FragmentListBinding binding;
    private DatabaseReference mDatabase;
    private List<Club> clubList;
    private List<String> joinedClubIds;
    private ClubAdapter adapter;
    private String userRole = "STUDENT";
    private List<Club> fullClubList;
    private String currentSearchQuery = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentListBinding.inflate(inflater, container, false);
        mDatabase = FirebaseDatabase.getInstance().getReference();
        
        binding.toolbar.setTitle("");
        
        setupRecyclerView();
        setupSearchAndFilters();
        fetchUserRoleAndLoadClubs();
        
        return binding.getRoot();
    }

    private void setupRecyclerView() {
        clubList = new ArrayList<>();
        fullClubList = new ArrayList<>();
        joinedClubIds = new ArrayList<>();
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.shimmerList.startShimmer();
    }

    private void setupSearchAndFilters() {
        binding.etSearch.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentSearchQuery = s.toString().toLowerCase();
                applyFilters();
            }
            @Override
            public void afterTextChanged(android.text.Editable s) {}
        });
    }



    private void fetchUserRoleAndLoadClubs() {
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        mDatabase.child("users").child(uid).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                User user = snapshot.getValue(User.class);
                if (user != null) {
                    userRole = user.getRole().name();
                }
                fetchJoinedClubs();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void fetchJoinedClubs() {
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        mDatabase.child("memberships").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                joinedClubIds.clear();
                for (DataSnapshot clubSnap : snapshot.getChildren()) {
                    if (clubSnap.hasChild(uid)) {
                        joinedClubIds.add(clubSnap.getKey());
                    }
                }
                loadClubs();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void loadClubs() {
        mDatabase.child("clubs").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                clubList.clear();
                fullClubList.clear();
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    Club club = snapshot.getValue(Club.class);
                    if (club != null) {
                        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
                        boolean isAdmin = "ADMIN".equals(userRole);
                        boolean isApproved = "APPROVED".equals(club.getStatus());
                        boolean isMyPendingClub = "PENDING".equals(club.getStatus()) && uid.equals(club.getOrganizerId());

                        if (isAdmin || isApproved || isMyPendingClub) {
                            fullClubList.add(club);
                        }
                    }
                }
                applyFilters();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(getContext(), "Failed to load clubs", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void applyFilters() {
        clubList.clear();
        for (Club club : fullClubList) {
            boolean matchesSearch = club.getName().toLowerCase().contains(currentSearchQuery) || 
                                    club.getDescription().toLowerCase().contains(currentSearchQuery);
            
            if (matchesSearch) {
                clubList.add(club);
            }
        }
        updateAdapter();
    }

    private void updateAdapter() {
        if (adapter == null) {
            adapter = new ClubAdapter(clubList, userRole, joinedClubIds, new ClubAdapter.OnClubClickListener() {
                @Override
                public void onClubClick(Club club) {
                    Intent intent = new Intent(getActivity(), ClubDetailActivity.class);
                    intent.putExtra("CLUB_ID", club.getId());
                    startActivity(intent);
                }

                @Override
                public void onJoinClick(Club club) {
                    joinClub(club);
                }
            });
            binding.recyclerView.setAdapter(adapter);
        } else {
            adapter.notifyDataSetChanged();
        }
        
        binding.shimmerList.stopShimmer();
        binding.shimmerList.setVisibility(View.GONE);
        
        if (clubList.isEmpty()) {
            binding.recyclerView.setVisibility(View.GONE);
            binding.tvEmptyState.setText("No clubs found");
            binding.tvEmptyState.setVisibility(View.VISIBLE);
        } else {
            binding.recyclerView.setVisibility(View.VISIBLE);
            binding.tvEmptyState.setVisibility(View.GONE);
        }
    }

    private void joinClub(Club club) {
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        mDatabase.child("memberships").child(club.getId()).child(uid).setValue(true)
            .addOnSuccessListener(aVoid -> Toast.makeText(getContext(), "Joined " + club.getName(), Toast.LENGTH_SHORT).show())
            .addOnFailureListener(e -> Toast.makeText(getContext(), "Failed to join", Toast.LENGTH_SHORT).show());
    }
}
