package com.example.plant_care.ui.des;

import android.Manifest;
import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.util.Log;
import android.view.View; // Import for View.GONE/VISIBLE
import android.widget.Button;
import android.widget.ImageButton; // Import for ImageButton
import android.widget.RelativeLayout; // Import for RelativeLayout
import android.widget.TextView; // Import for TextView
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import com.example.plant_care.ui.des.AlarmReceiver;
import com.example.plant_care.NotificationStorage; // For saving/retrieving notification history
import com.example.plant_care.R;

import java.util.Calendar;
import java.util.Date;
import java.util.List; // For checking existing alarms
import java.util.Locale;

public class TimerActivity extends AppCompatActivity {
    private TimePicker timePicker;
    private Button btnSetTimer;
    private String plantName = null;

    // UI elements for displaying current alarm
    private RelativeLayout currentAlarmDisplayContainer;
    private TextView tvDisplayPlantName;
    private TextView tvDisplayAlarmTime;
    private ImageButton btnRemoveAlarm;

    private static final String CHANNEL_ID = "plant_care_timer_channel";
    private static final int NOTIFICATION_PERMISSION_REQUEST_CODE = 100;
    private static final int EXACT_ALARM_PERMISSION_REQUEST_CODE = 101;
    public static final String EXTRA_PLANT_NAME = "PLANT_NAME";
    public static final String EXTRA_HOUR = "ALARM_HOUR";
    public static final String EXTRA_MINUTE = "ALARM_MINUTE";


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.timer);

        // --- Plant Name Retrieval and Validation ---
        if (getIntent().hasExtra(EXTRA_PLANT_NAME)) {
            plantName = getIntent().getStringExtra(EXTRA_PLANT_NAME);
            if (plantName == null || plantName.trim().isEmpty()) {
                Toast.makeText(this, "Error: Plant name not valid. Cannot set timer.", Toast.LENGTH_LONG).show();
                Log.e("TimerActivity", "No valid PLANT_NAME received in Intent, or it's empty/whitespace.");
                finish();
                return;
            }
            Log.d("TimerActivity", "Launching for Plant: " + plantName);
        } else {
            Toast.makeText(this, "Error: No plant selected for timer.", Toast.LENGTH_LONG).show();
            Log.e("TimerActivity", "No PLANT_NAME extra found in Intent.");
            finish();
            return;
        }

        createNotificationChannel();
        requestNotificationPermission();

        // Initialize UI elements
        timePicker = findViewById(R.id.time_picker);
        btnSetTimer = findViewById(R.id.btn_set_timer);
        currentAlarmDisplayContainer = findViewById(R.id.current_alarm_display_container);
        tvDisplayPlantName = findViewById(R.id.tv_display_plant_name);
        tvDisplayAlarmTime = findViewById(R.id.tv_display_alarm_time);
        btnRemoveAlarm = findViewById(R.id.btn_remove_alarm);

        // Check and display existing alarm on activity creation
        displayCurrentAlarmStatus();

        btnSetTimer.setOnClickListener(view -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                AlarmManager alarmManager = (AlarmManager) getSystemService(ALARM_SERVICE);
                if (alarmManager != null && !alarmManager.canScheduleExactAlarms()) {
                    Intent intent = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
                    startActivityForResult(intent, EXACT_ALARM_PERMISSION_REQUEST_CODE);
                    Toast.makeText(this, "Please allow 'Alarms & reminders' for exact notifications.", Toast.LENGTH_LONG).show();
                    return;
                }
            }
            setTimer();
        });

        btnRemoveAlarm.setOnClickListener(view -> {
            cancelCurrentAlarm();
        });
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        NOTIFICATION_PERMISSION_REQUEST_CODE);
            } else {
                Log.d("TimerActivity", "POST_NOTIFICATIONS permission already granted.");
            }
        } else {
            Log.d("TimerActivity", "POST_NOTIFICATIONS permission not explicitly needed for API < 33.");
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == NOTIFICATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Notification permission granted.", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Notification permission denied. Timer alerts may not show.", Toast.LENGTH_LONG).show();
                Log.w("TimerActivity", "Notification permission denied by user.");
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == EXACT_ALARM_PERMISSION_REQUEST_CODE) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                AlarmManager alarmManager = (AlarmManager) getSystemService(ALARM_SERVICE);
                if (alarmManager != null && alarmManager.canScheduleExactAlarms()) {
                    setTimer();
                } else {
                    Toast.makeText(this, "Exact alarm permission was not granted. Reminder may be delayed.", Toast.LENGTH_LONG).show();
                    Log.w("TimerActivity", "Exact alarm permission not granted after user returned from settings.");
                }
            }
        }
    }

    private void setTimer() {
        if (plantName == null || plantName.trim().isEmpty()) {
            Toast.makeText(this, "Cannot set timer: Invalid plant name.", Toast.LENGTH_SHORT).show();
            Log.e("TimerActivity", "setTimer called with invalid plantName: " + plantName);
            return;
        }

        int hour;
        int minute;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            hour = timePicker.getHour();
            minute = timePicker.getMinute();
        } else {
            hour = timePicker.getCurrentHour();
            minute = timePicker.getCurrentMinute();
        }

        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, hour);
        calendar.set(Calendar.MINUTE, minute);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);

        long alarmTimeMillis = calendar.getTimeInMillis();
        long currentTimeMillis = System.currentTimeMillis();

        Log.d("TimerActivity", "Current time (millis): " + currentTimeMillis + " (" + new Date(currentTimeMillis) + ")");
        Log.d("TimerActivity", "Calculated alarm time (millis, before adjustment): " + alarmTimeMillis + " (" + new Date(alarmTimeMillis) + ")");

        if (alarmTimeMillis <= currentTimeMillis) {
            calendar.add(Calendar.DAY_OF_YEAR, 1);
            alarmTimeMillis = calendar.getTimeInMillis();
            Log.d("TimerActivity", "Alarm time adjusted for next day. New alarm time (millis): " + alarmTimeMillis + " (" + new Date(alarmTimeMillis) + ")");
        }

        AlarmManager alarmManager = (AlarmManager) getSystemService(ALARM_SERVICE);

        Intent alarmIntent = new Intent(this, AlarmReceiver.class);
        alarmIntent.putExtra(EXTRA_PLANT_NAME, plantName);
        alarmIntent.putExtra(EXTRA_HOUR, hour);
        alarmIntent.putExtra(EXTRA_MINUTE, minute);

        int requestCode = plantName.hashCode();
        Log.d("TimerActivity", "Using requestCode (hash of plant name): " + requestCode + " for " + plantName);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(this, requestCode, alarmIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M ? PendingIntent.FLAG_IMMUTABLE : 0));

        if (alarmManager != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, alarmTimeMillis, pendingIntent);
                Log.i("TimerActivity", "setExactAndAllowWhileIdle scheduled for " + plantName + " at " + new Date(alarmTimeMillis));
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
                alarmManager.setExact(AlarmManager.RTC_WAKEUP, alarmTimeMillis, pendingIntent);
                Log.i("TimerActivity", "setExact scheduled for " + plantName + " at " + new Date(alarmTimeMillis));
            } else {
                alarmManager.setRepeating(AlarmManager.RTC_WAKEUP, alarmTimeMillis, AlarmManager.INTERVAL_DAY, pendingIntent);
                Log.i("TimerActivity", "setRepeating (legacy) scheduled for " + plantName + " at " + new Date(alarmTimeMillis));
            }
        } else {
            Log.e("TimerActivity", "AlarmManager is null. Cannot set alarm for Plant: " + plantName);
            Toast.makeText(this, "Failed to set alarm. AlarmManager not available.", Toast.LENGTH_SHORT).show();
            return;
        }

        String timeString = String.format(Locale.getDefault(), "%02d:%02d", hour, minute);
        Toast.makeText(this, "Plant watering reminder set for " + timeString + " daily for " + plantName + "!", Toast.LENGTH_LONG).show();

        // Save reminder to storage when it's set
        com.example.plant_care.ui.des.NotificationEntry entry = new com.example.plant_care.ui.des.NotificationEntry(
                "Reminder for " + plantName,
                "Your daily reminder to water " + plantName + " is set for " + timeString + ".",
                alarmTimeMillis,
                plantName,
                requestCode
        );
        NotificationStorage.saveNotification(this, entry);
        Log.i("TimerActivity", "Saved notification entry for: " + plantName);

        // Update UI to show the newly set alarm
        displayCurrentAlarmStatus();
        showLocalNotification("Reminder Set", "Daily reminder for " + plantName + " is set for " + timeString + ".");
    }

    private void displayCurrentAlarmStatus() {
        com.example.plant_care.ui.des.NotificationEntry existingEntry = NotificationStorage.getNotificationByPlantName(this, plantName);

        if (existingEntry != null) {
            // Alarm found, display it
            tvDisplayPlantName.setText(existingEntry.getPlantName());

            // Convert stored timestamp back to hour/minute for display
            Calendar calendar = Calendar.getInstance();
            calendar.setTimeInMillis(existingEntry.getTimestamp());
            int hour = calendar.get(Calendar.HOUR_OF_DAY);
            int minute = calendar.get(Calendar.MINUTE);
            String timeString = String.format(Locale.getDefault(), "%02d:%02d", hour, minute);
            tvDisplayAlarmTime.setText(timeString);

            currentAlarmDisplayContainer.setVisibility(View.VISIBLE);
            Log.d("TimerActivity", "Displayed existing alarm for " + plantName + " at " + timeString);
        } else {
            // No alarm found for this plant, hide the display
            currentAlarmDisplayContainer.setVisibility(View.GONE);
            Log.d("TimerActivity", "No existing alarm found for " + plantName + ". Hiding display.");
        }
    }

    private void cancelCurrentAlarm() {
        if (plantName == null || plantName.trim().isEmpty()) {
            return;
        }

        // Call the static cancelAlarm method from AlarmReceiver
        AlarmReceiver.cancelAlarm(this, plantName);

        // Remove from local storage
        NotificationStorage.removeNotificationByPlantName(this, plantName);

        // Hide the UI
        currentAlarmDisplayContainer.setVisibility(View.GONE);
        Log.d("TimerActivity", "Alarm removed and UI hidden for " + plantName);
    }


    private void showLocalNotification(String title, String message) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            Log.w("TimerActivity", "POST_NOTIFICATIONS permission not granted. Cannot show immediate local notification.");
            return;
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notifications_black_24dp)
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true);

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(this);
        notificationManager.notify(1001, builder.build());
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "Plant Care Reminders";
            String description = "Channel for daily plant care notifications";
            int importance = NotificationManager.IMPORTANCE_HIGH;
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, name, importance);
            channel.setDescription(description);
            channel.enableVibration(true);
            channel.setShowBadge(true);

            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
                Log.d("TimerActivity", "Notification channel created: " + CHANNEL_ID);
            } else {
                Log.e("TimerActivity", "NotificationManager is null. Cannot create channel.");
            }
        }
    }
}