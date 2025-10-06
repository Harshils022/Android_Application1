package com.example.plant_care.data;


import com.example.plant_care.ListItem;
import com.example.plant_care.ListItem_2;

import java.util.List;

public interface PlantDataFetchListener {
    void onDataFetched(
            List<ListItem> allPlants,
            List<ListItem_2> floweringPlants,
            List<ListItem_2> indoorPlants,
            List<ListItem_2> petFriendlyPlants,
            List<ListItem_2> ediblePlants
    );
    void onDataFetchError(String errorMessage);
}