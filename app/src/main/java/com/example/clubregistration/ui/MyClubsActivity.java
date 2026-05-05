package com.example.clubregistration.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.clubregistration.databinding.ActivityMyClubsBinding;
import com.example.clubregistration.models.Club;
import com.example.clubregistration.ui.adapters.ClubAdapter;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class MyClubsActivity extends AppCompatActivity implements ClubAdapter.OnClubClickListener {
    private ActivityMyClubsBinding binding;
    private DatabaseReference mDatabase;
    private List<Club> myClubList;
    private ClubAdapter adapter;
    private String currentUid;
    private String userRole = "STUDENT";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMyClubsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        mDatabase = FirebaseDatabase.getInstance().getReference();
        currentUid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        myClubList = new ArrayList<>();
        
        fetchUserRole();
    }

    private void fetchUserRole() {
        mDatabase.child("users").child(currentUid).child("role").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                userRole = snapshot.getValue(String.class);
                if (userRole == null) userRole = "STUDENT";

                adapter = new ClubAdapter(myClubList, userRole, new ArrayList<>(), MyClubsActivity.this);
                binding.myClubsRecyclerView.setLayoutManager(new LinearLayoutManager(MyClubsActivity.this));
                binding.myClubsRecyclerView.setAdapter(adapter);
                loadMyClubs();
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void loadMyClubs() {
        binding.progressBar.setVisibility(View.VISIBLE);
        mDatabase.child("memberships").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                List<String> clubIds = new ArrayList<>();
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    if (snapshot.hasChild(currentUid)) {
                        clubIds.add(snapshot.getKey());
                    }
                }
                if (clubIds.isEmpty()) {
                    binding.progressBar.setVisibility(View.GONE);
                    binding.emptyView.setVisibility(View.VISIBLE);
                    myClubList.clear();
                    adapter.notifyDataSetChanged();
                } else {
                    fetchClubDetails(clubIds);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                binding.progressBar.setVisibility(View.GONE);
            }
        });
    }

    private void fetchClubDetails(List<String> clubIds) {
        mDatabase.child("clubs").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                myClubList.clear();
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    Club club = snapshot.getValue(Club.class);
                    if (club != null && clubIds.contains(club.getId())) {
                        myClubList.add(club);
                    }
                }
                adapter.notifyDataSetChanged();
                binding.progressBar.setVisibility(View.GONE);
                binding.emptyView.setVisibility(myClubList.isEmpty() ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                binding.progressBar.setVisibility(View.GONE);
            }
        });
    }

    @Override
    public void onClubClick(Club club) {
        android.content.Intent intent = new android.content.Intent(this, ClubDetailActivity.class);
        intent.putExtra("CLUB_ID", club.getId());
        startActivity(intent);
    }

    @Override
    public void onJoinClick(Club club) {
        Toast.makeText(this, "You are already a member", Toast.LENGTH_SHORT).show();
    }
}
