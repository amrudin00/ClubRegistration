package com.example.clubregistration.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.clubregistration.databinding.ActivityMyEventsBinding;
import com.example.clubregistration.models.Event;
import com.example.clubregistration.ui.adapters.EventAdapter;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class MyEventsActivity extends AppCompatActivity implements EventAdapter.OnEventClickListener {
    private ActivityMyEventsBinding binding;
    private DatabaseReference mDatabase;
    private List<Event> myEventList;
    private EventAdapter adapter;
    private String currentUid;
    private String userRole = "STUDENT";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMyEventsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        mDatabase = FirebaseDatabase.getInstance().getReference();
        currentUid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        myEventList = new ArrayList<>();

        fetchUserRole();
    }

    private void fetchUserRole() {
        mDatabase.child("users").child(currentUid).child("role").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                userRole = snapshot.getValue(String.class);
                if (userRole == null) userRole = "STUDENT";

                adapter = new EventAdapter(myEventList, userRole, new ArrayList<>(), MyEventsActivity.this);
                adapter.setButtonText("Unregister");
                binding.myEventsRecyclerView.setLayoutManager(new LinearLayoutManager(MyEventsActivity.this));
                binding.myEventsRecyclerView.setAdapter(adapter);
                loadMyEvents();
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void loadMyEvents() {
        binding.progressBar.setVisibility(View.VISIBLE);
        mDatabase.child("registrations").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                List<String> eventIds = new ArrayList<>();
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    if (snapshot.hasChild(currentUid)) {
                        eventIds.add(snapshot.getKey());
                    }
                }
                if (eventIds.isEmpty()) {
                    binding.progressBar.setVisibility(View.GONE);
                    binding.emptyView.setVisibility(View.VISIBLE);
                    myEventList.clear();
                    adapter.notifyDataSetChanged();
                } else {
                    fetchEventDetails(eventIds);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                binding.progressBar.setVisibility(View.GONE);
                Toast.makeText(MyEventsActivity.this, "Failed to load registrations", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void fetchEventDetails(List<String> eventIds) {
        mDatabase.child("events").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                myEventList.clear();
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    Event event = snapshot.getValue(Event.class);
                    if (event != null && eventIds.contains(event.getId())) {
                        myEventList.add(event);
                    }
                }
                adapter.notifyDataSetChanged();
                binding.progressBar.setVisibility(View.GONE);
                binding.emptyView.setVisibility(myEventList.isEmpty() ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                binding.progressBar.setVisibility(View.GONE);
            }
        });
    }

    @Override
    public void onEventClick(Event event) {
        android.content.Intent intent = new android.content.Intent(this, EventDetailActivity.class);
        intent.putExtra("EVENT_ID", event.getId());
        startActivity(intent);
    }

    @Override
    public void onRegisterClick(Event event) {
        unregisterFromEvent(event);
    }

    private void unregisterFromEvent(Event event) {
        mDatabase.child("registrations").child(event.getId()).child(currentUid).removeValue()
            .addOnSuccessListener(aVoid -> Toast.makeText(MyEventsActivity.this, "Unregistered from " + event.getTitle(), Toast.LENGTH_SHORT).show())
            .addOnFailureListener(e -> Toast.makeText(MyEventsActivity.this, "Failed to unregister", Toast.LENGTH_SHORT).show());
    }
}
