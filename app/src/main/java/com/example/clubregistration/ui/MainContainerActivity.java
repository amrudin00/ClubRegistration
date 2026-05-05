package com.example.clubregistration.ui;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.clubregistration.R;
import com.example.clubregistration.databinding.ActivityMainContainerBinding;
import com.example.clubregistration.ui.fragments.AdminFragment;
import com.example.clubregistration.ui.fragments.BroadcastFragment;
import com.example.clubregistration.ui.fragments.ClubsFragment;
import com.example.clubregistration.ui.fragments.EventsFragment;
import com.example.clubregistration.ui.fragments.HomeFragment;
import com.example.clubregistration.ui.fragments.ProfileFragment;
import com.example.clubregistration.models.User;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import androidx.annotation.NonNull;
import com.example.clubregistration.utils.NetworkMonitor;
import com.example.clubregistration.utils.NotificationHelper;
import com.example.clubregistration.models.Broadcast;
import com.google.android.material.snackbar.Snackbar;
import android.graphics.Color;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

public class MainContainerActivity extends AppCompatActivity {
    private ActivityMainContainerBinding binding;
    private DatabaseReference mDatabase;
    private NetworkMonitor networkMonitor;
    private Snackbar networkSnackbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainContainerBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        mDatabase = FirebaseDatabase.getInstance().getReference();
        checkUserRole();
        setupNetworkMonitoring();
        setupBroadcastListener();

        // Default fragment
        loadFragment(new HomeFragment());

        binding.bottomNavigation.setOnItemSelectedListener(item -> {
            Fragment fragment = null;
            int itemId = item.getItemId();
            
            if (itemId == R.id.nav_home) {
                fragment = new HomeFragment();
            } else if (itemId == R.id.nav_clubs) {
                fragment = new ClubsFragment();
            } else if (itemId == R.id.nav_events) {
                fragment = new EventsFragment();
            } else if (itemId == R.id.nav_announcements) {
                fragment = new BroadcastFragment();
            } else if (itemId == R.id.nav_admin) {
                fragment = new AdminFragment();
            } else if (itemId == R.id.nav_profile) {
                fragment = new ProfileFragment();
            }

            if (fragment != null) {
                loadFragment(fragment);
                return true;
            }
            return false;
        });
    }

    private void setupBroadcastListener() {
        mDatabase.child("broadcasts").limitToLast(1).addValueEventListener(new ValueEventListener() {
            private boolean isFirstLoad = true;
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (isFirstLoad) {
                    isFirstLoad = false;
                    return;
                }
                for (DataSnapshot broadcastSnap : snapshot.getChildren()) {
                    Broadcast broadcast = broadcastSnap.getValue(Broadcast.class);
                    if (broadcast != null) {
                        NotificationHelper.showNotification(MainContainerActivity.this, 
                            "New Announcement: " + broadcast.getTitle(), 
                            broadcast.getMessage());
                    }
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void setupNetworkMonitoring() {
        networkMonitor = new NetworkMonitor(this);
        networkMonitor.startMonitoring(new NetworkMonitor.NetworkCallback() {
            @Override
            public void onNetworkAvailable() {
                runOnUiThread(() -> {
                    if (networkSnackbar != null) {
                        networkSnackbar.dismiss();
                    }
                });
            }

            @Override
            public void onNetworkLost() {
                runOnUiThread(() -> {
                    networkSnackbar = Snackbar.make(binding.getRoot(), "No Internet Connection", Snackbar.LENGTH_INDEFINITE)
                            .setBackgroundTint(Color.parseColor("#E53935"))
                            .setTextColor(Color.WHITE);
                    networkSnackbar.show();
                });
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (networkMonitor != null) {
            networkMonitor.stopMonitoring();
        }
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }

    private void checkUserRole() {
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        mDatabase.child("users").child(uid).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                User user = snapshot.getValue(User.class);
                if (user != null) {
                    Menu menu = binding.bottomNavigation.getMenu();
                    if (user.getRole() == User.Role.ADMIN) {
                        menu.findItem(R.id.nav_admin).setVisible(true);
                        menu.findItem(R.id.nav_announcements).setVisible(false);
                    } else {
                        menu.findItem(R.id.nav_admin).setVisible(false);
                        menu.findItem(R.id.nav_announcements).setVisible(true);
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }
}
