package com.example.plant_care.ui.MyGarden;


import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {Plant.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    public abstract PlantDao plantDao(); // Expose the DAO

    private static volatile AppDatabase INSTANCE;

    // Singleton pattern to ensure only one instance of the database exists
    public static AppDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                                    AppDatabase.class, "plant_database") // Database name
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}