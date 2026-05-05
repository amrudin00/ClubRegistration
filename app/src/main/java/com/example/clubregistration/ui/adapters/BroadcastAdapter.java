package com.example.clubregistration.ui.adapters;

import android.text.format.DateUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.clubregistration.R;
import com.example.clubregistration.models.Broadcast;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.List;

public class BroadcastAdapter extends RecyclerView.Adapter<BroadcastAdapter.ViewHolder> {
    private List<Broadcast> broadcastList;

    public BroadcastAdapter(List<Broadcast> broadcastList) {
        this.broadcastList = broadcastList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_broadcast, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Broadcast broadcast = broadcastList.get(position);
        if (broadcast.getTitle() != null) {
            holder.title.setText(broadcast.getTitle());
        } else {
            holder.title.setText("Announcement");
        }
        
        holder.message.setText(broadcast.getMessage());
        
        CharSequence timeAgo = DateUtils.getRelativeTimeSpanString(broadcast.getTimestamp(), System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS);
        holder.timestamp.setText(timeAgo);

        if (broadcast.getOrganizerId() != null) {
            FirebaseDatabase.getInstance().getReference().child("clubs").orderByChild("organizerId").equalTo(broadcast.getOrganizerId())
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        for (DataSnapshot clubSnap : snapshot.getChildren()) {
                            String clubName = clubSnap.child("name").getValue(String.class);
                            if (clubName != null) {
                                holder.clubName.setText(clubName);
                            }
                        }
                    }
                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });
        } else {
            holder.clubName.setText("System");
        }
    }

    @Override
    public int getItemCount() {
        return broadcastList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView title, message, clubName, timestamp;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.tv_broadcast_title);
            message = itemView.findViewById(R.id.tv_broadcast_message);
            clubName = itemView.findViewById(R.id.tv_club_name);
            timestamp = itemView.findViewById(R.id.tv_timestamp);
        }
    }
}
