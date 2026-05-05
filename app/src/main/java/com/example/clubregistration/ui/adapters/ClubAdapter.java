package com.example.clubregistration.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.clubregistration.R;
import com.example.clubregistration.models.Club;
import com.google.android.material.button.MaterialButton;

import java.util.List;

public class ClubAdapter extends RecyclerView.Adapter<ClubAdapter.ClubViewHolder> {
    private List<Club> clubList;
    private OnClubClickListener listener;
    private String userRole;
    private List<String> joinedClubIds;

    public interface OnClubClickListener {
        void onClubClick(Club club);
        void onJoinClick(Club club);
    }

    public ClubAdapter(List<Club> clubList, String userRole, List<String> joinedClubIds, OnClubClickListener listener) {
        this.clubList = clubList;
        this.userRole = userRole;
        this.joinedClubIds = joinedClubIds;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ClubViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_club, parent, false);
        return new ClubViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ClubViewHolder holder, int position) {
        Club club = clubList.get(position);
        holder.name.setText(club.getName());
        holder.category.setText(club.getCategory());
        holder.description.setText(club.getDescription());

        if (club.getImageUrl() != null && !club.getImageUrl().isEmpty()) {
            Glide.with(holder.itemView.getContext())
                .load(club.getImageUrl())
                .placeholder(R.drawable.gradient_primary)
                .error(R.drawable.gradient_primary)
                .into(holder.image);
        } else {
            holder.image.setImageResource(R.drawable.gradient_primary);
        }

        holder.itemView.setOnClickListener(v -> listener.onClubClick(club));
        holder.joinBtn.setOnClickListener(v -> listener.onJoinClick(club));

        if ("ADMIN".equals(userRole)) {
            holder.status.setVisibility(View.VISIBLE);
            holder.status.setText(club.getStatus());
            holder.joinBtn.setVisibility(View.GONE);
        } else {
            holder.status.setVisibility(View.GONE);
            boolean isJoined = joinedClubIds != null && joinedClubIds.contains(club.getId());
            if (isJoined) {
                holder.joinBtn.setText("Member");
                holder.joinBtn.setEnabled(false);
                holder.joinBtn.setAlpha(0.6f);
            } else {
                holder.joinBtn.setText("Join Club");
                holder.joinBtn.setEnabled(true);
                holder.joinBtn.setAlpha(1.0f);
            }
            holder.joinBtn.setVisibility("APPROVED".equals(club.getStatus()) ? View.VISIBLE : View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return clubList.size();
    }

    static class ClubViewHolder extends RecyclerView.ViewHolder {
        TextView name, category, description, status;
        ImageView image;
        MaterialButton joinBtn;

        public ClubViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.club_name);
            category = itemView.findViewById(R.id.club_category);
            description = itemView.findViewById(R.id.club_description);
            status = itemView.findViewById(R.id.club_status);
            image = itemView.findViewById(R.id.club_image);
            joinBtn = itemView.findViewById(R.id.join_club_btn);
        }
    }
}
