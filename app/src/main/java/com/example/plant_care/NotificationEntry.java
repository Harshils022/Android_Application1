// ui/des/NotificationEntry.java
package com.example.plant_care.ui.des;

import java.io.Serializable; // Implement Serializable to pass via Intent (optional, but convenient)

public class NotificationEntry implements Serializable {
    private String title;
    private String message;
    private long timestamp; // When the notification was triggered/set
    private String plantName; // The plant this notification is for
    private int notificationId; // The ID used for the notification

    public NotificationEntry(String title, String message, long timestamp, String plantName, int notificationId) {
        this.title = title;
        this.message = message;
        this.timestamp = timestamp;
        this.plantName = plantName;
        this.notificationId = notificationId;
    }

    // Getters for all fields
    public String getTitle() {
        return title;
    }

    public String getMessage() {
        return message;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public String getPlantName() {
        return plantName;
    }

    public int getNotificationId() {
        return notificationId;
    }

    // You might want to override toString() for logging
    @Override
    public String toString() {
        return "NotificationEntry{" +
                "title='" + title + '\'' +
                ", message='" + message + '\'' +
                ", timestamp=" + timestamp +
                ", plantName='" + plantName + '\'' +
                ", notificationId=" + notificationId +
                '}';
    }
}