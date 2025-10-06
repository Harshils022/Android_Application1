package com.example.plant_care.ui.MyGarden;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "my_garden_plants") // Defines the table name for this entity
public class Plant {

    @PrimaryKey(autoGenerate = true) // Room will automatically generate unique IDs for each plant
    private int id; // Unique ID for each plant in the database

    private String commonName;
    private String imageUrl;
    private String description;
    private String height;
    private String scienceName;
    private String waterCare;
    private String lightCare;
    private String humidity;

    // Constructor - Room usually prefers a constructor that takes all fields,
    // or you can have a no-arg constructor and use setters.
    // For simplicity, let's keep the one you had and add a setter for ID.
    public Plant(String commonName, String imageUrl, String description, String height,
                 String scienceName, String waterCare, String lightCare, String humidity) {
        this.commonName = commonName;
        this.imageUrl = imageUrl;
        this.description = description;
        this.height = height;
        this.scienceName = scienceName;
        this.waterCare = waterCare;
        this.lightCare = lightCare;
        this.humidity = humidity;
    }

    // --- Getters ---
    public int getId() {
        return id;
    }

    public String getCommonName() {
        return commonName;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public String getDescription() {
        return description;
    }

    public String getHeight() {
        return height;
    }

    public String getScienceName() {
        return scienceName;
    }

    public String getWaterCare() {
        return waterCare;
    }

    public String getLightCare() {
        return lightCare;
    }

    public String getHumidity() {
        return humidity;
    }

    // --- Setters (needed for Room to reconstruct the object from DB) ---
    public void setId(int id) {
        this.id = id;
    }

    public void setCommonName(String commonName) {
        this.commonName = commonName;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setHeight(String height) {
        this.height = height;
    }

    public void setScienceName(String scienceName) {
        this.scienceName = scienceName;
    }

    public void setWaterCare(String waterCare) {
        this.waterCare = waterCare;
    }

    public void setLightCare(String lightCare) {
        this.lightCare = lightCare;
    }

    public void setHumidity(String humidity) {
        this.humidity = humidity;
    }
}