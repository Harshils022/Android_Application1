package com.example.plant_care.ui.MyGarden;


import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface PlantDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE) // If a plant with the same primary key exists, replace it
    void insertPlant(Plant plant);

    @Query("SELECT * FROM my_garden_plants ORDER BY commonName ASC")
    LiveData<List<Plant>> getAllPlants(); // LiveData allows observing changes in the database

    @Query("SELECT * FROM my_garden_plants WHERE commonName = :commonName LIMIT 1")
    Plant getPlantByCommonName(String commonName); // Check if plant exists by common name

    @Query("DELETE FROM my_garden_plants WHERE commonName = :commonName")
    void deletePlantByCommonName(String commonName);

    @Query("DELETE FROM my_garden_plants")
    void deleteAllPlants();
}