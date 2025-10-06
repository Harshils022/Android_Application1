package com.example.plant_care.ui.des;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton; // Import ImageButton
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.plant_care.R;

import java.text.SimpleDateFormat;
import java.util.ArrayList; // Potentially needed if you initialize with null
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.NotificationViewHolder> {

    private List<NotificationEntry> notificationList;
    private OnNotificationRemoveListener removeListener; // New interface

    // Interface for click events
    public interface OnNotificationRemoveListener {
        void onRemoveClick(int position);
    }

    public NotificationAdapter(List<NotificationEntry> notificationList, OnNotificationRemoveListener listener) {
        this.notificationList = notificationList;
        this.removeListener = listener; // Assign the listener
    }

    public void updateNotifications(List<NotificationEntry> newNotifications) {
        this.notificationList = newNotifications;
        notifyDataSetChanged();
    }

    // Method to remove an item from the adapter's list
    public void removeItem(int position) {
        if (position >= 0 && position < notificationList.size()) {
            notificationList.remove(position);
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, notificationList.size()); // Update positions of remaining items
        }
    }


    @NonNull
    @Override
    public NotificationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_notification, parent, false);
        return new NotificationViewHolder(view, removeListener); // Pass the listener to ViewHolder
    }

    @Override
    public void onBindViewHolder(@NonNull NotificationViewHolder holder, int position) {
        NotificationEntry entry = notificationList.get(position);
        holder.titleTextView.setText(entry.getTitle());
        holder.messageTextView.setText(entry.getMessage());

        // Format timestamp
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy 'at' hh:mm a", Locale.getDefault());
        String formattedDate = sdf.format(new Date(entry.getTimestamp()));
        holder.timestampTextView.setText(formattedDate);
    }

    @Override
    public int getItemCount() {
        return notificationList.size();
    }

    static class NotificationViewHolder extends RecyclerView.ViewHolder {
        TextView titleTextView;
        TextView messageTextView;
        TextView timestampTextView;
        ImageButton removeButton; // Reference to the new button

        public NotificationViewHolder(@NonNull View itemView, final OnNotificationRemoveListener listener) {
            super(itemView);
            titleTextView = itemView.findViewById(R.id.notificationItemTitle);
            messageTextView = itemView.findViewById(R.id.notificationItemMessage);
            timestampTextView = itemView.findViewById(R.id.notificationItemTimestamp);
            removeButton = itemView.findViewById(R.id.notificationRemoveButton); // Initialize the button

            // Set OnClickListener for the remove button
            removeButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (listener != null) {
                        int position = getAdapterPosition();
                        if (position != RecyclerView.NO_POSITION) { // Ensure item is still valid
                            listener.onRemoveClick(position);
                        }
                    }
                }
            });
        }
    }
}