package com.example.clubregistration.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.clubregistration.R;
import com.example.clubregistration.databinding.ActivityEventsListBinding;
import com.example.clubregistration.models.Event;
import com.example.clubregistration.ui.adapters.EventAdapter;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EventsListActivity extends AppCompatActivity implements EventAdapter.OnEventClickListener {
    private ActivityEventsListBinding binding;
    private DatabaseReference mDatabase;
    private List<Event> eventList;
    private EventAdapter adapter;
    private String userRole = "STUDENT";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityEventsListBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        mDatabase = FirebaseDatabase.getInstance().getReference();
        eventList = new ArrayList<>();
        fetchUserRole();
    }

    private void fetchUserRole() {
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        mDatabase.child("users").child(uid).child("role").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                userRole = snapshot.getValue(String.class);
                if (userRole == null) userRole = "STUDENT";

                adapter = new EventAdapter(eventList, userRole, new ArrayList<>(), EventsListActivity.this);
                binding.eventsRecyclerView.setLayoutManager(new LinearLayoutManager(EventsListActivity.this));
                binding.eventsRecyclerView.setAdapter(adapter);
                loadEvents();
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    @Override
    public boolean onCreateOptionsMenu(android.view.Menu menu) {
        getMenuInflater().inflate(R.menu.menu_search, menu);
        android.view.MenuItem searchItem = menu.findItem(R.id.action_search);
        SearchView searchView = (SearchView) searchItem.getActionView();

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                filterEvents(query);
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filterEvents(newText);
                return false;
            }
        });
        return true;
    }

    private void filterEvents(String query) {
        List<Event> filteredList = new ArrayList<>();
        for (Event event : eventList) {
            if (event.getTitle().toLowerCase().contains(query.toLowerCase()) ||
                event.getLocation().toLowerCase().contains(query.toLowerCase())) {
                filteredList.add(event);
            }
        }
        adapter.updateList(filteredList);
    }

    private void loadEvents() {
        binding.progressBar.setVisibility(View.VISIBLE);
        mDatabase.child("events").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                eventList.clear();
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    Event event = snapshot.getValue(Event.class);
                    if (event != null) {
                        if ("ADMIN".equals(userRole)) {
                            eventList.add(event);
                        } else if ("APPROVED".equals(event.getStatus())) {
                            eventList.add(event);
                        }
                    }
                }
                adapter.notifyDataSetChanged();
                binding.progressBar.setVisibility(View.GONE);
                // Handle empty state if needed
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                binding.progressBar.setVisibility(View.GONE);
                Toast.makeText(EventsListActivity.this, "Failed to load events", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onEventClick(Event event) {
        if ("ADMIN".equals(userRole)) {
            showAdminOptions(event);
        } else {
            Intent intent = new Intent(this, EventDetailActivity.class);
            intent.putExtra("EVENT_ID", event.getId());
            startActivity(intent);
        }
    }

    private void showAdminOptions(Event event) {
        String[] options;
        if ("PENDING".equals(event.getStatus())) {
            options = new String[]{"Approve Event", "View Registrants", "Delete Event", "Cancel"};
        } else {
            options = new String[]{"View Registrants", "Delete Event", "Cancel"};
        }

        new androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Manage " + event.getTitle())
            .setItems(options, (dialog, which) -> {
                String selected = options[which];
                if ("Approve Event".equals(selected)) {
                    updateEventStatus(event, "APPROVED");
                } else if ("View Registrants".equals(selected)) {
                    Intent intent = new Intent(this, MemberListActivity.class);
                    intent.putExtra("TARGET_ID", event.getId());
                    intent.putExtra("TARGET_TYPE", "EVENT");
                    intent.putExtra("TARGET_NAME", event.getTitle());
                    startActivity(intent);
                } else if ("Delete Event".equals(selected)) {
                    deleteEvent(event);
                }
            })
            .show();
    }

    private void updateEventStatus(Event event, String status) {
        mDatabase.child("events").child(event.getId()).child("status").setValue(status)
            .addOnSuccessListener(aVoid -> Toast.makeText(this, "Event " + status, Toast.LENGTH_SHORT).show());
    }

    private void deleteEvent(Event event) {
        mDatabase.child("events").child(event.getId()).removeValue()
            .addOnSuccessListener(aVoid -> Toast.makeText(this, "Event deleted", Toast.LENGTH_SHORT).show());
    }

    @Override
    public void onRegisterClick(Event event) {
        registerForEvent(event);
    }

    private void registerForEvent(Event event) {
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        String registrationId = mDatabase.child("registrations").push().getKey();

        Map<String, Object> registration = new HashMap<>();
        registration.put("userId", uid);
        registration.put("eventId", event.getId());
        registration.put("eventTitle", event.getTitle());
        registration.put("timestamp", System.currentTimeMillis());

        if (registrationId != null) {
            mDatabase.child("registrations").child(registrationId).setValue(registration)
                .addOnSuccessListener(aVoid -> Toast.makeText(this, "Registered for " + event.getTitle(), Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(this, "Registration failed", Toast.LENGTH_SHORT).show());
        }
    }
}
