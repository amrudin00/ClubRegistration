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
import com.example.clubregistration.ui.EventDetailActivity;
import com.example.clubregistration.models.Event;
import com.example.clubregistration.models.User;
import com.example.clubregistration.ui.adapters.EventAdapter;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class EventsFragment extends Fragment {
    private FragmentListBinding binding;
    private DatabaseReference mDatabase;
    private List<Event> eventList;
    private List<String> registeredEventIds;
    private EventAdapter adapter;
    private String userRole = "STUDENT";
    private List<Event> fullEventList;
    private String currentSearchQuery = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentListBinding.inflate(inflater, container, false);
        mDatabase = FirebaseDatabase.getInstance().getReference();
        
        binding.toolbar.setTitle("");
        
        setupRecyclerView();
        setupSearchAndFilters();
        fetchUserRoleAndLoadEvents();
        
        return binding.getRoot();
    }

    private void setupRecyclerView() {
        eventList = new ArrayList<>();
        fullEventList = new ArrayList<>();
        registeredEventIds = new ArrayList<>();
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



    private void fetchUserRoleAndLoadEvents() {
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        mDatabase.child("users").child(uid).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                User user = snapshot.getValue(User.class);
                if (user != null) {
                    userRole = user.getRole().name();
                }
                fetchRegisteredEvents();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void fetchRegisteredEvents() {
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        mDatabase.child("registrations").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                registeredEventIds.clear();
                for (DataSnapshot eventSnap : snapshot.getChildren()) {
                    if (eventSnap.hasChild(uid)) {
                        registeredEventIds.add(eventSnap.getKey());
                    }
                }
                loadEvents();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void loadEvents() {
        mDatabase.child("events").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                eventList.clear();
                fullEventList.clear();
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    Event event = snapshot.getValue(Event.class);
                    if (event != null) {
                        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
                        boolean isAdmin = "ADMIN".equals(userRole);
                        boolean isApproved = "APPROVED".equals(event.getStatus());
                        boolean isMyPendingEvent = "PENDING".equals(event.getStatus()) && uid.equals(event.getOrganizerId());

                        if (isAdmin || isApproved || isMyPendingEvent) {
                            fullEventList.add(event);
                        }
                    }
                }
                applyFilters();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(getContext(), "Failed to load events", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void applyFilters() {
        eventList.clear();
        for (Event event : fullEventList) {
            boolean matchesSearch = event.getTitle().toLowerCase().contains(currentSearchQuery) || 
                                    event.getDescription().toLowerCase().contains(currentSearchQuery);
            // Events don't directly have category yet, they belong to a club that has a category.
            // But for now, let's just search by title/desc. 
            // If we want category filter for events, we'd need to fetch the club for each event.
            // Let's keep it simple for now.
            if (matchesSearch) {
                eventList.add(event);
            }
        }
        updateAdapter();
    }

    private void updateAdapter() {
        if (adapter == null) {
            adapter = new EventAdapter(eventList, userRole, registeredEventIds, new EventAdapter.OnEventClickListener() {
                @Override
                public void onEventClick(Event event) {
                    Intent intent = new Intent(getActivity(), EventDetailActivity.class);
                    intent.putExtra("EVENT_ID", event.getId());
                    startActivity(intent);
                }

                @Override
                public void onRegisterClick(Event event) {
                    registerForEvent(event);
                }
            });
            binding.recyclerView.setAdapter(adapter);
        } else {
            adapter.notifyDataSetChanged();
        }
        
        binding.shimmerList.stopShimmer();
        binding.shimmerList.setVisibility(View.GONE);
        
        if (eventList.isEmpty()) {
            binding.recyclerView.setVisibility(View.GONE);
            binding.tvEmptyState.setText("No events found");
            binding.tvEmptyState.setVisibility(View.VISIBLE);
        } else {
            binding.recyclerView.setVisibility(View.VISIBLE);
            binding.tvEmptyState.setVisibility(View.GONE);
        }
    }

    private void registerForEvent(Event event) {
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        mDatabase.child("registrations").child(event.getId()).child(uid).setValue(true)
            .addOnSuccessListener(aVoid -> Toast.makeText(getContext(), "Registered for " + event.getTitle(), Toast.LENGTH_SHORT).show())
            .addOnFailureListener(e -> Toast.makeText(getContext(), "Failed to register", Toast.LENGTH_SHORT).show());
    }
}
