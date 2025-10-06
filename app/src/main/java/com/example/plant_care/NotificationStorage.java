package com.example.plant_care;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.example.plant_care.ui.des.NotificationEntry;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class NotificationStorage {
    private static final String PREF_NAME = "PlantCareNotifications";
    private static final String KEY_NOTIFICATIONS = "notifications";
    private static final String TAG = "NotificationStorage";

    public static void saveNotification(Context context, NotificationEntry entry) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String json = prefs.getString(KEY_NOTIFICATIONS, null);
        Gson gson = new Gson();
        Type type = new TypeToken<ArrayList<NotificationEntry>>() {}.getType();
        ArrayList<NotificationEntry> notifications = gson.fromJson(json, type);

        if (notifications == null) {
            notifications = new ArrayList<>();
        }

        boolean updated = false;
        for (int i = 0; i < notifications.size(); i++) {
            // Update if plantName and notificationId match (assuming unique for each plant)
            if (notifications.get(i).getNotificationId() == entry.getNotificationId() &&
                    notifications.get(i).getPlantName().equals(entry.getPlantName())) {
                notifications.set(i, entry); // Update existing entry
                updated = true;
                Log.d(TAG, "Updated existing notification for: " + entry.getPlantName());
                break;
            }
        }
        if (!updated) {
            notifications.add(entry); // Add new entry if not found
            Log.d(TAG, "Added new notification for: " + entry.getPlantName());
        }

        String updatedJson = gson.toJson(notifications);
        prefs.edit().putString(KEY_NOTIFICATIONS, updatedJson).apply();
    }

    public static List<NotificationEntry> getNotifications(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String json = prefs.getString(KEY_NOTIFICATIONS, null);
        Gson gson = new Gson();
        Type type = new TypeToken<ArrayList<NotificationEntry>>() {}.getType();
        ArrayList<NotificationEntry> notifications = gson.fromJson(json, type);
        Log.d(TAG, "Retrieved " + (notifications != null ? notifications.size() : 0) + " notifications.");
        return notifications == null ? new ArrayList<>() : notifications;
    }

    public static NotificationEntry getNotificationByPlantName(Context context, String plantName) {
        List<NotificationEntry> notifications = getNotifications(context);
        for (NotificationEntry entry : notifications) {
            if (entry.getPlantName().equals(plantName)) {
                Log.d(TAG, "Found notification for plant: " + plantName);
                return entry;
            }
        }
        Log.d(TAG, "No notification found for plant: " + plantName);
        return null;
    }

    public static void removeNotificationByPlantName(Context context, String plantName) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String json = prefs.getString(KEY_NOTIFICATIONS, null);
        Gson gson = new Gson();
        Type type = new TypeToken<ArrayList<NotificationEntry>>() {}.getType();
        ArrayList<NotificationEntry> notifications = gson.fromJson(json, type);

        if (notifications == null || notifications.isEmpty()) {
            Log.d(TAG, "No notifications to remove for: " + plantName + " (list is empty).");
            return;
        }

        Iterator<NotificationEntry> iterator = notifications.iterator();
        boolean removed = false;
        while (iterator.hasNext()) {
            NotificationEntry entry = iterator.next();
            if (entry.getPlantName().equals(plantName)) {
                iterator.remove();
                removed = true;
                Log.d(TAG, "Removed notification entry for: " + plantName);
                break; // Assuming only one alarm per plant name
            }
        }

        if (removed) {
            String updatedJson = gson.toJson(notifications);
            prefs.edit().putString(KEY_NOTIFICATIONS, updatedJson).apply();
        } else {
            Log.d(TAG, "No notification entry found to remove for: " + plantName);
        }
    }

    public static void clearAllNotifications(Context context) { // Renamed from clearNotifications for clarity
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().remove(KEY_NOTIFICATIONS).apply();
        Log.d(TAG, "All notifications cleared from storage.");
    }
}