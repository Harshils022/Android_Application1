package com.example.plant_care.ui.des;

import android.Manifest;
import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Build;
import android.provider.Settings;
import android.util.Log;
import android.widget.Toast;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import com.example.plant_care.Bell_icon;
import com.example.plant_care.NotificationStorage;
import com.example.plant_care.R;
import com.example.plant_care.ui.des.NotificationEntry;
import com.example.plant_care.ui.des.TimerActivity;

import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AlarmReceiver extends BroadcastReceiver {

    private static final String CHANNEL_ID = "plant_care_timer_channel";
    private static final String CHANNEL_NAME = "Plant Care Reminders";
    private static final String CHANNEL_DESCRIPTION = "Notifications for daily plant care tasks.";
    private static final String TAG = "AlarmReceiver"; // Consistent tag for logging

    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        Log.d(TAG, "Received broadcast action: " + action + " at " + new Date());

        if (Intent.ACTION_BOOT_COMPLETED.equals(action)) {
            Log.d(TAG, "Device booted. Attempting to re-schedule alarms.");
            reScheduleAllActiveAlarms(context);
            Toast.makeText(context, "Plant Care: Reminders re-scheduled after boot.", Toast.LENGTH_SHORT).show();
            return;
        }

        // This block handles the actual alarm trigger
        String plantName = intent.getStringExtra(TimerActivity.EXTRA_PLANT_NAME);
        int hour = intent.getIntExtra(TimerActivity.EXTRA_HOUR, -1);
        int minute = intent.getIntExtra(TimerActivity.EXTRA_MINUTE, -1);

        Log.d(TAG, "Alarm triggered for Plant: " + (plantName != null ? plantName : "Unknown") +
                " (Time: " + hour + ":" + minute + ")");

        if (plantName == null || plantName.trim().isEmpty() || hour == -1 || minute == -1) {
            Log.e(TAG, "Missing alarm data (plant name, hour, or minute). Cannot process notification.");
            return;
        }

        // Check for POST_NOTIFICATIONS permission (Android 13+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                Log.w(TAG, "Notification permission not granted. Cannot show alarm notification for Plant: " + plantName);
                return;
            }
        }

        String title = "Plant Watering Reminder!";
        String message = "It's time to water " + plantName + "!";

        createNotificationChannel(context); // Ensure channel exists

        // Intent to open Bell_icon (or whichever activity you want) when notification is tapped
        Intent notificationTapIntent = new Intent(context, Bell_icon.class); // Assuming Bell_icon is your target activity
        notificationTapIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        // Using plantName.hashCode() as the requestCode for the PendingIntent
        PendingIntent contentIntent = PendingIntent.getActivity(context, plantName.hashCode(), notificationTapIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M ? PendingIntent.FLAG_IMMUTABLE : 0));

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notifications_black_24dp) // Ensure this icon exists
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setCategory(NotificationCompat.CATEGORY_REMINDER)
                .setContentIntent(contentIntent);

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(context);

        int notificationId = plantName.hashCode(); // Use plantName's hash as unique notification ID
        notificationManager.notify(notificationId, builder.build());
        Log.i(TAG, "Notification displayed for Plant: " + plantName + " (ID: " + notificationId + ")");

        // Save the triggered reminder to storage
        NotificationEntry entry = new NotificationEntry(
                title,
                message,
                System.currentTimeMillis(), // Timestamp when it triggered
                plantName,
                notificationId
        );
        NotificationStorage.saveNotification(context, entry);
        Log.i(TAG, "Saved triggered notification entry for: " + plantName);

        // Reschedule the alarm for the NEXT day
        setNextDayAlarm(context, plantName, hour, minute);
    }

    private void setNextDayAlarm(Context context, String plantName, int hour, int minute) {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, hour);
        calendar.set(Calendar.MINUTE, minute);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);

        // Always set for tomorrow, as this is called *after* today's alarm has gone off
        calendar.add(Calendar.DAY_OF_YEAR, 1);

        long alarmTimeMillis = calendar.getTimeInMillis();

        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) {
            Log.e(TAG, "AlarmManager is null. Cannot set next day alarm for Plant: " + plantName);
            return;
        }

        Intent alarmIntent = new Intent(context, AlarmReceiver.class);
        alarmIntent.putExtra(TimerActivity.EXTRA_PLANT_NAME, plantName);
        alarmIntent.putExtra(TimerActivity.EXTRA_HOUR, hour);
        alarmIntent.putExtra(TimerActivity.EXTRA_MINUTE, minute);

        int requestCode = plantName.hashCode();

        PendingIntent pendingIntent = PendingIntent.getBroadcast(context, requestCode, alarmIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M ? PendingIntent.FLAG_IMMUTABLE : 0));

        // On Android 12+, check if exact alarm permission is granted before setting
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (!alarmManager.canScheduleExactAlarms()) {
                Log.w(TAG, "Cannot schedule exact next-day alarm for " + plantName + ": SCHEDULE_EXACT_ALARM permission not granted.");
                // This means the user revoked permission, or it was never granted.
                // The app should prompt again on next launch if the user tries to set an alarm.
                return;
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, alarmTimeMillis, pendingIntent);
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            alarmManager.setExact(AlarmManager.RTC_WAKEUP, alarmTimeMillis, pendingIntent);
        } else {
            alarmManager.setRepeating(AlarmManager.RTC_WAKEUP, alarmTimeMillis, AlarmManager.INTERVAL_DAY, pendingIntent);
        }
        Log.d(TAG, "Next day alarm scheduled for Plant: " + plantName + " at " + new Date(alarmTimeMillis));
    }

    // This method is critical for persisting alarms across device reboots.
    // It iterates through saved notifications and attempts to re-schedule them.
    private void reScheduleAllActiveAlarms(Context context) {
        List<NotificationEntry> savedNotifications = NotificationStorage.getNotifications(context);
        if (savedNotifications.isEmpty()) {
            Log.d(TAG, "No saved notifications to re-schedule.");
            return;
        }

        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) {
            Log.e(TAG, "AlarmManager is null during re-schedule all alarms.");
            return;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (!alarmManager.canScheduleExactAlarms()) {
                Log.w(TAG, "Skipping re-scheduling all alarms: SCHEDULE_EXACT_ALARM permission not granted.");
                Toast.makeText(context, "Reminder re-scheduling failed: Exact alarm permission missing.", Toast.LENGTH_LONG).show();
                return;
            }
        }

        for (NotificationEntry entry : savedNotifications) {
            // Reconstruct the Calendar time from the original alarm details
            // We need the original hour and minute from the entry, not the timestamp
            // IF YOUR NOTIFICATIONENTRY DOES NOT STORE HOUR/MINUTE, YOU'LL NEED TO ADD THEM
            // For now, let's assume you store them or derive them from timestamp.
            // A better way is to pass hour/minute when saving the NotificationEntry in TimerActivity.
            Calendar calendar = Calendar.getInstance();
            calendar.setTimeInMillis(entry.getTimestamp()); // Use the timestamp from the entry
            int hour = calendar.get(Calendar.HOUR_OF_DAY);
            int minute = calendar.get(Calendar.MINUTE);

            // Set the alarm for the next occurrence, relative to now
            Calendar now = Calendar.getInstance();
            calendar.set(Calendar.YEAR, now.get(Calendar.YEAR));
            calendar.set(Calendar.MONTH, now.get(Calendar.MONTH));
            calendar.set(Calendar.DAY_OF_MONTH, now.get(Calendar.DAY_OF_MONTH));
            calendar.set(Calendar.HOUR_OF_DAY, hour);
            calendar.set(Calendar.MINUTE, minute);
            calendar.set(Calendar.SECOND, 0);
            calendar.set(Calendar.MILLISECOND, 0);

            // If the re-scheduled time is in the past, set it for tomorrow
            if (calendar.getTimeInMillis() <= System.currentTimeMillis()) {
                calendar.add(Calendar.DAY_OF_YEAR, 1);
            }

            Intent alarmIntent = new Intent(context, AlarmReceiver.class);
            alarmIntent.putExtra(TimerActivity.EXTRA_PLANT_NAME, entry.getPlantName());
            alarmIntent.putExtra(TimerActivity.EXTRA_HOUR, hour); // Pass original hour
            alarmIntent.putExtra(TimerActivity.EXTRA_MINUTE, minute); // Pass original minute

            PendingIntent pendingIntent = PendingIntent.getBroadcast(context, entry.getNotificationId(), alarmIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M ? PendingIntent.FLAG_IMMUTABLE : 0));

            long alarmTimeMillis = calendar.getTimeInMillis();
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, alarmTimeMillis, pendingIntent);
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
                alarmManager.setExact(AlarmManager.RTC_WAKEUP, alarmTimeMillis, pendingIntent);
            } else {
                alarmManager.setRepeating(AlarmManager.RTC_WAKEUP, alarmTimeMillis, AlarmManager.INTERVAL_DAY, pendingIntent);
            }
            Log.d(TAG, "Re-scheduled alarm for " + entry.getPlantName() + " at " + new Date(alarmTimeMillis));
        }
    }

    private void createNotificationChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager notificationManager = context.getSystemService(NotificationManager.class);
            if (notificationManager != null) {
                NotificationChannel channel = new NotificationChannel(
                        CHANNEL_ID,
                        CHANNEL_NAME,
                        NotificationManager.IMPORTANCE_HIGH
                );
                channel.setDescription(CHANNEL_DESCRIPTION);
                channel.enableLights(true);
                channel.setLightColor(Color.GREEN);
                channel.enableVibration(true);
                channel.setVibrationPattern(new long[]{100, 200, 300, 400, 500, 400, 300, 200, 100});
                notificationManager.createNotificationChannel(channel);
            }
        }
    }

    public static void cancelAlarm(Context context, String plantName) {
        if (plantName == null || plantName.trim().isEmpty()) {
            Log.e(TAG, "Cannot cancel alarm: plantName is invalid or empty.");
            return;
        }

        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        // The Intent must match exactly the one used to set the alarm for cancellation to work
        // It needs to contain the same extras if those were part of the PendingIntent's uniqueness.
        Intent alarmIntent = new Intent(context, AlarmReceiver.class);
        alarmIntent.putExtra(TimerActivity.EXTRA_PLANT_NAME, plantName);
        // Crucially, include the hour and minute as well if they were part of the original PendingIntent identity
        // To be safe, retrieve the full details from NotificationStorage for cancellation accuracy.
        NotificationEntry entry = NotificationStorage.getNotificationByPlantName(context, plantName);
        if (entry != null) {
            Calendar cal = Calendar.getInstance();
            cal.setTimeInMillis(entry.getTimestamp());
            alarmIntent.putExtra(TimerActivity.EXTRA_HOUR, cal.get(Calendar.HOUR_OF_DAY));
            alarmIntent.putExtra(TimerActivity.EXTRA_MINUTE, cal.get(Calendar.MINUTE));
        }


        int requestCode = plantName.hashCode(); // Use the same request code as when setting the alarm

        PendingIntent pendingIntent = PendingIntent.getBroadcast(context, requestCode, alarmIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M ? PendingIntent.FLAG_IMMUTABLE : 0));

        if (alarmManager != null) {
            alarmManager.cancel(pendingIntent);
            pendingIntent.cancel(); // Also cancel the PendingIntent itself
            Log.d(TAG, "Alarm cancelled for Plant: " + plantName);
            // Don't show Toast here, let TimerActivity handle UI feedback after storage removal
        } else {
            Log.e(TAG, "AlarmManager is null. Cannot cancel alarm for Plant: " + plantName);
        }
    }
}