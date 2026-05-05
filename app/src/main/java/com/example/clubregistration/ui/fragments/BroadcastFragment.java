package com.example.clubregistration.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.clubregistration.databinding.FragmentListBinding;
import com.example.clubregistration.models.Broadcast;
import com.example.clubregistration.ui.adapters.BroadcastAdapter;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class BroadcastFragment extends Fragment {
    private FragmentListBinding binding;
    private DatabaseReference mDatabase;
    private List<Broadcast> broadcastList;
    private BroadcastAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentListBinding.inflate(inflater, container, false);
        mDatabase = FirebaseDatabase.getInstance().getReference();
        
        binding.toolbar.setTitle("Announcements");
        binding.searchContainer.setVisibility(View.GONE); // No search for now
        
        setupRecyclerView();
        loadBroadcasts();
        
        return binding.getRoot();
    }

    private void setupRecyclerView() {
        broadcastList = new ArrayList<>();
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.shimmerList.startShimmer();
    }

    private void loadBroadcasts() {
        mDatabase.child("broadcasts").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                broadcastList.clear();
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    Broadcast broadcast = snapshot.getValue(Broadcast.class);
                    if (broadcast != null) {
                        broadcastList.add(broadcast);
                    }
                }
                Collections.sort(broadcastList, (b1, b2) -> Long.compare(b2.getTimestamp(), b1.getTimestamp()));
                
                if (adapter == null) {
                    adapter = new BroadcastAdapter(broadcastList);
                    binding.recyclerView.setAdapter(adapter);
                } else {
                    adapter.notifyDataSetChanged();
                }
                
                binding.shimmerList.stopShimmer();
                binding.shimmerList.setVisibility(View.GONE);
                binding.recyclerView.setVisibility(View.VISIBLE);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {}
        });
    }
}
