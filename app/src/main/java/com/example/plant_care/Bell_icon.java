package com.example.plant_care; // Ensure this matches your package name

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.plant_care.ui.des.NotificationAdapter;
import com.example.plant_care.ui.des.NotificationEntry;

import java.util.List;

public class Bell_icon extends AppCompatActivity implements NotificationAdapter.OnNotificationRemoveListener {

    private RecyclerView notificationsRecyclerView;
    private NotificationAdapter notificationAdapter;
    private TextView noNotificationsTextView;
    private List<NotificationEntry> currentNotifications; // To hold the current list

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.bell_icon); // This will be the XML you provided

        notificationsRecyclerView = findViewById(R.id.notificationsRecyclerView);
        noNotificationsTextView = findViewById(R.id.noNotificationsTextView);

        notificationsRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        loadNotifications();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh notifications every time the activity comes to foreground
        loadNotifications();
    }

    private void loadNotifications() {
        currentNotifications = NotificationStorage.getNotifications(this);

        if (currentNotifications.isEmpty()) {
            noNotificationsTextView.setVisibility(View.VISIBLE);
            notificationsRecyclerView.setVisibility(View.GONE);
        } else {
            noNotificationsTextView.setVisibility(View.GONE);
            notificationsRecyclerView.setVisibility(View.VISIBLE);

            if (notificationAdapter == null) {
                // Initialize adapter only once
                notificationAdapter = new NotificationAdapter(currentNotifications, this); // Pass 'this' as listener
                notificationsRecyclerView.setAdapter(notificationAdapter);
            } else {
                // Update existing adapter's data
                notificationAdapter.updateNotifications(currentNotifications);
            }
        }
    }

    // This method is called when the remove button on a notification item is clicked
    @Override
    public void onRemoveClick(int position) {
        if (position >= 0 && position < currentNotifications.size()) {
            NotificationEntry removedEntry = currentNotifications.get(position);

            // 1. Remove from the adapter's list and update RecyclerView
            notificationAdapter.removeItem(position);

            // 2. Remove from storage (SharedPreferences)
            // Re-save the modified list back to storage
            NotificationStorage.clearAllNotifications(this); // Clear existing
            for (NotificationEntry entry : currentNotifications) {
                // Save remaining notifications one by one (or implement a batch save in NotificationStorage)
                NotificationStorage.saveNotification(this, entry);
            }
            // A more efficient way would be to have a `removeNotification(Context, int notificationId)`
            // or `saveNotificationList(Context, List<NotificationEntry>)` in NotificationStorage.
            // For now, re-saving all is simple but less efficient for many notifications.
            // Let's improve NotificationStorage for efficient removal:


            // Check if list is empty after removal and show "no notifications" message
            if (currentNotifications.isEmpty()) {
                noNotificationsTextView.setVisibility(View.VISIBLE);
                notificationsRecyclerView.setVisibility(View.GONE);
            }
        }
    }
}