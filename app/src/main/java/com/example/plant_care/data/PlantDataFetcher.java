package com.example.plant_care.data;

import android.content.Context;
import android.util.Log;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.plant_care.ListItem;
import com.example.plant_care.ListItem_2;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class PlantDataFetcher {

    private static final String TAG = "PlantDataFetcher";
    private static final String URL_DATA = "https://raw.githubusercontent.com/anubhavsingh6268/plant_data/refs/heads/main/data.json";

    private Context context;
    private PlantDataFetchListener listener;

    public PlantDataFetcher(Context context, PlantDataFetchListener listener) {
        this.context = context;
        this.listener = listener;
    }

    public void fetchPlantData() {
        StringRequest stringRequest = new StringRequest(Request.Method.GET,
                URL_DATA,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String s) {
                        Log.d(TAG, "Raw JSON response received.");
                        parseJsonData(s);
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError volleyError) {
                        String errorMessage = "Error loading data.";
                        if (volleyError != null) {
                            if (volleyError.getMessage() != null) {
                                errorMessage += " " + volleyError.getMessage();
                            }
                            if (volleyError.networkResponse != null) {
                                errorMessage += " Status Code: " + volleyError.networkResponse.statusCode;
                            }
                        }
                        Log.e(TAG, "Volley error: " + errorMessage, volleyError);
                        listener.onDataFetchError(errorMessage);
                    }
                });

        stringRequest.setTag(TAG);
        RequestQueue requestQueue = Volley.newRequestQueue(context);
        requestQueue.add(stringRequest);
    }

    private void parseJsonData(String jsonString) {
        List<ListItem> allPlants = new ArrayList<>();
        List<ListItem_2> floweringPlants = new ArrayList<>();
        List<ListItem_2> indoorPlants = new ArrayList<>();
        List<ListItem_2> petFriendlyPlants = new ArrayList<>();
        List<ListItem_2> ediblePlants = new ArrayList<>();

        try {
            JSONArray array = new JSONArray(jsonString);

            for (int i = 0; i < array.length(); i++) {
                JSONObject o = array.getJSONObject(i);

                List<String> currentCategories = getCategoriesList(o);
                List<String> currentShortDescriptions = getShortDescriptionsList(o);

                // For ListItem (used by DashboardFragment for "all plants")
                ArrayList<String> shortDescArrayList = new ArrayList<>(currentShortDescriptions);
                ArrayList<String> categoryArrayList = new ArrayList<>(currentCategories);

                // FIX: Ensure the correct last argument is passed to ListItem constructor
                ListItem allPlantsItem = new ListItem(
                        o.optString("common_name", "N/A"),
                        o.optString("Image_Url", ""),
                        o.optString("Description", "No description provided."),
                        shortDescArrayList,
                        o.optString("scientific_name", "N/A"),
                        o.optString("Watering", "N/A"),
                        o.optString("Sunlight", "N/A"),
                        o.optString("Temperature", "N/A"),
                        o.optString("Height", "N/A"),
                        categoryArrayList // Corrected: Pass categoryArrayList here
                );
                allPlants.add(allPlantsItem);

                // For ListItem_2 (used by DashboardFragment for categorized lists, and InOut)
                ListItem_2 categorizedItem = new ListItem_2(
                        o.optString("common_name", "N/A"),
                        o.optString("Image_Url", ""),
                        getCategoryString(o), // Single string for ListItem_2 category
                        o.optString("Description", "No description provided."),
                        getShortDescriptionString(o), // Single string for ListItem_2 short_description
                        o.optString("scientific_name", "N/A"),
                        o.optString("Watering", "N/A"),
                        o.optString("Sunlight", "N/A"),
                        o.optString("Temperature", "N/A"),
                        o.optString("Height", "N/A")
                );

                // Categorization logic for ListItem_2 lists
                if (currentCategories.contains("Indoor")) {
                    indoorPlants.add(categorizedItem);
                }

                boolean addedToFlowering = false;
                boolean addedToPet = false;
                boolean addedToEdibleFlag = false;

                for (String desc : currentShortDescriptions) {
                    if (desc.equalsIgnoreCase("Flowering") && !addedToFlowering) {
                        floweringPlants.add(categorizedItem);
                        addedToFlowering = true;
                    }
                    if (desc.equalsIgnoreCase("Pet-friendly") && !addedToPet) {
                        petFriendlyPlants.add(categorizedItem);
                        addedToPet = true;
                    }
                    if (desc.equalsIgnoreCase("Edible") && !addedToEdibleFlag) {
                        ediblePlants.add(categorizedItem);
                        addedToEdibleFlag = true;
                    }
                    if (addedToFlowering && addedToPet && addedToEdibleFlag) {
                        break;
                    }
                }
            }
            listener.onDataFetched(allPlants, floweringPlants, indoorPlants, petFriendlyPlants, ediblePlants);

        } catch (JSONException e) {
            Log.e(TAG, "JSON parsing error: " + e.getMessage(), e);
            listener.onDataFetchError("Error parsing JSON: " + e.getMessage() + ". Check JSON structure.");
        }
    }

    private List<String> getCategoriesList(JSONObject jsonObject) {
        List<String> categories = new ArrayList<>();
        if (jsonObject.has("Category")) {
            try {
                Object categoryValue = jsonObject.get("Category");
                if (categoryValue instanceof JSONArray) {
                    JSONArray categoryArray = (JSONArray) categoryValue;
                    for (int i = 0; i < categoryArray.length(); i++) {
                        String category = categoryArray.getString(i);
                        if (!category.isEmpty()) {
                            categories.add(category);
                        }
                    }
                } else if (categoryValue instanceof String) {
                    String category = (String) categoryValue;
                    if (!category.isEmpty()) {
                        categories.add(category);
                    }
                }
            } catch (JSONException e) {
                Log.e(TAG, "Error getting categories list: " + e.getMessage());
            }
        }
        return categories;
    }

    private List<String> getShortDescriptionsList(JSONObject jsonObject) {
        List<String> shortDescriptions = new ArrayList<>();
        if (jsonObject.has("short_description")) {
            try {
                Object shortDescriptionValue = jsonObject.get("short_description");
                if (shortDescriptionValue instanceof JSONArray) {
                    JSONArray shortDescriptionArray = (JSONArray) shortDescriptionValue;
                    for (int i = 0; i < shortDescriptionArray.length(); i++) {
                        String desc = shortDescriptionArray.getString(i);
                        if (!desc.isEmpty()) {
                            shortDescriptions.add(desc);
                        }
                    }
                } else if (shortDescriptionValue instanceof String) {
                    String desc = (String) shortDescriptionValue;
                    if (!desc.isEmpty()) {
                        shortDescriptions.add(desc);
                    }
                }
            } catch (JSONException e) {
                Log.e(TAG, "Error getting short descriptions list: " + e.getMessage());
            }
        }
        return shortDescriptions;
    }

    private String getCategoryString(JSONObject jsonObject) {
        List<String> categories = getCategoriesList(jsonObject);
        if (!categories.isEmpty()) {
            return categories.get(0);
        }
        return "N/A";
    }

    private String getShortDescriptionString(JSONObject jsonObject) {
        List<String> shortDescriptions = getShortDescriptionsList(jsonObject);
        if (!shortDescriptions.isEmpty()) {
            return String.join(", ", shortDescriptions);
        }
        return "No short description.";
    }

    public void cancelPendingRequests() {
        if (context != null) {
            Volley.newRequestQueue(context).cancelAll(TAG);
            Log.d(TAG, "Pending Volley requests cancelled.");
        }
    }
}