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
import com.example.clubregistration.models.Event;
import com.google.android.material.button.MaterialButton;

import java.util.List;

public class EventAdapter extends RecyclerView.Adapter<EventAdapter.EventViewHolder> {
    private List<Event> eventList;
    private OnEventClickListener listener;
    private String buttonText = "Register Now";
    private String userRole;
    private List<String> registeredEventIds;

    public interface OnEventClickListener {
        void onEventClick(Event event);
        void onRegisterClick(Event event);
    }

    public EventAdapter(List<Event> eventList, String userRole, List<String> registeredEventIds, OnEventClickListener listener) {
        this.eventList = eventList;
        this.userRole = userRole;
        this.registeredEventIds = registeredEventIds;
        this.listener = listener;
    }

    public void setButtonText(String text) {
        this.buttonText = text;
    }

    public void updateList(List<Event> newList) {
        this.eventList = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public EventViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_event, parent, false);
        return new EventViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EventViewHolder holder, int position) {
        Event event = eventList.get(position);
        holder.title.setText(event.getTitle());
        holder.date.setText(event.getDate());
        holder.location.setText(event.getLocation());

        if (event.getImageUrl() != null && !event.getImageUrl().isEmpty()) {
            Glide.with(holder.itemView.getContext())
                .load(event.getImageUrl())
                .placeholder(R.drawable.gradient_primary)
                .error(R.drawable.gradient_primary)
                .into(holder.image);
        } else {
            holder.image.setImageResource(R.drawable.gradient_primary);
        }
        holder.registerBtn.setText(buttonText);

        holder.itemView.setOnClickListener(v -> listener.onEventClick(event));
        holder.registerBtn.setOnClickListener(v -> listener.onRegisterClick(event));

        if ("ADMIN".equals(userRole)) {
            holder.status.setVisibility(View.VISIBLE);
            holder.status.setText(event.getStatus());
            holder.registerBtn.setVisibility(View.GONE);
        } else {
            holder.status.setVisibility(View.GONE);
            boolean isRegistered = registeredEventIds != null && registeredEventIds.contains(event.getId());
            if (isRegistered) {
                holder.registerBtn.setText("Registered");
                holder.registerBtn.setEnabled(false);
                holder.registerBtn.setAlpha(0.6f);
            } else {
                holder.registerBtn.setText(buttonText);
                holder.registerBtn.setEnabled(true);
                holder.registerBtn.setAlpha(1.0f);
            }
            holder.registerBtn.setVisibility("APPROVED".equals(event.getStatus()) ? View.VISIBLE : View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return eventList.size();
    }

    static class EventViewHolder extends RecyclerView.ViewHolder {
        TextView title, date, location, status;
        ImageView image;
        MaterialButton registerBtn;

        public EventViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.event_title);
            date = itemView.findViewById(R.id.event_date);
            location = itemView.findViewById(R.id.event_location);
            status = itemView.findViewById(R.id.event_status);
            image = itemView.findViewById(R.id.event_image);
            registerBtn = itemView.findViewById(R.id.register_event_btn);
        }
    }
}
