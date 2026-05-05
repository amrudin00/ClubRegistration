package com.example.clubregistration.ui.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.clubregistration.databinding.FragmentHomeBinding;
import com.example.clubregistration.R;
import com.example.clubregistration.ui.CategoryManagerActivity;
import com.example.clubregistration.ui.CreateBroadcastActivity;
import com.example.clubregistration.ui.CreateClubActivity;
import com.example.clubregistration.ui.CreateEventActivity;
import com.example.clubregistration.ui.MyClubsActivity;
import com.example.clubregistration.ui.MyEventsActivity;
import com.example.clubregistration.ui.UserListActivity;
import com.example.clubregistration.models.Broadcast;
import android.widget.ImageView;
import android.widget.GridLayout;
import com.example.clubregistration.models.User;
import com.example.clubregistration.ui.adapters.BroadcastAdapter;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment {
    private FragmentHomeBinding binding;
    private DatabaseReference mDatabase;
    private List<Broadcast> announcements;
    private BroadcastAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        mDatabase = FirebaseDatabase.getInstance().getReference();
        
        binding.toolbar.setTitle("");
        setupAnnouncements();
        setupToolbar();
        loadUserData();
        
        return binding.getRoot();
    }

    private void setupToolbar() {
        binding.toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_logout) {
                FirebaseAuth.getInstance().signOut();
                startActivity(new Intent(getActivity(), com.example.clubregistration.ui.LoginActivity.class));
                getActivity().finish();
                return true;
            }
            return false;
        });
    }

    private void setupAnnouncements() {
        announcements = new ArrayList<>();
        adapter = new BroadcastAdapter(announcements);
        binding.rvAnnouncements.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.rvAnnouncements.setAdapter(adapter);

        binding.shimmerAnnouncements.startShimmer();
        
        mDatabase.child("broadcasts").limitToLast(5).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                announcements.clear();
                for (DataSnapshot snap : snapshot.getChildren()) {
                    Broadcast b = snap.getValue(Broadcast.class);
                    if (b != null) announcements.add(0, b);
                }
                binding.shimmerAnnouncements.stopShimmer();
                binding.shimmerAnnouncements.setVisibility(View.GONE);
                
                if (announcements.isEmpty()) {
                    binding.rvAnnouncements.setVisibility(View.GONE);
                    binding.tvEmptyAnnouncements.setVisibility(View.VISIBLE);
                } else {
                    binding.rvAnnouncements.setVisibility(View.VISIBLE);
                    binding.tvEmptyAnnouncements.setVisibility(View.GONE);
                }
                
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void loadUserData() {
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        mDatabase.child("users").child(uid).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                User user = snapshot.getValue(User.class);
                if (user != null) {
                    String name = user.getName() != null ? user.getName().split(" ")[0] : "User";
                    binding.tvWelcome.setText("Hello, " + name + "!");
                    
                    String roleName = user.getRole() != null ? user.getRole().name() : "STUDENT";
                    binding.tvRole.setText("Account Type: " + roleName);

                    User.Role role = user.getRole();
                    if (role == null) role = User.Role.STUDENT;

                    if (role == User.Role.ADMIN) {
                        setupAdminHome();
                    } else if (role == User.Role.ORGANIZER) {
                        setupOrganizerHome();
                    }
                    setupQuickActions(role);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void setupAdminHome() {
        binding.adminWidgetsContainer.setVisibility(View.VISIBLE);

        // Fetch Pending Clubs
        mDatabase.child("clubs").orderByChild("status").equalTo("PENDING").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                View view = binding.widgetPendingClubs.getRoot();
                ((TextView)view.findViewById(R.id.tv_stat_value)).setText(String.valueOf(snapshot.getChildrenCount()));
                ((TextView)view.findViewById(R.id.tv_stat_label)).setText("Pending Clubs");
                view.setOnClickListener(v -> {
                    getParentFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, new ClubsFragment())
                        .addToBackStack(null).commit();
                });
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });

        // Fetch Pending Events
        mDatabase.child("events").orderByChild("status").equalTo("PENDING").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                View view = binding.widgetPendingEvents.getRoot();
                ((TextView)view.findViewById(R.id.tv_stat_value)).setText(String.valueOf(snapshot.getChildrenCount()));
                ((TextView)view.findViewById(R.id.tv_stat_label)).setText("Pending Events");
                view.setOnClickListener(v -> {
                    getParentFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, new EventsFragment())
                        .addToBackStack(null).commit();
                });
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void setupQuickActions(User.Role role) {
        binding.actionsGrid.removeAllViews();
        
        // Show My Clubs and My Events for EVERYONE (Students, Organizers, Admins)
        addAction("My Clubs", android.R.drawable.ic_menu_my_calendar, v -> startActivity(new Intent(getActivity(), MyClubsActivity.class)));
        addAction("My Events", android.R.drawable.ic_menu_today, v -> startActivity(new Intent(getActivity(), MyEventsActivity.class)));
        
        if (role == User.Role.ORGANIZER) {
            addAction("New Club", android.R.drawable.ic_menu_add, v -> startActivity(new Intent(getActivity(), CreateClubActivity.class)));
            addAction("New Event", android.R.drawable.ic_menu_my_calendar, v -> startActivity(new Intent(getActivity(), CreateEventActivity.class)));
            addAction("Broadcast", android.R.drawable.ic_menu_send, v -> startActivity(new Intent(getActivity(), CreateBroadcastActivity.class)));
        } else if (role == User.Role.ADMIN) {
            addAction("Manage Users", android.R.drawable.ic_menu_myplaces, v -> startActivity(new Intent(getActivity(), UserListActivity.class)));
        }
    }

    private void setupOrganizerHome() {
        binding.organizerWidgetsContainer.setVisibility(View.VISIBLE);
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        // Fetch Total Members across my clubs
        mDatabase.child("clubs").orderByChild("organizerId").equalTo(uid).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot clubsSnapshot) {
                final java.util.Map<String, Integer> clubMemberCounts = new java.util.HashMap<>();
                final int clubCount = (int) clubsSnapshot.getChildrenCount();
                if (clubCount == 0) {
                    updateMemberCount(0);
                    return;
                }

                for (DataSnapshot clubSnap : clubsSnapshot.getChildren()) {
                    String clubId = clubSnap.getKey();
                    mDatabase.child("memberships").child(clubId).addValueEventListener(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot membershipSnapshot) {
                            clubMemberCounts.put(clubId, (int) membershipSnapshot.getChildrenCount());
                            int totalMembers = 0;
                            for (int count : clubMemberCounts.values()) {
                                totalMembers += count;
                            }
                            updateMemberCount(totalMembers);
                        }
                        @Override
                        public void onCancelled(@NonNull DatabaseError error) {}
                    });
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });

        // Fetch My Active Events
        mDatabase.child("events").orderByChild("organizerId").equalTo(uid).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                View view = binding.widgetMyActiveEvents.getRoot();
                ((TextView)view.findViewById(R.id.tv_stat_value)).setText(String.valueOf(snapshot.getChildrenCount()));
                ((TextView)view.findViewById(R.id.tv_stat_label)).setText("My Events");
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void updateMemberCount(int count) {
        View view = binding.widgetTotalMembers.getRoot();
        ((TextView)view.findViewById(R.id.tv_stat_value)).setText(String.valueOf(count));
        ((TextView)view.findViewById(R.id.tv_stat_label)).setText("Club Members");
    }

    private void addAction(String title, int iconRes, View.OnClickListener listener) {
        View actionView = getLayoutInflater().inflate(R.layout.item_quick_action, binding.actionsGrid, false);
        ((TextView) actionView.findViewById(R.id.tv_action_title)).setText(title);
        ((ImageView) actionView.findViewById(R.id.iv_action_icon)).setImageResource(iconRes);
        actionView.setOnClickListener(listener);

        GridLayout.LayoutParams params = new GridLayout.LayoutParams();
        params.width = 0;
        params.height = GridLayout.LayoutParams.WRAP_CONTENT;
        params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
        actionView.setLayoutParams(params);

        binding.actionsGrid.addView(actionView);
    }
}
